package com.dysh.ironandwyrm.client.render;

import com.dysh.ironandwyrm.IronAndWyrmMod;
import com.dysh.ironandwyrm.block.entity.AutoTurretBlockEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.DefaultedBlockGeoModel;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

@Environment(EnvType.CLIENT)
public class AutoTurretGeoRenderer extends GeoBlockRenderer<AutoTurretBlockEntity> {
    public AutoTurretGeoRenderer() {
        super(new DefaultedBlockGeoModel<>(new Identifier(IronAndWyrmMod.MOD_ID, "auto_turret")) {
            @Override
            public void setCustomAnimations(AutoTurretBlockEntity animatable, long instanceId, AnimationState<AutoTurretBlockEntity> animationState) {
                super.setCustomAnimations(animatable, instanceId, animationState);
                float yaw = MathHelper.lerpAngleDegrees(animationState.getPartialTick(), animatable.getPrevTargetYaw(), animatable.getTargetYaw());
                if (!Float.isFinite(yaw)) {
                    return;
                }
                this.getBone("head").ifPresent(head ->
                    head.setRotY((float) Math.toRadians(180.0f - yaw))
                );
            }
        });
    }
}
