package com.mrcrayfish.furniture.client.renderer.tileentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mrcrayfish.furniture.tileentity.GrillBlockEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.NonNullList;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Author: MrCrayfish
 */
public class GrillBlockEntityRenderer implements BlockEntityRenderer<GrillBlockEntity, GrillBlockEntityRenderer.State>
{
    private final ItemModelResolver itemModelResolver;

    public GrillBlockEntityRenderer(BlockEntityRendererProvider.Context context)
    {
        this.itemModelResolver = context.itemModelResolver();
    }

    @Override
    public State createRenderState()
    {
        return new State();
    }

    @Override
    public void extractRenderState(GrillBlockEntity blockEntity, State state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress)
    {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        state.grill = this.resolve(blockEntity.getGrill(), blockEntity.getLevel());
        state.fuel = this.resolve(blockEntity.getFuel(), blockEntity.getLevel());
        for(int j = 0; j < state.flips.length; j++)
        {
            state.rotations[j] = blockEntity.getRotations()[j];
            state.flipped[j] = blockEntity.isFlipped(j);
            state.flips[j] = blockEntity.isFlipping(j) ? Mth.clamp((blockEntity.getFlippingCount(j) + partialTicks) / GrillBlockEntity.MAX_FLIPPING_COUNTER, 0F, 1F) : -1F;
        }
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera)
    {
        for(int j = 0; j < state.grill.size(); j++)
        {
            float flip = state.flips[j];
            poseStack.pushPose();
            if(flip >= 0F)
            {
                poseStack.translate(0.0, Math.sin(Math.PI * flip), 0.0);
            }
            poseStack.translate(0.5, 1.0, 0.5);
            poseStack.rotateDegrees(Axis.XP, 90F);
            poseStack.translate(-0.2 + 0.4 * (j % 2), -0.2 + 0.4 * (j / 2), 0.0);
            poseStack.scale(0.375F, 0.375F, 0.375F);
            poseStack.rotateDegrees(Axis.ZP, 90F * state.rotations[j]);
            if(flip >= 0F)
            {
                poseStack.rotateDegrees(Axis.XP, -540F * flip);
            }
            else if(state.flipped[j])
            {
                poseStack.rotateDegrees(Axis.XP, 180F);
            }
            state.grill.get(j).submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            poseStack.popPose();
        }
        for(int j = 0; j < state.fuel.size(); j++)
        {
            poseStack.pushPose();
            poseStack.translate(0.5, 0.85, 0.5);
            poseStack.rotateDegrees(Axis.XP, 90F);
            poseStack.translate(-0.2 + 0.2 * (j % 3), -0.2 + 0.2 * (j / 3), 0.0);
            poseStack.scale(0.375F, 0.375F, 0.375F);
            poseStack.rotateDegrees(Axis.YP, 10F);
            poseStack.rotateDegrees(Axis.ZP, 10F);
            poseStack.rotateDegrees(Axis.XP, 5F);
            state.fuel.get(j).submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            poseStack.popPose();
        }
    }

    private List<ItemStackRenderState> resolve(NonNullList<ItemStack> stacks, @Nullable Level level)
    {
        List<ItemStackRenderState> states = new ArrayList<>();
        for(ItemStack stack : stacks)
        {
            ItemStackRenderState state = new ItemStackRenderState();
            this.itemModelResolver.updateForTopItem(state, stack, ItemDisplayContext.FIXED, level, null, 0);
            states.add(state);
        }
        return states;
    }

    public static class State extends BlockEntityRenderState
    {
        private List<ItemStackRenderState> grill = List.of();
        private List<ItemStackRenderState> fuel = List.of();
        private final int[] rotations = new int[4];
        private final boolean[] flipped = new boolean[4];
        /* How far each item is in its flip, or -1 when it lies still */
        private final float[] flips = new float[4];
    }
}
