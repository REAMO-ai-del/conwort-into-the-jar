package com.crackworldinvite.net;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.nio.channels.Channels;
import java.nio.channels.WritableByteChannel;
import java.util.concurrent.CompletionStage;

/** Ek TCP connection <-> ek WebSocket connection. */
public final class Tunnel implements java.net.http.WebSocket.Listener {
    private final Socket socket;
    private final OutputStream out;
    private final WritableByteChannel channel;

    private Tunnel(Socket socket) throws IOException {
        this.socket = socket;
        this.out = socket.getOutputStream();
        this.channel = Channels.newChannel(out);
    }

    static void start(Socket socket, String relay, String hello) {
        daemon(() -> {
            try {
                Tunnel t = new Tunnel(socket);
                java.net.http.WebSocket ws = Ws.open(relay, "/tunnel", t);
                ws.sendText(hello, true).join();
            } catch (Exception e) {
                close(socket);
            }
        });
    }

    @Override
    public void onOpen(java.net.http.WebSocket ws) {
        ws.request(1);
    }

    @Override
    public CompletionStage<?> onText(java.net.http.WebSocket ws, CharSequence data, boolean last) {
        if (data.toString().equals("READY")) daemon(() -> pump(ws));
        ws.request(1);
        return null;
    }

    private void pump(java.net.http.WebSocket ws) {
        try {
            InputStream in = socket.getInputStream();
            byte[] buf = new byte[16384];
            int n;
            while ((n = in.read(buf)) >= 0) {
                ws.sendBinary(ByteBuffer.wrap(buf, 0, n), true).join();
            }
            ws.sendClose(java.net.http.WebSocket.NORMAL_CLOSURE, "").join();
        } catch (Exception e) {
            ws.abort();
        } finally {
            close(socket);
        }
    }

    @Override
    public CompletionStage<?> onBinary(java.net.http.WebSocket ws, ByteBuffer data, boolean last) {
        try {
            while (data.hasRemaining()) channel.write(data);
            out.flush();
            ws.request(1);
        } catch (IOException e) {
            ws.abort();
            close(socket);
        }
        return null;
    }

    @Override
    public CompletionStage<?> onClose(java.net.http.WebSocket ws, int code, String reason) {
        close(socket);
        return null;
    }

    @Override
    public void onError(java.net.http.WebSocket ws, Throwable error) {
        close(socket);
    }

    /** Guest side: 127.0.0.1 par local port kholta hai jis se Minecraft connect karta hai. */
    public static int proxy(ServerSocket[] holder, String relay, String token, String host) throws IOException {
        ServerSocket server = new ServerSocket(0, 8, InetAddress.getByName("127.0.0.1"));
        holder[0] = server;
        daemon(() -> {
            while (!server.isClosed()) {
                try {
                    start(server.accept(), relay, "JOIN\t" + token + "\t" + host);
                } catch (IOException e) {
                    return;
                }
            }
        });
        return server.getLocalPort();
    }

    static void daemon(Runnable r) {
        Thread t = new Thread(r, "crackworldinvite-tunnel");
        t.setDaemon(true);
        t.start();
    }

    static void close(AutoCloseable c) {
        try { if (c != null) c.close(); } catch (Exception ignored) { }
    }
}
