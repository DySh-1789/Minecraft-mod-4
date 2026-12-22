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
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class DragonBreathRenderer extends EntityRenderer<DragonBreathEntity> {
    private static final Identifier WHITE_TEX = new Identifier("minecraft", "textures/block/white_concrete.png");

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
        VertexConsumer vc = vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(WHITE_TEX));
        Matrix4f m = matrices.peek().getPositionMatrix();
        float s = 0.48f;
        vc.vertex(m, -s, -s, 0).color(r, g, b, 1.0f).texture(0, 1).overlay(OverlayTexture.DEFAULT_UV).light(15728880).normal(0, 0, 1).next();
        vc.vertex(m, s, -s, 0).color(r, g, b, 1.0f).texture(1, 1).overlay(OverlayTexture.DEFAULT_UV).light(15728880).normal(0, 0, 1).next();
        vc.vertex(m, s, s, 0).color(r, g, b, 1.0f).texture(1, 0).overlay(OverlayTexture.DEFAULT_UV).light(15728880).normal(0, 0, 1).next();
        vc.vertex(m, -s, s, 0).color(r, g, b, 1.0f).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(15728880).normal(0, 0, 1).next();
        matrices.pop();
        super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
    }

    @Override
    public Identifier getTexture(DragonBreathEntity entity) {
        return WHITE_TEX;
    }
}
