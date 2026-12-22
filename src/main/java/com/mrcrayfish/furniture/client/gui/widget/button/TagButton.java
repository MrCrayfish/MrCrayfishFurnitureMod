package com.mrcrayfish.furniture.client.gui.widget.button;

import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import com.mrcrayfish.furniture.client.event.CreativeScreenEvents;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/**
 * Author: MrCrayfish
 */
public class TagButton extends Button
{
    private static final Identifier TAB = Identifier.withDefaultNamespace("advancements/tab_left_middle");
    private static final Identifier SELECTED_TAB = Identifier.withDefaultNamespace("advancements/tab_left_middle_selected");

    private final CreativeScreenEvents.TagFilter category;
    private final ItemStack stack;
    private boolean toggled;

    public TagButton(int x, int y, CreativeScreenEvents.TagFilter category, OnPress onPress)
    {
        super(x, y, 32, 28, CommonComponents.EMPTY, onPress, DEFAULT_NARRATION);
        this.category = category;
        this.stack = category.getIcon();
        this.toggled = category.isEnabled();
        this.setTooltip(Tooltip.create(category.getName()));
    }

    public CreativeScreenEvents.TagFilter getCategory()
    {
        return this.category;
    }

    @Override
    public void onPress(InputWithModifiers input)
    {
        this.toggled = !this.toggled;
        this.category.setEnabled(this.toggled);
        super.onPress(input);
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks)
    {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, this.toggled ? SELECTED_TAB : TAB, this.getX(), this.getY(), 32, 28);
        graphics.item(this.stack, this.getX() + 9, this.getY() + 6);
    }

    public void updateState()
    {
        this.toggled = this.category.isEnabled();
    }

}
