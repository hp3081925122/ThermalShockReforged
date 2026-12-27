package com.hp.thermalshockreforged.client.fauna;

import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.renderers.geo.GeoBlockRenderer;

import com.hp.thermalshockreforged.entity.fauna.block.CauldronOfTrilobiteBlockEntity;
import net.minecraft.client.renderer.*;
import net.minecraft.resources.ResourceLocation;

final class CauldronRenderer extends GeoBlockRenderer<CauldronOfTrilobiteBlockEntity> {
    CauldronRenderer(net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context context) { super(context, new Model()); }

    @Override
    public RenderType getRenderType(CauldronOfTrilobiteBlockEntity entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }

    private static final class Model extends AnimatedGeoModel<CauldronOfTrilobiteBlockEntity> {
        @Override
        public ResourceLocation getModelResource(CauldronOfTrilobiteBlockEntity entity) { return new ResourceLocation("thermal_shock_reforged", "geo/trilobitcauldron.geo.json"); }

        @Override
        public ResourceLocation getTextureResource(CauldronOfTrilobiteBlockEntity entity) { return new ResourceLocation("thermal_shock_reforged", "textures/block/trilobitecauldron.png"); }

        @Override
        public ResourceLocation getAnimationResource(CauldronOfTrilobiteBlockEntity entity) { return new ResourceLocation("thermal_shock_reforged", "animations/trilobitcauldron.animation.json"); }
    }
}
