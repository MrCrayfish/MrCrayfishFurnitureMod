package com.mrcrayfish.furniture.mixin;

import com.mrcrayfish.furniture.block.LaunchingBlock;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityMixin
{
    @Shadow
    public boolean verticalCollisionBelow;

    @Shadow
    public abstract Vec3 getDeltaMovement();

    @Shadow
    public abstract void setDeltaMovement(Vec3 movement);

    /** Keeps the upward speed that a launching block just gave to the entity that landed on it. */
    @Inject(method = "restituteMovementAfterCollisions", at = @At("HEAD"), cancellable = true)
    private void cfm$keepLaunch(BlockState state, boolean xCollision, boolean zCollision, Vec3 movement, CallbackInfo ci)
    {
        Vec3 speed = this.getDeltaMovement();
        if(this.verticalCollisionBelow && speed.y > 0 && state.getBlock() instanceof LaunchingBlock)
        {
            this.setDeltaMovement(new Vec3(xCollision ? 0 : speed.x, speed.y, zCollision ? 0 : speed.z));
            ci.cancel();
        }
    }
}
