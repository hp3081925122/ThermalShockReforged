package com.hp.thermalshockreforged.client.qo;

import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.entity.qo.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.*;

public final class QoClient {
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) { event.registerEntityRenderer(QoContent.DEFECTOR_MACHINIST.get(), Renderer::new); event.registerEntityRenderer(QoContent.THERMOID.get(), ThermoidRenderer::new); }
    public static void screens(com.hp.thermalshockreforged.client.ClientBindings event) { for (var page : QoPage.values()) event.register(QoContent.menu(page), QoScreen::new); }
    private static ResourceLocation id(String path) { return new ResourceLocation(ThermalShockReforged.MOD_ID, path); }
    private static final class Renderer extends GeoEntityRenderer<DefectorMachinistEntity> {
        Renderer(EntityRendererProvider.Context context) { super(context, new Model()); shadowRadius = .5F; widthScale = heightScale = 1; }
        @Override public RenderType getRenderType(DefectorMachinistEntity entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }
    }
    private static final class ThermoidRenderer extends GeoEntityRenderer<ThermoidEntity> {
        ThermoidRenderer(EntityRendererProvider.Context context) { super(context, new ThermoidModel()); shadowRadius = .2F; widthScale = heightScale = 1; }
        @Override public RenderType getRenderType(ThermoidEntity entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }
    }
    private static final class ThermoidModel extends AnimatedGeoModel<ThermoidEntity> {
        @Override public ResourceLocation getModelResource(ThermoidEntity entity) { return id("geo/thermoid.geo.json"); }
        @Override public ResourceLocation getAnimationResource(ThermoidEntity entity) { return id("animations/thermoid.animation.json"); }
        @Override public ResourceLocation getTextureResource(ThermoidEntity entity) { return id("textures/entities/" + entity.texture() + ".png"); }
    }
    private static final class Model extends AnimatedGeoModel<DefectorMachinistEntity> {
        @Override public ResourceLocation getModelResource(DefectorMachinistEntity entity) { return id("geo/qo.geo.json"); }
        @Override public ResourceLocation getAnimationResource(DefectorMachinistEntity entity) { return id("animations/qo.animation.json"); }
        @Override public ResourceLocation getTextureResource(DefectorMachinistEntity entity) { return id("textures/entities/" + entity.texture() + ".png"); }
    }
}
