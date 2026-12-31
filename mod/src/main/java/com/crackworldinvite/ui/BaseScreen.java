package com.crackworldinvite.ui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

abstract class BaseScreen extends Screen {
    protected final Screen parent;

    BaseScreen(Screen parent, String title) {
        super(Component.literal(title));
        this.parent = parent;
    }

    protected Button button(String label, int x, int y, int w, Runnable action) {
        return addRenderableWidget(Button.builder(Component.literal(label), b -> action.run())
                .bounds(x, y, w, 20).build());
    }

    protected void label(GuiGraphicsExtractor graphics, String text, int y, int color) {
        graphics.centeredText(font, Component.literal(text), width / 2, y, color | 0xFF000000);
    }

    protected void rebuild() {
        clearWidgets();
        init();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        label(graphics, title.getString(), 12, 0xFFFFFF);
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }
}
