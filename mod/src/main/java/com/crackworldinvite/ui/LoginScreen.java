package com.crackworldinvite.ui;

import com.crackworldinvite.CrackWorldINviteClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;

public class LoginScreen extends BaseScreen {
    private TextFieldWidget relay, user, password;

    public LoginScreen(Screen parent) {
        super(parent, "CrackWorldINvite Login");
    }

    @Override
    protected void init() {
        String oldRelay = relay != null ? relay.getText() : CrackWorldINviteClient.settings.get("relay", "wss://");
        String oldUser = user != null ? user.getText()
                : CrackWorldINviteClient.settings.get("user", client.getSession().getUsername());
        String oldPass = password != null ? password.getText() : "";
        int x = width / 2 - 100;

        relay = field(x, 45, 200, "Relay address", oldRelay);
        user = field(x, 85, 16, "Username", oldUser);
        password = field(x, 125, 32, "Password", oldPass);
        password.setRenderTextProvider((s, i) ->
                OrderedText.styledForwardsVisitedString("*".repeat(s.length()), Style.EMPTY));

        button("Login", x, 155, 98, () -> {
            CrackWorldINviteClient.settings.set("relay", relay.getText().trim());
            CrackWorldINviteClient.settings.set("user", user.getText().trim());
            CrackWorldINviteClient.link.login(relay.getText().trim(), user.getText().trim(), password.getText());
            CrackWorldINviteClient.toast("Connect ho raha hai...");
        });
        button("Wapas", x + 102, 155, 98, this::close);
    }

    private TextFieldWidget field(int x, int y, int max, String name, String value) {
        TextFieldWidget f = new TextFieldWidget(textRenderer, x, y, 200, 20, Text.literal(name));
        f.setMaxLength(max);
        f.setText(value);
        return addDrawableChild(f);
    }

    @Override
    public void tick() {
        // Login hote hi Friends screen khul jati hai
        if (CrackWorldINviteClient.link.loggedIn()
                && CrackWorldINviteClient.link.name().equalsIgnoreCase(user.getText().trim())) {
            client.setScreen(new FriendsScreen(parent));
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        label(context, "Relay address", 34, 0xA0A0A0);
        label(context, "Username (game wala naam)", 74, 0xA0A0A0);
        label(context, "Password (naya account apne aap banta hai)", 114, 0xA0A0A0);
    }
}
