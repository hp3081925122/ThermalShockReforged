package com.hp.thermalshockreforged.client.giantlaser;

import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;
import software.bernie.geckolib3.renderers.geo.GeoLayerRenderer;

import com.hp.thermalshockreforged.entity.giantlaser.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.EntityRenderersEvent;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.renderer.texture.OverlayTexture;

public final class GiantLaserTestRenderer extends GeoEntityRenderer<GiantLaserTestEntity> {
    public GiantLaserTestRenderer(EntityRendererProvider.Context context) { super(context, new Model()); shadowRadius = 0; widthScale = heightScale = 3; addLayer(new Glow(this)); }
    public static void register(EntityRenderersEvent.RegisterRenderers event) { event.registerEntityRenderer(GiantLaserTestContent.GIANT_LASER.get(), GiantLaserTestRenderer::new); }
    @Override public RenderType getRenderType(GiantLaserTestEntity entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }
    private static final class Model extends AnimatedGeoModel<GiantLaserTestEntity> {
        @Override public ResourceLocation getModelResource(GiantLaserTestEntity entity) { return GiantLaserTestContent.id("geo/giantbeacon.geo.json"); }
        @Override public ResourceLocation getAnimationResource(GiantLaserTestEntity entity) { return GiantLaserTestContent.id("animations/giantbeacon.animation.json"); }
        @Override public ResourceLocation getTextureResource(GiantLaserTestEntity entity) { return GiantLaserTestContent.id("textures/entities/" + entity.texture() + ".png"); }
    }

    private static final class Glow extends GeoLayerRenderer<GiantLaserTestEntity> {
        private Glow(GiantLaserTestRenderer renderer) { super(renderer); }
        @Override public void render(PoseStack pose, MultiBufferSource buffers, int light, GiantLaserTestEntity entity, float swing, float amount, float partialTick, float age, float yaw, float pitch) {
            var model = getEntityModel().getModel(getEntityModel().getModelResource(entity)); var glow = RenderType.eyes(GiantLaserTestContent.id("textures/entities/giantbeacon.png")); getRenderer().render(model, entity, partialTick, glow, pose, buffers, buffers.getBuffer(glow), light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1); }
    }
}
