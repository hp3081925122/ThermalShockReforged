package com.hp.thermalshockreforged.client.flashring;

import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;
import software.bernie.geckolib3.renderers.geo.GeoLayerRenderer;

import com.hp.thermalshockreforged.entity.flashring.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.EntityRenderersEvent;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.renderer.texture.OverlayTexture;

public final class BlindingLanternFlashRingRenderer extends GeoEntityRenderer<BlindingLanternFlashRingEntity> {
    public BlindingLanternFlashRingRenderer(EntityRendererProvider.Context context) { super(context, new Model()); shadowRadius = 0;  addLayer(new Glow(this)); }
    public static void register(EntityRenderersEvent.RegisterRenderers event) { event.registerEntityRenderer(BlindingLanternFlashRingContent.FLASH_RING.get(), BlindingLanternFlashRingRenderer::new); }
    @Override public RenderType getRenderType(BlindingLanternFlashRingEntity entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }
    private static final class Model extends AnimatedGeoModel<BlindingLanternFlashRingEntity> {
        @Override public ResourceLocation getModelResource(BlindingLanternFlashRingEntity entity) { return BlindingLanternFlashRingContent.id("geo/lantern_flash_ring.geo.json"); }
        @Override public ResourceLocation getAnimationResource(BlindingLanternFlashRingEntity entity) { return BlindingLanternFlashRingContent.id("animations/lantern_flash_ring.animation.json"); }
        @Override public ResourceLocation getTextureResource(BlindingLanternFlashRingEntity entity) { return BlindingLanternFlashRingContent.id("textures/entities/" + entity.texture() + ".png"); }
    }

    private static final class Glow extends GeoLayerRenderer<BlindingLanternFlashRingEntity> {
        private Glow(BlindingLanternFlashRingRenderer renderer) { super(renderer); }
        @Override public void render(PoseStack pose, MultiBufferSource buffers, int light, BlindingLanternFlashRingEntity entity, float swing, float amount, float partialTick, float age, float yaw, float pitch) {
            var model = getEntityModel().getModel(getEntityModel().getModelResource(entity)); var glow = RenderType.eyes(BlindingLanternFlashRingContent.id("textures/entities/yellow_light_flash.png")); getRenderer().render(model, entity, partialTick, glow, pose, buffers, buffers.getBuffer(glow), light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1); }
    }
}
