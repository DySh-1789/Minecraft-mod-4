package com.dysh.ironandwyrm.client.render;

import com.dysh.ironandwyrm.IronAndWyrmMod;
import com.dysh.ironandwyrm.entity.creature.dragon.AbstractDragonEntity;
import com.dysh.ironandwyrm.entity.creature.dragon.DragonElement;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/**
 * GeckoLib 4.4.4 renderer for all 3 elemental dragon bosses sharing dragon.geo.json &amp; dragon.animation.json.
 * Fixes M-11: lets dragon.animation.json drive jaw opening cleanly without sign conflict.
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
        });
        this.shadowRadius = 2.6f;
    }
}
