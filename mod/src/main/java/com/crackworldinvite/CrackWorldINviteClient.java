package com.crackworldinvite;

import com.crackworldinvite.net.Link;
import com.crackworldinvite.ui.FriendsScreen;
import com.crackworldinvite.ui.InvitePopupScreen;
import com.crackworldinvite.ui.InviteScreen;
import com.crackworldinvite.ui.LoginScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.toast.SystemToast;
import net.minecraft.client.util.InputUtil;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.text.Text;
import net.minecraft.world.GameMode;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.net.ServerSocket;

public class CrackWorldINviteClient implements ClientModInitializer {
    public static Link link;
    public static final Settings settings = new Settings();
    /** Screens isko dekh kar khud ko refresh karti hain. */
    public static int revision;
    private static boolean restored;

    @Override
    public void onInitializeClient() {
        settings.load();
        link = new Link(new Link.Events() {
            @Override public void changed() { onClient(CrackWorldINviteClient::sync); }
            @Override public void message(String text) { onClient(() -> toast(text)); }
            @Override public void invited(String from) {
                onClient(() -> {
                    MinecraftClient mc = MinecraftClient.getInstance();
                    toast(from + " ne invite kiya! Friends kholo ya ESC dabao");
                    if (mc.currentScreen != null) mc.setScreen(new InvitePopupScreen(mc.currentScreen, from));
                });
            }
        });

        KeyBinding inviteKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.crackworldinvite.invite", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, "category.crackworldinvite"));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (inviteKey.wasPressed()) {
                if (!link.loggedIn()) mc.setScreen(new LoginScreen(null));
                else mc.setScreen(new InviteScreen(null));
            }
            // World band hua to hosting bhi band
            if (mc.getServer() == null) link.hosting(-1);
        });

        ScreenEvents.AFTER_INIT.register((mc, screen, width, height) -> {
            if (!(screen instanceof TitleScreen) && !(screen instanceof GameMenuScreen)) return;
            Screens.getButtons(screen).add(ButtonWidget
                    .builder(Text.literal("LOG"), b -> mc.setScreen(new LoginScreen(screen)))
                    .dimensions(6, height - 44, 30, 20).build());
            if (link.loggedIn()) {
                Screens.getButtons(screen).add(ButtonWidget
                        .builder(Text.literal("Friends"), b -> mc.setScreen(new FriendsScreen(screen)))
                        .dimensions(width / 2 - 40, 6, 80, 20).build());
            }
        });
    }

    private static void onClient(Runnable r) {
        MinecraftClient.getInstance().execute(r);
    }

    private static void sync() {
        revision++;
        if (!link.loggedIn()) {
            restored = false;
            return;
        }
        if (link.friends().isEmpty() && restored) return;
        // Relay restart ho kar friends bhool jaye to mod dobara jod deta hai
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
        SystemToast.add(MinecraftClient.getInstance().getToastManager(),
                SystemToast.Type.PERIODIC_NOTIFICATION, Text.literal("CrackWorldINvite"), Text.literal(text));
    }

    /** Zarurat ho to world ko LAN par kholta hai, phir invite bhejta hai. */
    public static void invite(String friend) {
        MinecraftClient mc = MinecraftClient.getInstance();
        IntegratedServer server = mc.getServer();
        if (server == null) {
            toast("Pehle apna singleplayer world kholo, phir K dabao");
            return;
        }
        if (!server.isRemote()) {
            int port;
            try (ServerSocket s = new ServerSocket(0)) {
                port = s.getLocalPort();
            } catch (IOException e) {
                toast("World open nahi ho saka");
                return;
            }
            server.setOnlineMode(false); // cracked / offline accounts join kar saken
            if (!server.openToLan(GameMode.SURVIVAL, false, port)) {
                toast("World open nahi ho saka");
                return;
            }
        }
        link.hosting(server.getServerPort());
        link.invite(friend);
    }
}
