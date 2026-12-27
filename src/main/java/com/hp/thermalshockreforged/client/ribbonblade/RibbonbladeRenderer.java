package com.hp.thermalshockreforged.client.ribbonblade;

import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.model.provider.data.EntityModelData;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;

import com.hp.thermalshockreforged.entity.ribbonblade.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public final class RibbonbladeRenderer extends GeoEntityRenderer<RibbonbladeGalvaniteEntity> {
    public RibbonbladeRenderer(EntityRendererProvider.Context context) { super(context, new Model()); shadowRadius = .5F; }
    @Override public RenderType getRenderType(RibbonbladeGalvaniteEntity entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }
    private static final class Model extends AnimatedGeoModel<RibbonbladeGalvaniteEntity> {
        @Override public ResourceLocation getModelResource(RibbonbladeGalvaniteEntity entity) { return RibbonbladeContent.id("geo/ribbonblade_galvanite.geo.json"); }
        @Override public ResourceLocation getAnimationResource(RibbonbladeGalvaniteEntity entity) { return RibbonbladeContent.id("animations/ribbonblade_galvanite.animation.json"); }
        @Override public ResourceLocation getTextureResource(RibbonbladeGalvaniteEntity entity) { return RibbonbladeContent.id("textures/entities/" + entity.texture() + ".png"); }
        @Override public void setCustomAnimations(RibbonbladeGalvaniteEntity entity, int instance, AnimationEvent state) {
            super.setCustomAnimations(entity, instance, state);
            var bone = getAnimationProcessor().getBone("head"); var data = ClipController.extra(state, EntityModelData.class);
            if (bone != null && data != null) { bone.setRotationX(data.headPitch * Mth.DEG_TO_RAD); bone.setRotationY(data.netHeadYaw * Mth.DEG_TO_RAD); }
        }
    }
}
