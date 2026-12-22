package com.dysh.ironandwyrm.client.render;

import com.dysh.ironandwyrm.IronAndWyrmMod;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

@Environment(EnvType.CLIENT)
public class CreatureGeoRenderer<T extends Entity & GeoEntity> extends GeoEntityRenderer<T> {
    public CreatureGeoRenderer(EntityRendererFactory.Context ctx, String assetName, boolean turnsHead, float shadowRadius) {
        super(ctx, new DefaultedEntityGeoModel<>(new Identifier(IronAndWyrmMod.MOD_ID, assetName), turnsHead));
        this.shadowRadius = shadowRadius;
    }
}
