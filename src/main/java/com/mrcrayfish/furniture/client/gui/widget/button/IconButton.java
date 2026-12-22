package com.mrcrayfish.furniture.client.gui.widget.button;

import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.resources.Identifier;

/**
 * Author: MrCrayfish
 */
public class IconButton extends Button
{
    private Identifier iconResource;
    private int iconU;
    private int iconV;

    public IconButton(int x, int y, OnPress onPress, Identifier iconResource, int iconU, int iconV)
    {
        super(x, y, 20, 20, CommonComponents.EMPTY, onPress, DEFAULT_NARRATION);
        this.iconResource = iconResource;
        this.iconU = iconU;
        this.iconV = iconV;
    }

    public void setIcon(Identifier iconResource, int iconU, int iconV)
    {
        this.iconResource = iconResource;
        this.iconU = iconU;
        this.iconV = iconV;
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks)
    {
        this.extractDefaultSprite(graphics);
        int color = this.active ? 0xFFFFFFFF : 0xFF808080;
        graphics.blit(RenderPipelines.GUI_TEXTURED, this.iconResource, this.getX() + 2, this.getY() + 2, this.iconU, this.iconV, 16, 16, 256, 256, color);
    }

}
