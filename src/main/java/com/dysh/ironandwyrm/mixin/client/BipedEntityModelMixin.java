package com.dysh.ironandwyrm.mixin.client;

import com.dysh.ironandwyrm.weapon.AbstractFirearmItem;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Arm;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BipedEntityModel.class)
public abstract class BipedEntityModelMixin<T extends LivingEntity> {
    @Shadow @Final public ModelPart head;
    @Shadow @Final public ModelPart rightArm;
    @Shadow @Final public ModelPart leftArm;

    @Inject(method = "setAngles(Lnet/minecraft/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void ironAndWyrm$twoHandedFirearmPose(T entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch, CallbackInfo ci) {
        if (entity.getMainHandStack().getItem() instanceof AbstractFirearmItem) {
            boolean rightHanded = entity.getMainArm() == Arm.RIGHT;
            ModelPart main = rightHanded ? this.rightArm : this.leftArm;
            ModelPart support = rightHanded ? this.leftArm : this.rightArm;
            float sign = rightHanded ? 1.0f : -1.0f;

            main.yaw = -0.1f * sign + this.head.yaw;
            support.yaw = 0.42f * sign + this.head.yaw;
            main.pitch = (float) (-Math.PI / 2.0) + this.head.pitch;
            support.pitch = (float) (-Math.PI / 2.0) + this.head.pitch + 0.08f;
            main.roll = 0.0f;
            support.roll = 0.0f;
        }
    }
}
