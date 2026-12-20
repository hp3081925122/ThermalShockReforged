package com.hp.thermalshockreforged.client.npc.larvae;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.npc.larvae.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.*;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(modid = ThermalShockReforged.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class LarvaeClient {
    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(LarvaeContent.LARVAE.get(), context -> new Renderer(context, false));
        event.registerEntityRenderer(LarvaeContent.LAUT_PAIN.get(), context -> new Renderer(context, true));
    }
    @SubscribeEvent
    public static void screens(RegisterMenuScreensEvent event) { for (var page : LarvaePage.values()) event.register(LarvaeContent.menu(page), LarvaeScreen::new); }
    private static ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath(ThermalShockReforged.MOD_ID, path); }
    private static final class Renderer extends GeoEntityRenderer<LarvaeEntity> {
        Renderer(EntityRendererProvider.Context context, boolean laut) { super(context, new Model()); shadowRadius = laut ? .5F : 0; }
        @Override protected float getDeathMaxRotation(LarvaeEntity entity) { return entity.isLaut() ? 0 : super.getDeathMaxRotation(entity); }
        @Override public RenderType getRenderType(LarvaeEntity entity, ResourceLocation texture, MultiBufferSource buffers, float partialTick) { return RenderType.entityTranslucent(texture); }
    }
    private static final class Model extends GeoModel<LarvaeEntity> {
        @Override public ResourceLocation getModelResource(LarvaeEntity entity) { return id(entity.isLaut() ? "geo/laut_pain.geo.json" : "geo/larvae.geo.json"); }
        @Override public ResourceLocation getAnimationResource(LarvaeEntity entity) { return id(entity.isLaut() ? "animations/laut_pain.animation.json" : "animations/larvae.animation.json"); }
        @Override public ResourceLocation getTextureResource(LarvaeEntity entity) { return id("textures/entities/" + entity.texture() + ".png"); }
    }
}
