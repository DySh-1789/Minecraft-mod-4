package com.dysh.ironandwyrm.client.render;

import com.dysh.ironandwyrm.entity.projectile.DragonBreathEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;

/**
 * Translucent glowing multi-layer elemental orb renderer for dragon breath (fixes M-18).
 */
@Environment(EnvType.CLIENT)
public class DragonBreathRenderer extends EntityRenderer<DragonBreathEntity> {
    private static final Identifier GLOW_TEX = new Identifier("minecraft", "textures/misc/white.png");

    public DragonBreathRenderer(EntityRendererFactory.Context ctx) {
        super(ctx);
    }

    @Override
    public void render(DragonBreathEntity entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
        int argb = entity.getElement().getColor();
        float r = ((argb >> 16) & 0xFF) / 255.0f;
        float g = ((argb >> 8) & 0xFF) / 255.0f;
        float b = (argb & 0xFF) / 255.0f;

        matrices.push();
        matrices.multiply(this.dispatcher.getRotation());
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((entity.age + tickDelta) * 14.0f));

        VertexConsumer vc = vertexConsumers.getBuffer(RenderLayer.getEntityTranslucent(GLOW_TEX));
        MatrixStack.Entry entry = matrices.peek();
        Matrix4f m = entry.getPositionMatrix();

        // Outer translucent elemental halo (diamond silhouette via rotated quad)
        float outer = 0.52f;
        vc.vertex(m, 0, -outer, 0).color(r, g, b, 0.35f).texture(0, 1).overlay(OverlayTexture.DEFAULT_UV).light(15728880).normal(entry.getNormalMatrix(), 0, 0, 1).next();
        vc.vertex(m, outer, 0, 0).color(r, g, b, 0.35f).texture(1, 1).overlay(OverlayTexture.DEFAULT_UV).light(15728880).normal(entry.getNormalMatrix(), 0, 0, 1).next();
        vc.vertex(m, 0, outer, 0).color(r, g, b, 0.35f).texture(1, 0).overlay(OverlayTexture.DEFAULT_UV).light(15728880).normal(entry.getNormalMatrix(), 0, 0, 1).next();
        vc.vertex(m, -outer, 0, 0).color(r, g, b, 0.35f).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(15728880).normal(entry.getNormalMatrix(), 0, 0, 1).next();

        // Inner bright core
        float inner = 0.28f;
        float cr = Math.min(1.0f, r + 0.35f);
        float cg = Math.min(1.0f, g + 0.35f);
        float cb = Math.min(1.0f, b + 0.35f);
        vc.vertex(m, -inner, -inner, 0.01f).color(cr, cg, cb, 0.85f).texture(0, 1).overlay(OverlayTexture.DEFAULT_UV).light(15728880).normal(entry.getNormalMatrix(), 0, 0, 1).next();
        vc.vertex(m, inner, -inner, 0.01f).color(cr, cg, cb, 0.85f).texture(1, 1).overlay(OverlayTexture.DEFAULT_UV).light(15728880).normal(entry.getNormalMatrix(), 0, 0, 1).next();
        vc.vertex(m, inner, inner, 0.01f).color(cr, cg, cb, 0.85f).texture(1, 0).overlay(OverlayTexture.DEFAULT_UV).light(15728880).normal(entry.getNormalMatrix(), 0, 0, 1).next();
        vc.vertex(m, -inner, inner, 0.01f).color(cr, cg, cb, 0.85f).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(15728880).normal(entry.getNormalMatrix(), 0, 0, 1).next();

        matrices.pop();
        super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
    }

    @Override
    public Identifier getTexture(DragonBreathEntity entity) {
        return GLOW_TEX;
    }
}
