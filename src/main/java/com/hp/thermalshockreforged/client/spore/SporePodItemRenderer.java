package com.hp.thermalshockreforged.client.spore;

import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.renderers.geo.GeoItemRenderer;

import com.hp.thermalshockreforged.entity.spore.block.SporePodItem;
import net.minecraft.client.renderer.*;
import net.minecraft.resources.ResourceLocation;

final class SporePodItemRenderer extends GeoItemRenderer<SporePodItem> {
    SporePodItemRenderer() { super(new Model()); }

    @Override
    public RenderType getRenderType(SporePodItem entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }

    private static final class Model extends AnimatedGeoModel<SporePodItem> {
        @Override
        public ResourceLocation getModelResource(SporePodItem entity) { return new ResourceLocation("thermal_shock_reforged", "geo/spore_pod.geo.json"); }

        @Override
        public ResourceLocation getTextureResource(SporePodItem entity) { return new ResourceLocation("thermal_shock_reforged", "textures/block/spore_pod.png"); }

        @Override
        public ResourceLocation getAnimationResource(SporePodItem entity) { return new ResourceLocation("thermal_shock_reforged", "animations/spore_pod.animation.json"); }
    }
}
