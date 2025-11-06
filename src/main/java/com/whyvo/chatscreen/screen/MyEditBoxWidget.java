package com.whyvo.chatscreen.screen;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.EditBoxWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;

public class MyEditBoxWidget extends EditBoxWidget {
    public MyEditBoxWidget(TextRenderer textRenderer, int x, int y, int width, int height, Text placeholder, Text message) {
        super(textRenderer, x, y, width, height, placeholder, message, 0xFFE0E0E0, true, 0xFFD0D0D0, true, true);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        return (!input.isEnter()) && super.keyPressed(input);
    }

    @Override
    protected void renderOverlay(DrawContext context) {
    }

    @Override
    protected void drawBox(DrawContext context) {
    }
}