package com.skyfall.fabric.mixin;
import com.skyfall.core.Pose;
import com.skyfall.fabric.SkyfallAccess;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.model.ModelPart;
/** Applies Skyfall's smoothly blended pose to the local player's rendered model only. */
@Mixin(PlayerEntityModel.class)
public abstract class PlayerEntityModelMixin {
    @Shadow public ModelPart head;
    @Shadow public ModelPart body;
    @Shadow public ModelPart rightArm;
    @Shadow public ModelPart leftArm;
    @Shadow public ModelPart rightLeg;
    @Shadow public ModelPart leftLeg;
    @Inject(method = "setAngles", at = @At("TAIL"))
    private void skyfall$applyPose(AbstractClientPlayerEntity player, CallbackInfo ci) {
        var c = SkyfallAccess.controller();
        if (c == null || player != net.minecraft.client.MinecraftClient.getInstance().player) return;
        float w = c.poseWeight();
        if (w <= 0.001f) return;
        Pose p = c.currentPose();
        float k = (float)Math.PI / 180f * w;
        head.pitch += p.v[Pose.HEAD_X] * k; head.yaw += p.v[Pose.HEAD_Y] * k;
        rightArm.pitch += p.v[Pose.R_ARM_X] * k; rightArm.yaw += p.v[Pose.R_ARM_Y] * k; rightArm.roll += p.v[Pose.R_ARM_Z] * k;
        leftArm.pitch += p.v[Pose.L_ARM_X] * k; leftArm.yaw += p.v[Pose.L_ARM_Y] * k; leftArm.roll += p.v[Pose.L_ARM_Z] * k;
        rightLeg.pitch += p.v[Pose.R_LEG_X] * k; rightLeg.roll += p.v[Pose.R_LEG_Z] * k;
        leftLeg.pitch += p.v[Pose.L_LEG_X] * k; leftLeg.roll += p.v[Pose.L_LEG_Z] * k;
        body.pitch += p.v[Pose.BODY_PITCH] * k;
    }
}
