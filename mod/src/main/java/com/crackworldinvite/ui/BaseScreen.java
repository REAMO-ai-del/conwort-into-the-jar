package com.crackworldinvite.ui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

abstract class BaseScreen extends Screen {
    protected final Screen parent;

    BaseScreen(Screen parent, String title) {
        super(Text.literal(title));
        this.parent = parent;
    }

    protected ButtonWidget button(String label, int x, int y, int w, Runnable action) {
        return addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> action.run())
                .dimensions(x, y, w, 20).build());
    }

    protected void label(DrawContext context, String text, int y, int color) {
        context.drawCenteredTextWithShadow(textRenderer, Text.literal(text), width / 2, y, color);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        label(context, title.getString(), 12, 0xFFFFFF);
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }
}
