package com.dysh.ironandwyrm.client.render;

import com.dysh.ironandwyrm.entity.creature.dragon.DragonPartEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.util.Identifier;

/**
 * Empty renderer for invisible {@link DragonPartEntity} hitboxes (still visible with F3+B).
 */
@Environment(EnvType.CLIENT)
public class EmptyPartRenderer extends EntityRenderer<DragonPartEntity> {
    private static final Identifier EMPTY = new Identifier("minecraft", "textures/misc/white.png");

    public EmptyPartRenderer(EntityRendererFactory.Context ctx) {
        super(ctx);
    }

    @Override
    public Identifier getTexture(DragonPartEntity entity) {
        return EMPTY;
    }
}
