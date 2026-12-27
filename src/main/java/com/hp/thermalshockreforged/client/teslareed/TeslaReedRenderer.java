package com.hp.thermalshockreforged.client.teslareed;

import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.model.provider.data.EntityModelData;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;

import com.hp.thermalshockreforged.entity.electricsphere.ElectricSphereContent;
import com.hp.thermalshockreforged.entity.teslareed.TeslaReedEntity;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public final class TeslaReedRenderer extends GeoEntityRenderer<TeslaReedEntity> {
    public TeslaReedRenderer(EntityRendererProvider.Context context) { super(context, new Model()); shadowRadius = .2F; }
    @Override public RenderType getRenderType(TeslaReedEntity entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }
    private static final class Model extends AnimatedGeoModel<TeslaReedEntity> {
        @Override public ResourceLocation getModelResource(TeslaReedEntity entity) { return ElectricSphereContent.id("geo/tesla_reed.geo.json"); }
        @Override public ResourceLocation getAnimationResource(TeslaReedEntity entity) { return ElectricSphereContent.id("animations/tesla_reed.animation.json"); }
        @Override public ResourceLocation getTextureResource(TeslaReedEntity entity) { return ElectricSphereContent.id("textures/entities/" + entity.texture() + ".png"); }
        @Override public void setCustomAnimations(TeslaReedEntity entity, int instance, AnimationEvent state) {
            super.setCustomAnimations(entity, instance, state);
            var bone = getAnimationProcessor().getBone("stem"); var data = ClipController.extra(state, EntityModelData.class);
            if (bone != null && data != null) { bone.setRotationX(data.headPitch * Mth.DEG_TO_RAD); bone.setRotationY(data.netHeadYaw * Mth.DEG_TO_RAD); }
        }
    }
}
