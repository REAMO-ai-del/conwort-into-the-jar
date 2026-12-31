package com.crackworldinvite;

import com.crackworldinvite.net.Link;
import com.crackworldinvite.ui.FriendsScreen;
import com.crackworldinvite.ui.InviteScreen;
import com.crackworldinvite.ui.LoginScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.client.gui.screens.TitleScreen;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import com.crackworldinvite.mixin.ScreenAccessor;
import net.minecraft.client.gui.components.Button;

public class CrackWorldINviteClient implements ClientModInitializer {
    public static Link link;
    public static final Settings settings = new Settings();
    public static int revision;
    public static volatile String status = "";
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
                    toast(from + " ne invite kiya! Invite menu kholo");
                });
            }
        });

        KeyMapping loginKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.crackworldinvite.login", InputConstants.Type.KEYBOARD, InputConstants.KEY_L, CATEGORY));
        KeyMapping friendsKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.crackworldinvite.friends", InputConstants.Type.KEYBOARD, InputConstants.KEY_O, CATEGORY));
        KeyMapping inviteKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.crackworldinvite.invite", InputConstants.Type.KEYBOARD, InputConstants.KEY_K, CATEGORY));

        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof TitleScreen) {
                ((ScreenAccessor) screen).crackworldinvite$addRenderableWidget(Button.builder(Component.literal("Login / Set Pass"), b -> client.gui.setScreen(new LoginScreen(screen)))
                        .bounds(8, 8, 112, 20).build());
                ((ScreenAccessor) screen).crackworldinvite$addRenderableWidget(Button.builder(Component.literal("Add Friend"), b -> client.gui.setScreen(new FriendsScreen(screen)))
                        .bounds(scaledWidth - 108, 8, 100, 20).build());
                ((ScreenAccessor) screen).crackworldinvite$addRenderableWidget(Button.builder(Component.literal("World Invites"), b -> client.gui.setScreen(new FriendsScreen(screen)))
                        .bounds(scaledWidth - 108, 32, 100, 20).build());
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (loginKey.consumeClick()) mc.gui.setScreen(new LoginScreen(mc.gui.screen()));
            while (friendsKey.consumeClick()) {
                if (link.loggedIn()) mc.gui.setScreen(new FriendsScreen(mc.gui.screen()));
                else mc.gui.setScreen(new LoginScreen(mc.gui.screen()));
            }
            while (inviteKey.consumeClick()) {
                if (!link.loggedIn()) mc.gui.setScreen(new LoginScreen(mc.gui.screen()));
                else mc.gui.setScreen(new InviteScreen(mc.gui.screen()));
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
        status = text;
        System.out.println("[CrackWorldINvite] " + text);
    }

    public static void invite(String friend) {
        Minecraft mc = Minecraft.getInstance();
        var server = mc.getSingleplayerServer();
        if (server == null) {
            toast("Pehle apna singleplayer world kholo, phir K dabao");
            return;
        }
        if (!server.isPublished()) {
            int port;
            try (java.net.ServerSocket s = new java.net.ServerSocket(0)) {
                port = s.getLocalPort();
            } catch (java.io.IOException e) {
                toast("World open nahi ho saka");
                return;
            }
            if (!server.publishServer(net.minecraft.server.MinecraftServer.MultiplayerScope.LAN, false, port)) {
                toast("World open nahi ho saka");
                return;
            }
        }
        link.hosting(server.getPort());
        link.invite(friend);
    }
}
