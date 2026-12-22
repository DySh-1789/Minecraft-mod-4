package com.dysh.ironandwyrm.client.render;

import com.dysh.ironandwyrm.IronAndWyrmMod;
import com.dysh.ironandwyrm.entity.npc.AbstractFactionNpcEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/**
 * Shared GeckoLib 4.4.4 renderer for all 10 sentient faction NPCs.
 * Uses npc_humanoid.geo.json &amp; npc_humanoid.animation.json with per-NPC textures and scale.
 */
@Environment(EnvType.CLIENT)
public class NpcGeoRenderer<T extends AbstractFactionNpcEntity> extends GeoEntityRenderer<T> {
    private final float modelScale;

    public NpcGeoRenderer(EntityRendererFactory.Context ctx, String textureName, float modelScale) {
        super(ctx, new DefaultedEntityGeoModel<T>(new Identifier(IronAndWyrmMod.MOD_ID, "npc_humanoid"), true) {
            private final Identifier texture = new Identifier(IronAndWyrmMod.MOD_ID, "textures/entity/npc/" + textureName + ".png");

            @Override
            public Identifier getTextureResource(T animatable) {
                return texture;
            }
        });
        this.modelScale = modelScale;
        this.shadowRadius = 0.5f * modelScale;
    }

    @Override
    public void preRender(
        MatrixStack poseStack,
        T animatable,
        BakedGeoModel model,
        VertexConsumerProvider bufferSource,
        VertexConsumer buffer,
        boolean isReRender,
        float partialTick,
        int packedLight,
        int packedOverlay,
        float red,
        float green,
        float blue,
        float alpha
    ) {
        super.preRender(poseStack, animatable, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
        if (!isReRender) {
            poseStack.scale(modelScale, modelScale, modelScale);
        }
    }
}
