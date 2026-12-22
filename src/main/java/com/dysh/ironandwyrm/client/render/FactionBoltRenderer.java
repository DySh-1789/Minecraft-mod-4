package com.dysh.ironandwyrm.client.render;

import com.dysh.ironandwyrm.entity.projectile.FactionBoltEntity;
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

@Environment(EnvType.CLIENT)
public class FactionBoltRenderer extends EntityRenderer<FactionBoltEntity> {
    private static final Identifier GLOW_TEX = new Identifier("minecraft", "textures/misc/white.png");

    public FactionBoltRenderer(EntityRendererFactory.Context ctx) {
        super(ctx);
    }

    @Override
    public void render(FactionBoltEntity entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
        boolean arcane = entity.getKind() == FactionBoltEntity.KIND_ARCANE;
        float r = arcane ? 0.35f : 1.0f;
        float g = arcane ? 0.85f : 0.42f;
        float b = arcane ? 1.0f : 0.14f;

        matrices.push();
        matrices.multiply(this.dispatcher.getRotation());
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((entity.age + tickDelta) * 18.0f));

        VertexConsumer vc = vertexConsumers.getBuffer(RenderLayer.getEntityTranslucent(GLOW_TEX));
        MatrixStack.Entry entry = matrices.peek();
        Matrix4f m = entry.getPositionMatrix();
        float s = 0.28f;
        vc.vertex(m, 0, -s, 0).color(r, g, b, 0.78f).texture(0, 1).overlay(OverlayTexture.DEFAULT_UV).light(15728880).normal(entry.getNormalMatrix(), 0, 0, 1).next();
        vc.vertex(m, s, 0, 0).color(r, g, b, 0.78f).texture(1, 1).overlay(OverlayTexture.DEFAULT_UV).light(15728880).normal(entry.getNormalMatrix(), 0, 0, 1).next();
        vc.vertex(m, 0, s, 0).color(r, g, b, 0.78f).texture(1, 0).overlay(OverlayTexture.DEFAULT_UV).light(15728880).normal(entry.getNormalMatrix(), 0, 0, 1).next();
        vc.vertex(m, -s, 0, 0).color(r, g, b, 0.78f).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(15728880).normal(entry.getNormalMatrix(), 0, 0, 1).next();
        matrices.pop();
        super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
    }

    @Override
    public Identifier getTexture(FactionBoltEntity entity) {
        return GLOW_TEX;
    }
}
