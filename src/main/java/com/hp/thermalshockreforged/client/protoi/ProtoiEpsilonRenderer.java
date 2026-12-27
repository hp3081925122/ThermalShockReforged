package com.hp.thermalshockreforged.client.protoi;

import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.model.provider.data.EntityModelData;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;
import software.bernie.geckolib3.renderers.geo.GeoLayerRenderer;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.entity.protoi.ProtoiEpsilonEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public final class ProtoiEpsilonRenderer extends GeoEntityRenderer<ProtoiEpsilonEntity> {
    public ProtoiEpsilonRenderer(EntityRendererProvider.Context context) { super(context, new Model()); shadowRadius = 1; addLayer(new Glow(this)); }
    private static ResourceLocation resource(String path) { return new ResourceLocation(ThermalShockReforged.MOD_ID, path); }
    @Override public RenderType getRenderType(ProtoiEpsilonEntity entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }
    private static final class Model extends AnimatedGeoModel<ProtoiEpsilonEntity> {
        @Override public ResourceLocation getModelResource(ProtoiEpsilonEntity entity) { return resource("geo/protoi_epsilon.geo.json"); }
        @Override public ResourceLocation getTextureResource(ProtoiEpsilonEntity entity) { return resource("textures/entities/" + entity.texture() + ".png"); }
        @Override public ResourceLocation getAnimationResource(ProtoiEpsilonEntity entity) { return resource("animations/protoi_epsilon.animation.json"); }
        @Override public void setCustomAnimations(ProtoiEpsilonEntity entity, int instanceId, AnimationEvent state) {
            super.setCustomAnimations(entity, instanceId, state);
            var body = getAnimationProcessor().getBone("body");
            var data = ClipController.extra(state, EntityModelData.class);
            if (body != null && data != null) { body.setRotationX(data.headPitch * Mth.DEG_TO_RAD); body.setRotationY(data.netHeadYaw * Mth.DEG_TO_RAD); }
        }
    }
    private static final class Glow extends GeoLayerRenderer<ProtoiEpsilonEntity> {
        private Glow(ProtoiEpsilonRenderer renderer) { super(renderer); }
        @Override public void render(PoseStack pose, MultiBufferSource buffers, int light, ProtoiEpsilonEntity entity, float swing, float amount, float partialTick, float age, float yaw, float pitch) {
            var model = getEntityModel().getModel(getEntityModel().getModelResource(entity));
            RenderType glow = RenderType.eyes(resource("textures/entities/epsilon_glow.png"));
            getRenderer().render(model, entity, partialTick, glow, pose, buffers, buffers.getBuffer(glow), light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
        }
    }
}
