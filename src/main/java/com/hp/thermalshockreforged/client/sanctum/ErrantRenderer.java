package com.hp.thermalshockreforged.client.sanctum;

import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.model.provider.data.EntityModelData;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.entity.sanctum.ErrantEntity;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public final class ErrantRenderer extends GeoEntityRenderer<ErrantEntity> {
    public ErrantRenderer(EntityRendererProvider.Context context) { super(context, new Model()); shadowRadius = .5F; widthScale = heightScale = 1; }
    @Override public RenderType getRenderType(ErrantEntity entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }
    private static ResourceLocation resource(String path) { return new ResourceLocation(ThermalShockReforged.MOD_ID, path); }
    private static final class Model extends AnimatedGeoModel<ErrantEntity> {
        @Override public ResourceLocation getModelResource(ErrantEntity entity) { return resource("geo/errant.geo.json"); }
        @Override public ResourceLocation getTextureResource(ErrantEntity entity) { return resource("textures/entities/" + entity.texture() + ".png"); }
        @Override public ResourceLocation getAnimationResource(ErrantEntity entity) { return resource("animations/errant.animation.json"); }
        @Override public void setCustomAnimations(ErrantEntity entity, int instanceId, AnimationEvent state) {
            super.setCustomAnimations(entity, instanceId, state);
            var head = getAnimationProcessor().getBone("bipedHead");
            var data = ClipController.extra(state, EntityModelData.class);
            if (head != null && data != null) { head.setRotationX(data.headPitch * Mth.DEG_TO_RAD); head.setRotationY(data.netHeadYaw * Mth.DEG_TO_RAD); }
        }
    }
}
