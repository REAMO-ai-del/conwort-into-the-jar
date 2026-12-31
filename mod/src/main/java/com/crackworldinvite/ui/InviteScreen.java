package com.crackworldinvite.ui;

import com.crackworldinvite.CrackWorldINviteClient;
import com.crackworldinvite.net.Link;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;

import java.util.List;

public class InviteScreen extends BaseScreen {
    private int seen;

    public InviteScreen(Screen parent) { super(parent, "World mein invite karo"); }

    private List<Link.Friend> online() {
        return CrackWorldINviteClient.link.friends().stream().filter(f -> f.status().equals("online")).toList();
    }

    @Override
    protected void init() {
        seen = CrackWorldINviteClient.revision;
        int y = 36;
        for (Link.Friend f : online()) {
            if (y > height - 60) break;
            button("Invite " + f.name(), width / 2 - 100, y, 200,
                    () -> CrackWorldINviteClient.invite(f.name()));
            y += 24;
        }
        button("Friends list", width / 2 - 100, height - 28, 98,
                () -> minecraft.gui.setScreen(new FriendsScreen(this)));
        button("Band karo", width / 2 + 2, height - 28, 98, this::onClose);
    }

    @Override
    public void tick() {
        if (seen != CrackWorldINviteClient.revision) rebuild();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        if (online().isEmpty()) label(graphics, "Koi dost online nahi hai", 50, 0xA0A0A0);
    }
}
