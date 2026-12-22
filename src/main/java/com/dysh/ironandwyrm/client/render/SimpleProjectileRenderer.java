package com.dysh.ironandwyrm.client.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class SimpleProjectileRenderer<T extends Entity> extends EntityRenderer<T> {
    private static final Identifier WHITE_TEX = new Identifier("minecraft", "textures/block/white_concrete.png");
    private final float size;
    private final float r, g, b;

    public SimpleProjectileRenderer(EntityRendererFactory.Context ctx, float size, int colorRgb) {
        super(ctx);
        this.size = size;
        this.r = ((colorRgb >> 16) & 0xFF) / 255.0f;
        this.g = ((colorRgb >> 8) & 0xFF) / 255.0f;
        this.b = (colorRgb & 0xFF) / 255.0f;
    }

    @Override
    public void render(T entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
        matrices.push();
        matrices.multiply(this.dispatcher.getRotation());
        VertexConsumer vc = vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(WHITE_TEX));
        MatrixStack.Entry entry = matrices.peek();
        Matrix4f m = entry.getPositionMatrix();
        float s = size * 0.5f;
        vc.vertex(m, -s, -s, 0).color(r, g, b, 1.0f).texture(0, 1).overlay(OverlayTexture.DEFAULT_UV).light(15728880).normal(entry.getNormalMatrix(), 0, 0, 1).next();
        vc.vertex(m, s, -s, 0).color(r, g, b, 1.0f).texture(1, 1).overlay(OverlayTexture.DEFAULT_UV).light(15728880).normal(entry.getNormalMatrix(), 0, 0, 1).next();
        vc.vertex(m, s, s, 0).color(r, g, b, 1.0f).texture(1, 0).overlay(OverlayTexture.DEFAULT_UV).light(15728880).normal(entry.getNormalMatrix(), 0, 0, 1).next();
        vc.vertex(m, -s, s, 0).color(r, g, b, 1.0f).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(15728880).normal(entry.getNormalMatrix(), 0, 0, 1).next();
        matrices.pop();
        super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
    }

    @Override
    public Identifier getTexture(T entity) {
        return WHITE_TEX;
    }
}
