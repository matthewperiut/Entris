package com.matthewperiut.entris.client;

import com.matthewperiut.entris.Entris;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class ShowInventoryButton extends Button {
    private static final Identifier BUTTON = sprite("chest_button");
    private static final Identifier SLOT = sprite("chest_slot");
    private static final Identifier HIGHLIGHT = sprite("chest_highlight");
    private static final Identifier OPEN = sprite("chest_open");
    private static final Identifier CLOSED = sprite("chest");

    public boolean open;

    public ShowInventoryButton(int x, int y, OnPress onPress) {
        super(x, y, 18, 18, Component.literal("Show Inventory"), onPress, DEFAULT_NARRATION);
    }

    private static Identifier sprite(String name) {
        return Entris.id("container/enchanting_table/" + name);
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, open ? SLOT : BUTTON, getX(), getY(), getWidth(), getHeight());
        if (isHovered())
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, HIGHLIGHT, getX(), getY(), getWidth(), getHeight());
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, open ? OPEN : CLOSED, getX(), getY(), getWidth(), getHeight());
    }
}
