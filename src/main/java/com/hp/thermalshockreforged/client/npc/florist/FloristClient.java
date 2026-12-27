package com.hp.thermalshockreforged.client.npc.florist;

import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;
import software.bernie.geckolib3.renderers.geo.GeoLayerRenderer;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.npc.florist.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.*;

public final class FloristClient {
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) { event.registerEntityRenderer(FloristContent.FLORIST.get(), Renderer::new); }
    public static void screens(com.hp.thermalshockreforged.client.ClientBindings event) { for (var page : FloristPage.values()) event.register(FloristContent.menu(page), FloristScreen::new); }
    private static ResourceLocation id(String path) { return new ResourceLocation(ThermalShockReforged.MOD_ID, path); }
    private static final class Renderer extends GeoEntityRenderer<FloristEntity> {
        Renderer(EntityRendererProvider.Context context) { super(context, new Model()); shadowRadius = .5F; addLayer(new Glow(this)); }
        @Override public RenderType getRenderType(FloristEntity entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }
    }
    private static final class Glow extends GeoLayerRenderer<FloristEntity> {
        private static final ResourceLocation TEXTURE = id("textures/entities/florist_glow.png");
        Glow(Renderer renderer) { super(renderer); }
        @Override public void render(PoseStack pose, MultiBufferSource buffers, int light, FloristEntity entity, float swing, float amount, float partialTick, float age, float yaw, float pitch) {
            var model = getEntityModel().getModel(getEntityModel().getModelResource(entity));
            RenderType glow = RenderType.eyes(TEXTURE);
            getRenderer().render(model, entity, partialTick, glow, pose, buffers, buffers.getBuffer(glow), light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
        }
    }
    private static final class Model extends AnimatedGeoModel<FloristEntity> {
        @Override public ResourceLocation getModelResource(FloristEntity entity) { return id("geo/umabel.geo.json"); }
        @Override public ResourceLocation getAnimationResource(FloristEntity entity) { return id("animations/umabel.animation.json"); }
        @Override public ResourceLocation getTextureResource(FloristEntity entity) { return id("textures/entities/" + entity.texture() + ".png"); }
    }
}
