package com.skyfall.fabric.mixin;

import com.skyfall.fabric.SkyfallAccess;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.BlockView;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Third-person cinematic orbit camera. The desired camera ray is clipped against
 * solid block shapes so the camera cannot intentionally pass through walls.
 * It never changes entity yaw, pitch, velocity, or server-side movement.
 */
@Mixin(Camera.class)
public abstract class CameraMixin {
    @Inject(method = "update", at = @At("TAIL"))
    private void skyfall$cinematicOrbit(BlockView area, Entity focusedEntity,
            boolean thirdPerson, boolean inverseView, float tickDelta, CallbackInfo ci) {
        var c = SkyfallAccess.controller();
        if (c == null || !c.cameraActive() || !thirdPerson || focusedEntity == null) return;

        float distance = c.cameraDistance();
        if (distance < 0.05f) return;

        // Short, eased zoom punches add emphasis without changing player movement.
        float speedForZoom = MathHelper.clamp(c.speedFactor(), 0.0f, 1.5f);
        double pulse = Math.pow(Math.max(0.0, Math.sin(c.activeSeconds() * 2.6)), 8.0);
        distance *= (float)(1.0 - 0.10 * speedForZoom * pulse);
        distance = Math.max(0.35f, distance);

        // orbitAngle is maintained in degrees by the core controller.
        float orbitYaw = focusedEntity.getYaw() + c.orbitAngle();
        float yawRad = orbitYaw * MathHelper.RADIANS_PER_DEGREE;
        float speed = c.speedFactor();

        // Ease the camera above the subject during fast falls for a more heroic angle.
        double elevation = 0.20 + 0.16 * speed;
        double horizontal = Math.sqrt(Math.max(0.0, 1.0 - elevation * elevation));
        double dx = -MathHelper.sin(yawRad) * distance * horizontal;
        double dz =  MathHelper.cos(yawRad) * distance * horizontal;
        double dy = distance * elevation;

        Vec3d target = focusedEntity.getCameraPosVec(tickDelta);
        Vec3d desired = target.add(dx, dy, dz);

        // Raycast from the subject toward the camera and stop just before the first wall.
        var hit = area.raycast(new RaycastContext(target, desired,
                ShapeType.COLLIDER, FluidHandling.NONE, focusedEntity));
        Vec3d cameraPos = hit.getType() == HitResult.Type.MISS
                ? desired
                : hit.getPos().subtract(desired.subtract(target).normalize().multiply(0.18));

        Camera self = (Camera)(Object)this;
        self.setPos(cameraPos);

        // Keep the lens aimed at the player rather than inheriting vanilla's shoulder view.
        Vec3d look = target.subtract(cameraPos);
        double flat = Math.sqrt(look.x * look.x + look.z * look.z);
        float lookYaw = (float)(MathHelper.atan2(look.z, look.x) * MathHelper.DEGREES_PER_RADIAN) - 90.0f;
        float lookPitch = (float)(-MathHelper.atan2(look.y, flat) * MathHelper.DEGREES_PER_RADIAN);
        float bank = (float)Math.sin(c.activeSeconds() * 2.1f) * speed * 1.4f;
        self.setRotation(lookYaw, MathHelper.clamp(lookPitch + bank, -80.0f, 80.0f));
    }
}
