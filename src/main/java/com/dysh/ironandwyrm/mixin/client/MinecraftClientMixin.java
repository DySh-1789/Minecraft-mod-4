package com.dysh.ironandwyrm.mixin.client;

import com.dysh.ironandwyrm.weapon.AbstractFirearmItem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin {
    @Shadow @Nullable public ClientPlayerEntity player;

    @Inject(method = "doAttack", at = @At("HEAD"), cancellable = true)
    private void ironAndWyrm$preventMeleeSwingWithFirearm(CallbackInfoReturnable<Boolean> cir) {
        if (this.player != null && this.player.getMainHandStack().getItem() instanceof AbstractFirearmItem) {
            cir.setReturnValue(false);
        }
    }
}
