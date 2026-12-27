package com.hp.thermalshockreforged.client.projectile;

import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;
import software.bernie.geckolib3.renderers.geo.GeoLayerRenderer;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.entity.projectile.MagneticBombEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public final class MagneticBombRenderer extends GeoEntityRenderer<MagneticBombEntity> {
    public MagneticBombRenderer(EntityRendererProvider.Context context) { super(context, new Model()); shadowRadius = .5F; addLayer(new Glow(this)); }
    private static ResourceLocation resource(String path) { return new ResourceLocation(ThermalShockReforged.MOD_ID, path); }
    @Override public RenderType getRenderType(MagneticBombEntity entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }
    @Override protected float getDeathMaxRotation(MagneticBombEntity entity) { return 0; }
    private static final class Model extends AnimatedGeoModel<MagneticBombEntity> {
        @Override public ResourceLocation getModelResource(MagneticBombEntity entity) { return resource("geo/magnetic_bomb.geo.json"); }
        @Override public ResourceLocation getTextureResource(MagneticBombEntity entity) { return resource("textures/entities/" + entity.texture() + ".png"); }
        @Override public ResourceLocation getAnimationResource(MagneticBombEntity entity) { return resource("animations/magnetic_bomb.animation.json"); }
    }
    private static final class Glow extends GeoLayerRenderer<MagneticBombEntity> {
        private Glow(MagneticBombRenderer renderer) { super(renderer); }
        @Override public void render(PoseStack pose, MultiBufferSource buffers, int light, MagneticBombEntity entity, float swing, float amount, float partialTick, float age, float yaw, float pitch) {
            var model = getEntityModel().getModel(getEntityModel().getModelResource(entity));
            RenderType glow = RenderType.eyes(resource("textures/entities/" + (entity.epsilon() ? "epsilon_bomb" : "magnetic_bomb_glow") + ".png"));
            getRenderer().render(model, entity, partialTick, glow, pose, buffers, buffers.getBuffer(glow), light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
        }
    }
}
