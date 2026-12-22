package com.dysh.ironandwyrm.client.render;

import com.dysh.ironandwyrm.IronAndWyrmMod;
import com.dysh.ironandwyrm.entity.creature.dragon.AbstractDragonEntity;
import com.dysh.ironandwyrm.entity.creature.dragon.DragonElement;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/**
 * GeckoLib 4.4.4 renderer for all 3 elemental dragon bosses sharing dragon.geo.json &amp; dragon.animation.json
 * with per-element textures (fire_dragon.png / ice_dragon.png / storm_dragon.png).
 */
@Environment(EnvType.CLIENT)
public class DragonGeoRenderer extends GeoEntityRenderer<AbstractDragonEntity> {
    public DragonGeoRenderer(EntityRendererFactory.Context ctx, DragonElement element) {
        super(ctx, new DefaultedEntityGeoModel<>(new Identifier(IronAndWyrmMod.MOD_ID, "dragon"), true) {
            private final Identifier texture = new Identifier(
                IronAndWyrmMod.MOD_ID, "textures/entity/" + element.getName() + "_dragon.png"
            );

            @Override
            public Identifier getTextureResource(AbstractDragonEntity animatable) {
                return texture;
            }

            @Override
            public void setCustomAnimations(AbstractDragonEntity animatable, long instanceId, AnimationState<AbstractDragonEntity> animationState) {
                super.setCustomAnimations(animatable, instanceId, animationState);
                this.getBone("jaw").ifPresent(jaw -> {
                    float targetRot = animatable.isBreathing() ? -0.58f : -0.05f;
                    jaw.setRotX(MathHelper.lerp(0.2f, jaw.getRotX(), targetRot));
                });
            }
        });
        this.shadowRadius = 2.6f;
    }
}
