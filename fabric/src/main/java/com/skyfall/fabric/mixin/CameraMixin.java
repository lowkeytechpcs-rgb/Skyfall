package com.skyfall.fabric.mixin;

import com.skyfall.fabric.SkyfallAccess;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Adds a restrained, fall-speed-driven cinematic camera bank without changing player rotation. */
@Mixin(Camera.class)
public abstract class CameraMixin {
    @Inject(method = "update", at = @At("TAIL"))
    private void skyfall$cinematicCamera(net.minecraft.world.BlockView area, Entity focusedEntity,
            boolean thirdPerson, boolean inverseView, float tickDelta, CallbackInfo ci) {
        var c = SkyfallAccess.controller();
        if (c == null || !c.cameraActive() || focusedEntity == null) return;
        Camera self = (Camera)(Object)this;
        float orbit = c.orbitAngle() * 0.08f;
        float speed = c.speedFactor();
        float bank = (float)Math.sin(c.activeSeconds() * 2.4f) * speed * 1.8f;
        float yaw = focusedEntity.getYaw() + (thirdPerson ? orbit : orbit * 0.35f);
        float pitch = focusedEntity.getPitch() * 0.72f + bank;
        self.setRotation(yaw, pitch);
    }
}
