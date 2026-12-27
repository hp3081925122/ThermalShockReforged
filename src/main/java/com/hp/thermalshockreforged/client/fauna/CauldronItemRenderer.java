package com.hp.thermalshockreforged.client.fauna;

import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.renderers.geo.GeoItemRenderer;

import com.hp.thermalshockreforged.entity.fauna.block.CauldronOfTrilobiteItem;
import net.minecraft.client.renderer.*;
import net.minecraft.resources.ResourceLocation;

final class CauldronItemRenderer extends GeoItemRenderer<CauldronOfTrilobiteItem> {
    CauldronItemRenderer() { super(new Model()); }

    @Override
    public RenderType getRenderType(CauldronOfTrilobiteItem entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }

    private static final class Model extends AnimatedGeoModel<CauldronOfTrilobiteItem> {
        @Override
        public ResourceLocation getModelResource(CauldronOfTrilobiteItem entity) { return new ResourceLocation("thermal_shock_reforged", "geo/trilobitcauldron.geo.json"); }

        @Override
        public ResourceLocation getTextureResource(CauldronOfTrilobiteItem entity) { return new ResourceLocation("thermal_shock_reforged", "textures/block/trilobitecauldron.png"); }

        @Override
        public ResourceLocation getAnimationResource(CauldronOfTrilobiteItem entity) { return new ResourceLocation("thermal_shock_reforged", "animations/trilobitcauldron.animation.json"); }
    }
}
