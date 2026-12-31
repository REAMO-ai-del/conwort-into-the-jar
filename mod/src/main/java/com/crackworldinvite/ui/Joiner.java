package com.crackworldinvite.ui;

import com.crackworldinvite.CrackWorldINviteClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;

import java.io.IOException;

final class Joiner {
    static void join(Screen back, String host) {
        MinecraftClient mc = MinecraftClient.getInstance();
        String address;
        try {
            address = CrackWorldINviteClient.link.accept(host);
        } catch (IOException e) {
            CrackWorldINviteClient.toast("Join nahi ho saka");
            return;
        }
        Screen parent = back;
        if (mc.world != null) {          // apne world se pehle bahar niklo
            mc.world.disconnect();
            mc.disconnect();
            parent = new TitleScreen();
        }
        ConnectScreen.connect(parent, mc, ServerAddress.parse(address),
                new ServerInfo(host + " ka world", address, ServerInfo.ServerType.OTHER), false, null);
    }
}
