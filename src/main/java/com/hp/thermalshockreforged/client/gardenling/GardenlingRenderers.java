package com.hp.thermalshockreforged.client.gardenling;

import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;
import software.bernie.geckolib3.renderers.geo.GeoLayerRenderer;

import com.hp.thermalshockreforged.entity.gardenling.*;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.EntityRenderersEvent;

public final class GardenlingRenderers {
    private GardenlingRenderers() { }
    public static void register(EntityRenderersEvent.RegisterRenderers event) { event.registerEntityRenderer(GardenlingContent.GARDENLING.get(), Renderer::new); }
    private static ResourceLocation resource(String path) { return new ResourceLocation("thermal_shock_reforged", path); }

    private static final class Model extends AnimatedGeoModel<GardenlingEntity> {
        @Override public ResourceLocation getModelResource(GardenlingEntity entity) { return resource("geo/gardenling.geo.json"); }
        @Override public ResourceLocation getTextureResource(GardenlingEntity entity) { return resource("textures/entities/" + entity.texture() + ".png"); }
        @Override public ResourceLocation getAnimationResource(GardenlingEntity entity) { return resource("animations/gardenling.animation.json"); }
    }

    private static final class Renderer extends GeoEntityRenderer<GardenlingEntity> {
        private Renderer(EntityRendererProvider.Context context) { super(context, new Model()); shadowRadius = 0.5F; addLayer(new Glow(this)); }
        @Override
        public RenderType getRenderType(GardenlingEntity entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }
    }

    private static final class Glow extends GeoLayerRenderer<GardenlingEntity> {
        private static final ResourceLocation TEXTURE = resource("textures/entities/gardenling_glow.png");
        private Glow(software.bernie.geckolib3.renderers.geo.IGeoRenderer<GardenlingEntity> renderer) { super(renderer); }
        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, GardenlingEntity entity, float swing, float amount, float partialTick, float age, float yaw, float pitch) {
            var model = getEntityModel().getModel(getEntityModel().getModelResource(entity));
            RenderType glow = RenderType.eyes(TEXTURE);
            getRenderer().render(model, entity, partialTick, glow, pose, buffers, buffers.getBuffer(glow), light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
        }
    }
}
