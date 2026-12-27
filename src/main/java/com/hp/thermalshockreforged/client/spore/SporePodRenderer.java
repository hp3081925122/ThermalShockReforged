package com.hp.thermalshockreforged.client.spore;

import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.renderers.geo.GeoBlockRenderer;

import com.hp.thermalshockreforged.entity.spore.block.SporePodBlockEntity;
import net.minecraft.client.renderer.*;
import net.minecraft.resources.ResourceLocation;

final class SporePodRenderer extends GeoBlockRenderer<SporePodBlockEntity> {
    SporePodRenderer(net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context context) { super(context, new Model()); }

    @Override
    public RenderType getRenderType(SporePodBlockEntity entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }

    private static final class Model extends AnimatedGeoModel<SporePodBlockEntity> {
        @Override
        public ResourceLocation getModelResource(SporePodBlockEntity entity) { return new ResourceLocation("thermal_shock_reforged", "geo/spore_pod.geo.json"); }

        @Override
        public ResourceLocation getTextureResource(SporePodBlockEntity entity) { return new ResourceLocation("thermal_shock_reforged", "textures/block/spore_pod.png"); }

        @Override
        public ResourceLocation getAnimationResource(SporePodBlockEntity entity) { return new ResourceLocation("thermal_shock_reforged", "animations/spore_pod.animation.json"); }
    }
}
