package com.crackworldinvite.ui;

import com.crackworldinvite.CrackWorldINviteClient;
import com.crackworldinvite.net.Link;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

public class FriendsScreen extends BaseScreen {
    private static final String[] TABS = {"Online", "Offline", "Pending"};
    private int tab, page, seen;
    private EditBox nameField;

    public FriendsScreen(Screen parent) { super(parent, "Friends"); }

    private List<Link.Friend> rows() {
        return CrackWorldINviteClient.link.friends().stream().filter(f -> switch (tab) {
            case 0 -> f.status().equals("online");
            case 1 -> f.status().equals("offline");
            default -> f.status().equals("in") || f.status().equals("out");
        }).toList();
    }

    @Override
    protected void init() {
        seen = CrackWorldINviteClient.revision;
        int x = width / 2 - 150;
        String typed = nameField != null ? nameField.getValue() : "";
        nameField = new EditBox(font, x, 30, 180, 20, Component.literal("Dost ka username"));
        nameField.setMaxLength(16);
        nameField.setHint(Component.literal("Dost ka username"));
        nameField.setValue(typed);
        addRenderableWidget(nameField);
        button("Request bhejo", x + 185, 30, 115, () -> {
            if (!nameField.getValue().isBlank()) CrackWorldINviteClient.link.add(nameField.getValue().trim());
            nameField.setValue("");
        });

        for (int i = 0; i < TABS.length; i++) {
            int n = i;
            button(TABS[i], x + i * 101, 55, 98, () -> { tab = n; page = 0; rebuild(); }).active = tab != i;
        }

        int y = 82;
        for (String host : CrackWorldINviteClient.link.invites()) {
            button("Join: " + host, x, y, 225, () -> Joiner.join(this, host));
            button("Na", x + 230, y, 70, () -> CrackWorldINviteClient.link.decline(host));
            y += 24;
        }

        List<Link.Friend> rows = rows();
        int perPage = Math.max(1, (height - y - 34) / 24);
        page = Math.min(page, Math.max(0, (rows.size() - 1) / perPage));
        for (Link.Friend f : rows.subList(page * perPage, Math.min(rows.size(), (page + 1) * perPage))) {
            String note = switch (f.status()) {
                case "in" -> " (tumhe request aayi)";
                case "out" -> " (pending)";
                default -> "";
            };
            button(f.name() + note, x, y, 225, () -> { }).active = false;
            if (f.status().equals("in")) {
                button("Accept", x + 230, y, 45, () -> CrackWorldINviteClient.link.add(f.name()));
                button("X", x + 278, y, 22, () -> remove(f.name()));
            } else if (f.status().equals("online")) {
                button("Invite", x + 230, y, 70, () -> CrackWorldINviteClient.invite(f.name()));
            } else {
                button(f.status().equals("out") ? "Cancel" : "Remove", x + 230, y, 70,
                        () -> remove(f.name()));
            }
            y += 24;
        }

        if (rows.size() > perPage) {
            button("<", x, height - 26, 30, () -> { page = Math.max(0, page - 1); rebuild(); });
            button(">", x + 34, height - 26, 30, () -> { page++; rebuild(); });
        }
        button("Wapas", width / 2 - 50, height - 26, 100, this::onClose);
    }

    private void remove(String name) {
        CrackWorldINviteClient.settings.forget(name);
        CrackWorldINviteClient.link.remove(name);
    }

    @Override
    public void tick() {
        if (seen != CrackWorldINviteClient.revision) rebuild();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        if (!CrackWorldINviteClient.link.loggedIn())
            label(graphics, "Login nahi ho (K dabao)", height - 42, 0xFF5555);
    }
}
