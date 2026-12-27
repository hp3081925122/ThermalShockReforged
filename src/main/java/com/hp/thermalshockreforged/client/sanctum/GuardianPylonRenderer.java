package com.hp.thermalshockreforged.client.sanctum;

import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;
import software.bernie.geckolib3.renderers.geo.GeoLayerRenderer;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.entity.sanctum.GuardianPylonEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public final class GuardianPylonRenderer extends GeoEntityRenderer<GuardianPylonEntity> {
    public GuardianPylonRenderer(EntityRendererProvider.Context context) {
        super(context, new Model()); shadowRadius = 0; widthScale = heightScale = 1; addLayer(new Glow(this));
    }
    @Override protected float getDeathMaxRotation(GuardianPylonEntity entity) { return 0; }
    private static ResourceLocation resource(String path) { return new ResourceLocation(ThermalShockReforged.MOD_ID, path); }
    @Override public RenderType getRenderType(GuardianPylonEntity entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }
    private static final class Model extends AnimatedGeoModel<GuardianPylonEntity> {
        @Override public ResourceLocation getModelResource(GuardianPylonEntity entity) { return resource("geo/primary_pylon.geo.json"); }
        @Override public ResourceLocation getAnimationResource(GuardianPylonEntity entity) { return resource("animations/primary_pylon.animation.json"); }
        @Override public ResourceLocation getTextureResource(GuardianPylonEntity entity) { return resource("textures/entities/" + entity.texture() + ".png"); }

    }
    private static final class Glow extends GeoLayerRenderer<GuardianPylonEntity> {
        private static final ResourceLocation TEXTURE = resource("textures/entities/surge_pylon.png");
        private Glow(GuardianPylonRenderer renderer) { super(renderer); }
        @Override public void render(PoseStack pose, MultiBufferSource buffers, int light, GuardianPylonEntity entity, float swing, float amount, float partialTick, float age, float yaw, float pitch) {
            var model = getEntityModel().getModel(getEntityModel().getModelResource(entity));
            RenderType glow = RenderType.eyes(TEXTURE);
            getRenderer().render(model, entity, partialTick, glow, pose, buffers, buffers.getBuffer(glow), light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
        }
    }
}
