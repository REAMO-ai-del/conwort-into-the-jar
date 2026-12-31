package com.crackworldinvite;

import com.crackworldinvite.net.Link;
import com.crackworldinvite.ui.FriendsScreen;
import com.crackworldinvite.ui.InvitePopupScreen;
import com.crackworldinvite.ui.InviteScreen;
import com.crackworldinvite.ui.LoginScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;

import java.io.IOException;
import java.net.ServerSocket;

public class CrackWorldINviteClient implements ClientModInitializer {
    public static Link link;
    public static final Settings settings = new Settings();
    public static int revision;
    private static boolean restored;

    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath("crackworldinvite", "main"));

    @Override
    public void onInitializeClient() {
        settings.load();
        link = new Link(new Link.Events() {
            @Override public void changed() { onClient(CrackWorldINviteClient::sync); }
            @Override public void message(String text) { onClient(() -> toast(text)); }
            @Override public void invited(String from) {
                onClient(() -> {
                    Minecraft mc = Minecraft.getInstance();
                    toast(from + " ne invite kiya! Friends kholo ya ESC dabao");
                    if (mc.gui.screen() != null) mc.gui.setScreen(new InvitePopupScreen(mc.gui.screen(), from));
                });
            }
        });

        // Main menu entry points: LOG opens account login, Friends opens the friend list.
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (!(screen instanceof TitleScreen)) return;
            int y = scaledHeight - 28;
            screen.addRenderableWidget(net.minecraft.client.gui.components.Button.builder(
                    Component.literal("LOG"), button -> client.setScreen(new LoginScreen(screen)))
                    .bounds(8, y, 58, 20).build());
            screen.addRenderableWidget(net.minecraft.client.gui.components.Button.builder(
                    Component.literal("Friends"), button -> client.setScreen(
                            link.loggedIn() ? new FriendsScreen(screen) : new LoginScreen(screen)))
                    .bounds(70, y, 82, 20).build());
        });

        KeyMapping inviteKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.crackworldinvite.invite", InputConstants.Type.KEYBOARD, InputConstants.KEY_K, CATEGORY));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (inviteKey.consumeClick()) {
                if (!link.loggedIn()) mc.gui.setScreen(new LoginScreen(null));
                else mc.gui.setScreen(new InviteScreen(null));
            }
            if (mc.getSingleplayerServer() == null) link.hosting(-1);
        });
    }

    private static void onClient(Runnable r) {
        Minecraft.getInstance().execute(r);
    }

    private static void sync() {
        revision++;
        if (!link.loggedIn()) {
            restored = false;
            return;
        }
        if (link.friends().isEmpty() && restored) return;
        for (Link.Friend f : link.friends()) {
            if (f.status().equals("online") || f.status().equals("offline")) settings.remember(f.name());
            else if (f.status().equals("in") && settings.remembers(f.name())) link.add(f.name());
        }
        if (!restored) {
            restored = true;
            for (String name : settings.remembered()) {
                if (link.friends().stream().noneMatch(f -> f.name().equalsIgnoreCase(name))) link.add(name);
            }
        }
    }

    public static void toast(String text) {
        Minecraft.getInstance().showDebugChat(Component.literal("[CrackWorldINvite] " + text));
    }

    public static void invite(String friend) {
        Minecraft mc = Minecraft.getInstance();
        IntegratedServer server = mc.getSingleplayerServer();
        if (server == null) {
            toast("Pehle apna singleplayer world kholo, phir K dabao");
            return;
        }
        if (!server.isPublished()) {
            int port;
            try (ServerSocket s = new ServerSocket(0)) {
                port = s.getLocalPort();
            } catch (IOException e) {
                toast("World open nahi ho saka");
                return;
            }
            if (!server.publishServer(MinecraftServer.MultiplayerScope.LAN, false, port)) {
                toast("World open nahi ho saka");
                return;
            }
        }
        link.hosting(server.getPort());
        link.invite(friend);
    }
}
