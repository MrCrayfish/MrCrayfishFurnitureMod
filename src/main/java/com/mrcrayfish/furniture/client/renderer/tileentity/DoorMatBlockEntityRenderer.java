package com.mrcrayfish.furniture.client.renderer.tileentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mrcrayfish.furniture.block.DoorMatBlock;
import com.mrcrayfish.furniture.tileentity.DoorMatBlockEntity;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * Author: MrCrayfish
 */
public class DoorMatBlockEntityRenderer implements BlockEntityRenderer<DoorMatBlockEntity, DoorMatBlockEntityRenderer.State>
{
    private static final int TEXT_COLOR = 0xFF0A0000;

    private final Font font;

    public DoorMatBlockEntityRenderer(BlockEntityRendererProvider.Context context)
    {
        this.font = context.font();
    }

    @Override
    public State createRenderState()
    {
        return new State();
    }

    @Override
    public void extractRenderState(DoorMatBlockEntity blockEntity, State state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress)
    {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        state.lines = this.font.split(FormattedText.of(blockEntity.getMessage()), 60);
        state.rotation = blockEntity.getBlockState().getValue(DoorMatBlock.DIRECTION).get2DDataValue();
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera)
    {
        if(state.lines.isEmpty())
            return;
        poseStack.pushPose();
        poseStack.translate(0.5, 0.0626, 0.5);
        poseStack.rotateDegrees(Axis.YP, -90F * state.rotation + 180F);
        poseStack.rotateDegrees(Axis.XP, -90F);
        poseStack.scale(0.0125F, -0.0125F, -0.0125F);
        poseStack.translate(0.0, -(state.lines.size() * this.font.lineHeight - 1.0) / 2.0, 0.0);
        for(int j = 0; j < state.lines.size(); j++)
        {
            FormattedCharSequence line = state.lines.get(j);
            collector.submitText(poseStack, -this.font.width(line) / 2F, j * this.font.lineHeight, line, false, Font.DisplayMode.NORMAL, state.lightCoords, TEXT_COLOR, 0, 0);
        }
        poseStack.popPose();
    }

    public static class State extends BlockEntityRenderState
    {
        private List<FormattedCharSequence> lines = List.of();
        private int rotation;
    }
}
