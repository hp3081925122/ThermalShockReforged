package com.hp.thermalshockreforged.client.weapons;

import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;
import software.bernie.geckolib3.renderers.geo.GeoLayerRenderer;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.entity.weaponcore.PrismaticSupernovaEntity;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public final class PrismaticSupernovaRenderer extends GeoEntityRenderer<PrismaticSupernovaEntity> {
    public PrismaticSupernovaRenderer(EntityRendererProvider.Context context) { super(context, new Model()); shadowRadius = .5F; addLayer(new Glow(this)); }
    @Override public RenderType getRenderType(PrismaticSupernovaEntity entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }
    @Override protected float getDeathMaxRotation(PrismaticSupernovaEntity entity) { return 0; }
    private static ResourceLocation resource(String path) { return new ResourceLocation(ThermalShockReforged.MOD_ID, path); }
    private static final class Model extends AnimatedGeoModel<PrismaticSupernovaEntity> {
        @Override public ResourceLocation getModelResource(PrismaticSupernovaEntity entity) { return resource("geo/prism_vortex.geo.json"); }
        @Override public ResourceLocation getTextureResource(PrismaticSupernovaEntity entity) { return resource("textures/entities/" + entity.texture() + ".png"); }
        @Override public ResourceLocation getAnimationResource(PrismaticSupernovaEntity entity) { return resource("animations/prism_vortex.animation.json"); }
    }
    private static final class Glow extends GeoLayerRenderer<PrismaticSupernovaEntity> {
        private Glow(PrismaticSupernovaRenderer renderer) { super(renderer); }
        @Override public void render(PoseStack pose, MultiBufferSource buffers, int light, PrismaticSupernovaEntity entity, float swing, float amount, float partialTick, float age, float yaw, float pitch) {
            var model = getEntityModel().getModel(getEntityModel().getModelResource(entity));
            var glow = RenderType.eyes(resource("textures/entities/prism_supernova.png"));
            getRenderer().render(model, entity, partialTick, glow, pose, buffers, buffers.getBuffer(glow), light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
        }
    }
}
