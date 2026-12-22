package com.mrcrayfish.furniture.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mrcrayfish.furniture.FurnitureConfig;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.BlockOutlineRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Author: MrCrayfish
 */
public class ClientEvents
{
    private static final int GREEN = 0xFF00FF00;

    /** Draws the collision shape in place of the selection box when the settings ask for it. */
    static boolean drawCollisionShape(LevelRenderContext context, BlockOutlineRenderState outline)
    {
        Minecraft minecraft = Minecraft.getInstance();
        if(!FurnitureConfig.get().drawCollisionShapes() || minecraft.level == null)
        {
            return true;
        }
        BlockPos pos = outline.pos();
        VoxelShape shape = minecraft.level.getBlockState(pos).getCollisionShape(minecraft.level, pos);
        if(!shape.isEmpty())
        {
            Vec3 camera = context.levelState().cameraRenderState.pos;
            PoseStack poseStack = context.poseStack();
            poseStack.pushPose();
            poseStack.translate(pos.getX() - camera.x, pos.getY() - camera.y, pos.getZ() - camera.z);
            context.submitNodeCollector().submitShapeOutline(poseStack, shape, RenderTypes.lines(), GREEN, minecraft.gameRenderer.gameRenderState().windowRenderState.appropriateLineWidth, false);
            poseStack.popPose();
        }
        return false;
    }
}
