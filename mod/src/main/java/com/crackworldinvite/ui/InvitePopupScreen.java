package com.crackworldinvite.ui;

import com.crackworldinvite.CrackWorldINviteClient;
import net.minecraft.client.gui.screens.Screen;

public class InvitePopupScreen extends BaseScreen {
    private final String host;

    public InvitePopupScreen(Screen parent, String host) {
        super(parent, host + " tumhe apne world mein bula raha hai");
        this.host = host;
    }

    @Override
    protected void init() {
        button("Accept", width / 2 - 100, height / 2, 98, () -> Joiner.join(parent, host));
        button("Decline", width / 2 + 2, height / 2, 98, () -> {
            CrackWorldINviteClient.link.decline(host);
            onClose();
        });
    }
}
