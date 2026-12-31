package com.crackworldinvite.net;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.http.WebSocket;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/** Relay ke saath login wali connection. Is mein Minecraft ka koi code nahi. */
public final class Link implements WebSocket.Listener {
    public record Friend(String name, String status) { }

    public interface Events {
        void changed();
        void invited(String from);
        void message(String text);
    }

    private final Events events;
    private final StringBuilder partial = new StringBuilder();
    private final ScheduledExecutorService sender = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "crackworldinvite-control");
        t.setDaemon(true);
        return t;
    });

    private volatile WebSocket socket;
    private volatile String relay, token, name;
    private volatile List<Friend> friends = List.of();
    private final Set<String> invites = new LinkedHashSet<>();
    private volatile int lanPort = -1;
    private ServerSocket proxy;

    public Link(Events events) {
        this.events = events;
        sender.scheduleAtFixedRate(() -> send("PING"), 45, 45, TimeUnit.SECONDS);
    }

    public boolean loggedIn() { return token != null; }
    public String name() { return name; }
    public List<Friend> friends() { return friends; }
    public synchronized List<String> invites() { return new ArrayList<>(invites); }

    public void login(String relayUrl, String user, String password) {
        sender.execute(() -> {
            try {
                drop();
                relay = relayUrl;
                socket = Ws.open(relayUrl, "/", this);
                socket.sendText("LOGIN\t" + user + "\t" + password, true).join();
            } catch (Exception e) {
                events.message("Relay se connect nahi hua. Address check karo, 1 minute baad dobara try karo.");
            }
        });
    }

    private void send(String text) {
        sender.execute(() -> {
            WebSocket s = socket;
            if (s == null) return;
            try {
                s.sendText(text, true).join();
            } catch (Exception e) {
                drop();
                events.message("Connection toot gaya, dobara login karo");
            }
        });
    }

    public void add(String friend) { send("ADD\t" + friend); }
    public void remove(String friend) { send("REMOVE\t" + friend); }
    public void invite(String friend) { send("INVITE\t" + friend); }

    /** Host ka LAN port; -1 matlab host nahi kar rahe. */
    public void hosting(int port) { lanPort = port; }

    /** Invite accept: local address deta hai jis par Minecraft connect kare. */
    public synchronized String accept(String host) throws IOException {
        invites.remove(host);
        Tunnel.close(proxy);
        ServerSocket[] holder = new ServerSocket[1];
        int port = Tunnel.proxy(holder, relay, token, host);
        proxy = holder[0];
        events.changed();
        return "127.0.0.1:" + port;
    }

    public synchronized void decline(String host) {
        invites.remove(host);
        events.changed();
    }

    private void drop() {
        WebSocket s = socket;
        socket = null;
        token = null;
        friends = List.of();
        synchronized (this) { invites.clear(); }
        if (s != null) s.abort();
        events.changed();
    }

    @Override
    public void onOpen(WebSocket ws) {
        ws.request(1);
    }

    @Override
    public CompletionStage<?> onText(WebSocket ws, CharSequence data, boolean last) {
        partial.append(data);
        if (last) {
            String line = partial.toString();
            partial.setLength(0);
            if (ws == socket || socket == null) handle(line.split("\t"));
        }
        ws.request(1);
        return null;
    }

    private void handle(String[] p) {
        switch (p[0]) {
            case "OK" -> { name = p[1]; token = p[2]; events.message("Login ho gaya: " + name); }
            case "ERR", "INFO" -> events.message(p[1]);
            case "FRIENDS" -> {
                List<Friend> list = new ArrayList<>();
                for (int i = 1; i < p.length; i++) {
                    String[] f = p[i].split(",");
                    list.add(new Friend(f[0], f[1]));
                }
                friends = List.copyOf(list);
            }
            case "INVITE" -> {
                synchronized (this) { invites.add(p[1]); }
                events.invited(p[1]);
            }
            case "OPEN" -> {
                int port = lanPort;
                String id = p[1];
                if (port < 0) return;
                Tunnel.daemon(() -> {
                    try {
                        Socket local = new Socket(InetAddress.getByName("127.0.0.1"), port);
                        Tunnel.start(local, relay, "HOST\t" + token + "\t" + id);
                    } catch (IOException e) {
                        events.message("World band hai, dost join nahi kar saka");
                    }
                });
                return;
            }
            default -> { }
        }
        events.changed();
    }

    @Override
    public CompletionStage<?> onClose(WebSocket ws, int code, String reason) {
        lost(ws);
        return null;
    }

    @Override
    public void onError(WebSocket ws, Throwable error) {
        lost(ws);
    }

    private void lost(WebSocket ws) {
        if (ws != socket) return;
        drop();
        events.message("Relay se disconnect ho gaye, dobara login karo");
    }
}
