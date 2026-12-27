package com.hp.thermalshockreforged.client;

import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;
import software.bernie.geckolib3.renderers.geo.GeoLayerRenderer;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.entity.ScarletRayEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public final class ScarletRayRenderer extends GeoEntityRenderer<ScarletRayEntity> {
    public ScarletRayRenderer(EntityRendererProvider.Context context) {
        super(context, new Model());
        shadowRadius = 0.4F;
        widthScale = heightScale = 1.25F;
        addLayer(new Glow(this));
    }

    @Override
    public RenderType getRenderType(ScarletRayEntity entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) {
        return RenderType.entityTranslucent(texture);
    }

    private static final class Model extends AnimatedGeoModel<ScarletRayEntity> {
        @Override
        public ResourceLocation getModelResource(ScarletRayEntity entity) {
            return new ResourceLocation(ThermalShockReforged.MOD_ID, "geo/scarlet_ray.geo.json");
        }

        @Override
        public ResourceLocation getTextureResource(ScarletRayEntity entity) {
            return new ResourceLocation(ThermalShockReforged.MOD_ID, "textures/entities/" + entity.texture() + ".png");
        }

        @Override
        public ResourceLocation getAnimationResource(ScarletRayEntity entity) {
            return new ResourceLocation(ThermalShockReforged.MOD_ID, "animations/scarlet_ray.animation.json");
        }
    }

    private static final class Glow extends GeoLayerRenderer<ScarletRayEntity> {
        private static final ResourceLocation TEXTURE = new ResourceLocation(ThermalShockReforged.MOD_ID, "textures/entities/scarletrayglow.png");

        private Glow(ScarletRayRenderer renderer) {
            super(renderer);
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, ScarletRayEntity entity, float swing, float amount, float partialTick, float age, float yaw, float pitch) {
            var model = getEntityModel().getModel(getEntityModel().getModelResource(entity));
            RenderType glow = RenderType.eyes(TEXTURE);
            getRenderer().render(model, entity, partialTick, glow, pose, buffers, buffers.getBuffer(glow), light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
        }
    }
}
