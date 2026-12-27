package com.hp.thermalshockreforged.client.npc.concierge;

import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.npc.concierge.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.*;

public final class ConciergeClient {
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) { event.registerEntityRenderer(ConciergeContent.CONCIERGE.get(), Renderer::new); event.registerEntityRenderer(ConciergeContent.SHALESPRING.get(), Renderer::new); }
    public static void screens(com.hp.thermalshockreforged.client.ClientBindings event) { for (var page : ConciergePage.values()) event.register(ConciergeContent.menu(page), ConciergeScreen::new); }
    private static ResourceLocation id(String path) { return new ResourceLocation(ThermalShockReforged.MOD_ID, path); }
    private static final class Renderer extends GeoEntityRenderer<ConciergeEntity> {
        Renderer(EntityRendererProvider.Context context) { super(context, new Model()); shadowRadius = .5F; widthScale = heightScale = 1; }
        @Override public RenderType getRenderType(ConciergeEntity entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }
    }
    private static final class Model extends AnimatedGeoModel<ConciergeEntity> {
        @Override public ResourceLocation getModelResource(ConciergeEntity entity) { return id(entity.atShalespring() ? "geo/conciergeshalespring.geo.json" : "geo/concierge.geo.json"); }
        @Override public ResourceLocation getAnimationResource(ConciergeEntity entity) { return id(entity.atShalespring() ? "animations/conciergeshalespring.animation.json" : "animations/concierge.animation.json"); }
        @Override public ResourceLocation getTextureResource(ConciergeEntity entity) { return id("textures/entities/" + entity.texture() + ".png"); }
    }
}
