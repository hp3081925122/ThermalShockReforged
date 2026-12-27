package com.hp.thermalshockreforged.client.electricsphere;

import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;
import software.bernie.geckolib3.renderers.geo.GeoLayerRenderer;

import com.hp.thermalshockreforged.entity.electricsphere.*;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public final class ElectricSphereRenderer extends GeoEntityRenderer<ElectricSphereEntity> {
    public ElectricSphereRenderer(EntityRendererProvider.Context context) { super(context, new Model()); shadowRadius = 0; addLayer(new Glow(this)); }
    @Override public RenderType getRenderType(ElectricSphereEntity entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }
    private static final class Model extends AnimatedGeoModel<ElectricSphereEntity> {
        @Override public ResourceLocation getModelResource(ElectricSphereEntity entity) { return ElectricSphereContent.id("geo/electric_sphere.geo.json"); }
        @Override public ResourceLocation getAnimationResource(ElectricSphereEntity entity) { return ElectricSphereContent.id("animations/electric_sphere.animation.json"); }
        @Override public ResourceLocation getTextureResource(ElectricSphereEntity entity) { return ElectricSphereContent.id("textures/entities/" + entity.texture() + ".png"); }
    }
    private static final class Glow extends GeoLayerRenderer<ElectricSphereEntity> {
        Glow(ElectricSphereRenderer renderer) { super(renderer); }
        @Override public void render(PoseStack pose, MultiBufferSource buffers, int light, ElectricSphereEntity entity, float swing, float amount, float partialTick, float age, float yaw, float pitch) {
            var model = getEntityModel().getModel(getEntityModel().getModelResource(entity));
            var glow = RenderType.eyes(ElectricSphereContent.id("textures/entities/electric_sphere_glow.png"));
            getRenderer().render(model, entity, partialTick, glow, pose, buffers, buffers.getBuffer(glow), light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
        }
    }
}
