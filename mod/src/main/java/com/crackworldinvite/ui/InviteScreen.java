package com.crackworldinvite.ui;

import com.crackworldinvite.CrackWorldINviteClient;
import com.crackworldinvite.net.Link;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;

import java.util.List;

/** K dabane par khulti hai. */
public class InviteScreen extends BaseScreen {
    private int seen;

    public InviteScreen(Screen parent) {
        super(parent, "World mein invite karo");
    }

    private List<Link.Friend> online() {
        return CrackWorldINviteClient.link.friends().stream().filter(f -> f.status().equals("online")).toList();
    }

    @Override
    protected void init() {
        seen = CrackWorldINviteClient.revision;
        int y = 36;
        for (Link.Friend f : online()) {
            if (y > height - 60) break;
            button("Invite " + f.name(), width / 2 - 100, y, 200, () -> CrackWorldINviteClient.invite(f.name()));
            y += 24;
        }
        button("Friends list", width / 2 - 100, height - 28, 98, () -> client.setScreen(new FriendsScreen(this)));
        button("Band karo", width / 2 + 2, height - 28, 98, this::close);
    }

    @Override
    public void tick() {
        if (seen != CrackWorldINviteClient.revision) clearAndInit();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        if (online().isEmpty()) label(context, "Koi dost online nahi hai", 50, 0xA0A0A0);
    }
}
