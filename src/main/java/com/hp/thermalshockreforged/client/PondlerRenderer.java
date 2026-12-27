package com.hp.thermalshockreforged.client;

import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.entity.PondlerEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public final class PondlerRenderer extends GeoEntityRenderer<PondlerEntity> {
    public PondlerRenderer(EntityRendererProvider.Context context) {
        super(context, new Model());
        shadowRadius = 0.2F;
    }

    @Override
    public RenderType getRenderType(PondlerEntity entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) {
        return RenderType.entityTranslucent(texture);
    }

    private static final class Model extends AnimatedGeoModel<PondlerEntity> {
        @Override
        public ResourceLocation getModelResource(PondlerEntity entity) {
            return new ResourceLocation(ThermalShockReforged.MOD_ID, "geo/pondler.geo.json");
        }

        @Override
        public ResourceLocation getTextureResource(PondlerEntity entity) {
            return new ResourceLocation(ThermalShockReforged.MOD_ID, "textures/entities/" + entity.texture() + ".png");
        }

        @Override
        public ResourceLocation getAnimationResource(PondlerEntity entity) {
            return new ResourceLocation(ThermalShockReforged.MOD_ID, "animations/pondler.animation.json");
        }
    }
}
