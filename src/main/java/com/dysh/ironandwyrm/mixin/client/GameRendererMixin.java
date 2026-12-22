package com.dysh.ironandwyrm.mixin.client;

import com.dysh.ironandwyrm.client.FirearmClientState;
import com.dysh.ironandwyrm.weapon.AbstractFirearmItem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void ironAndWyrm$applyAdsZoom(Camera camera, float tickDelta, boolean changingFov, CallbackInfoReturnable<Double> cir) {
        float ads = FirearmClientState.getAdsProgress(tickDelta);
        if (!changingFov || ads <= 0.001f) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || !client.options.getPerspective().isFirstPerson()) {
            return;
        }
        ItemStack stack = client.player.getMainHandStack();
        if (stack.getItem() instanceof AbstractFirearmItem firearm) {
            double baseFov = cir.getReturnValue();
            float targetMult = firearm.getProperties().adsFovMultiplier();
            if (!Float.isFinite(targetMult)) {
                return;
            }
            double zoomMult = Math.max(0.1, Math.min(1.5, 1.0 - (1.0 - targetMult) * ads));
            cir.setReturnValue(baseFov * zoomMult);
        }
    }
}
