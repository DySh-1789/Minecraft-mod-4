package com.dysh.ironandwyrm.mixin.client;

import com.dysh.ironandwyrm.client.FirearmClientState;
import com.dysh.ironandwyrm.weapon.AbstractFirearmItem;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public abstract class HeldItemRendererMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"), cancellable = true)
    private void ironAndWyrm$hideScopedGunInAds(
        AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand,
        float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices,
        VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci
    ) {
        if (FirearmClientState.getAdsProgress(tickDelta) > 0.72f) {
            ItemStack mainStack = hand == Hand.MAIN_HAND ? item : player.getMainHandStack();
            if (mainStack.getItem() instanceof AbstractFirearmItem firearm && firearm.getProperties().hasSniperScope()) {
                ci.cancel();
            }
        }
    }

    @Inject(
        method = "renderFirstPersonItem",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/item/HeldItemRenderer;renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/render/model/json/ModelTransformationMode;ZLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V")
    )
    private void ironAndWyrm$applyAdsAndRecoil(
        AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand,
        float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices,
        VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci
    ) {
        if (hand != Hand.MAIN_HAND || !(item.getItem() instanceof AbstractFirearmItem)) {
            return;
        }
        float ads = FirearmClientState.getAdsProgress(tickDelta);
        float kick = FirearmClientState.getRecoilKick(tickDelta);
        float armSign = player.getMainArm() == Arm.RIGHT ? 1.0f : -1.0f;
        if (ads > 0.001f) {
            matrices.translate(-0.24f * armSign * ads, 0.08f * ads, 0.14f * ads);
        }
        if (kick > 0.001f) {
            matrices.translate(0.0f, 0.025f * kick, 0.11f * kick);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(6.5f * kick));
        }
    }
}
