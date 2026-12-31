package com.crackworldinvite.ui;

import com.crackworldinvite.CrackWorldINviteClient;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;

public class LoginScreen extends BaseScreen {
    private EditBox relay, user, password;

    public LoginScreen(Screen parent) { super(parent, "CrackWorldINvite Login"); }

    @Override
    protected void init() {
        String oldRelay = relay != null ? relay.getValue()
                : CrackWorldINviteClient.settings.get("relay", "wss://");
        String oldUser = user != null ? user.getValue()
                : CrackWorldINviteClient.settings.get("user", minecraft.getUser().getName());
        String oldPass = password != null ? password.getValue() : "";
        int x = width / 2 - 100;

        relay = field(x, 45, 200, "Relay address", oldRelay);
        user = field(x, 85, 16, "Username", oldUser);
        password = field(x, 125, 32, "Password", oldPass);
        password.addFormatter((s, i) -> FormattedCharSequence.forward("*".repeat(s.length()), Style.EMPTY));

        button("Login", x, 155, 98, () -> {
            String address = relay.getValue().trim();
            String player = user.getValue().trim();
            if (!address.startsWith("wss://") || address.length() <= 6) {
                CrackWorldINviteClient.toast("Pehle live relay ka wss:// address dalo");
                return;
            }
            if (!player.matches("[A-Za-z0-9_]{3,16}")) {
                CrackWorldINviteClient.toast("Username 3-16 letters, numbers ya _ ka ho");
                return;
            }
            if (password.getValue().length() < 4) {
                CrackWorldINviteClient.toast("Password kam se kam 4 characters");
                return;
            }
            CrackWorldINviteClient.settings.set("relay", address);
            CrackWorldINviteClient.settings.set("user", player);
            CrackWorldINviteClient.toast("Relay se connect ho raha hai...");
            CrackWorldINviteClient.link.login(address, player, password.getValue());
        });
        button("Wapas", x + 102, 155, 98, this::onClose);
    }

    private EditBox field(int x, int y, int max, String name, String value) {
        EditBox f = new EditBox(font, x, y, 200, 20, Component.literal(name));
        f.setMaxLength(max);
        f.setValue(value);
        return addRenderableWidget(f);
    }

    @Override
    public void tick() {
        if (CrackWorldINviteClient.link.loggedIn()
                && CrackWorldINviteClient.link.name().equalsIgnoreCase(user.getValue().trim())) {
            minecraft.gui.setScreen(new FriendsScreen(parent));
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        label(graphics, "Relay address", 34, 0xA0A0A0);
        label(graphics, "Username (game wala naam)", 74, 0xA0A0A0);
        label(graphics, "Password (naya account apne aap banta hai)", 114, 0xA0A0A0);
        String status = CrackWorldINviteClient.status;
        if (!status.isBlank()) label(graphics, status, 190, status.startsWith("Login ho gaya") ? 0x55FF55 : 0xFF7777);
    }
}
