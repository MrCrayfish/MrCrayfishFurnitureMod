package com.mrcrayfish.furniture.client.renderer.tileentity;

import net.minecraft.world.phys.AABB;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.mrcrayfish.furniture.block.FurnitureHorizontalBlock;
import com.mrcrayfish.furniture.tileentity.KitchenSinkBlockEntity;
import net.fabricmc.fabric.api.transfer.v1.client.fluid.FluidVariantRendering;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.ARGB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Author: MrCrayfish
 */
public class KitchenSinkBlockEntityRenderer implements BlockEntityRenderer<KitchenSinkBlockEntity, KitchenSinkBlockEntityRenderer.State>
{
    private final AABB basin;

    public KitchenSinkBlockEntityRenderer(BlockEntityRendererProvider.Context context)
    {
        this(new AABB(2, 10, 2, 12, 15, 14));
    }

    /** @param basin the room for the fluid in pixels, in a sink that looks to the west */
    public KitchenSinkBlockEntityRenderer(AABB basin)
    {
        this.basin = basin;
    }

    @Override
    public State createRenderState()
    {
        return new State();
    }

    @Override
    public void extractRenderState(KitchenSinkBlockEntity blockEntity, State state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress)
    {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        FluidVariant fluid = blockEntity.getTank().variant;
        state.sprite = fluid.isBlank() ? null : Minecraft.getInstance().getModelManager().getFluidStateModelSet().get(fluid.getFluid().defaultFluidState()).stillMaterial().sprite();
        state.color = fluid.isBlank() ? 0 : ARGB.opaque(FluidVariantRendering.getColor(fluid));
        state.level = (float) blockEntity.getTank().amount / KitchenSinkBlockEntity.CAPACITY;
        state.rotation = blockEntity.getBlockState().getValue(FurnitureHorizontalBlock.DIRECTION).get2DDataValue();
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera)
    {
        TextureAtlasSprite sprite = state.sprite;
        if(sprite == null)
            return;
        poseStack.pushPose();
        poseStack.translate(0.5, 0.5, 0.5);
        poseStack.rotateDegrees(Axis.YP, state.rotation * -90F - 90F);
        poseStack.translate(-0.5, -0.5, -0.5);
        float minX = (float) this.basin.minX / 16F;
        float maxX = (float) this.basin.maxX / 16F;
        float minZ = (float) this.basin.minZ / 16F;
        float maxZ = (float) this.basin.maxZ / 16F;
        float y = (float) (this.basin.minY + this.basin.getYsize() * state.level) / 16F;
        float maxU = sprite.getU(maxZ - minZ);
        float maxV = sprite.getV(maxX - minX);
        collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(TextureAtlas.LOCATION_BLOCKS), (pose, consumer) -> {
            vertex(consumer, pose, state, minX, y, minZ, maxU, sprite.getV0());
            vertex(consumer, pose, state, minX, y, maxZ, sprite.getU0(), sprite.getV0());
            vertex(consumer, pose, state, maxX, y, maxZ, sprite.getU0(), maxV);
            vertex(consumer, pose, state, maxX, y, minZ, maxU, maxV);
        });
        poseStack.popPose();
    }

    private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, State state, float x, float y, float z, float u, float v)
    {
        consumer.addVertex(pose, x, y, z).setColor(state.color).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(state.lightCoords).setNormal(pose, 0.0F, 1.0F, 0.0F);
    }

    public static class State extends BlockEntityRenderState
    {
        @Nullable
        private TextureAtlasSprite sprite;
        private int color;
        private float level;
        private int rotation;
    }
}
