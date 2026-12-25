package com.matthewperiut.entris.client;

import com.matthewperiut.entris.Entris;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class ShowInventoryButton extends Button {
    private static final ResourceLocation BUTTON = sprite("chest_button");
    private static final ResourceLocation SLOT = sprite("chest_slot");
    private static final ResourceLocation HIGHLIGHT = sprite("chest_highlight");
    private static final ResourceLocation OPEN = sprite("chest_open");
    private static final ResourceLocation CLOSED = sprite("chest");

    public boolean open;

    public ShowInventoryButton(int x, int y, OnPress onPress) {
        super(x, y, 18, 18, Component.literal("Show Inventory"), onPress, DEFAULT_NARRATION);
    }

    private static ResourceLocation sprite(String name) {
        return Entris.id("container/enchanting_table/" + name);
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        graphics.blitSprite(open ? SLOT : BUTTON, getX(), getY(), getWidth(), getHeight());
        if (isHovered())
            graphics.blitSprite(HIGHLIGHT, getX(), getY(), getWidth(), getHeight());
        graphics.blitSprite(open ? OPEN : CLOSED, getX(), getY(), getWidth(), getHeight());
    }
}
