package com.crackworldinvite.ui;

import com.crackworldinvite.CrackWorldINviteClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.network.chat.Component;

import java.io.IOException;

final class Joiner {
    static void join(Screen back, String host) {
        Minecraft mc = Minecraft.getInstance();
        String address;
        try {
            address = CrackWorldINviteClient.link.accept(host);
        } catch (IOException e) {
            CrackWorldINviteClient.toast("Join nahi ho saka");
            return;
        }
        if (mc.level != null) mc.disconnectFromWorld(Component.literal("Joining friend world"));
        ConnectScreen.startConnecting(back, mc, ServerAddress.parseString(address),
                new ServerData(host + " ka world", address, ServerData.Type.OTHER), false, null);
    }
}
