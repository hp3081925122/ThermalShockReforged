package com.hp.thermalshockreforged.client.npc.larvae;

import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.npc.larvae.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.*;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(modid = ThermalShockReforged.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class LarvaeClient {
    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(LarvaeContent.LARVAE.get(), context -> new Renderer(context, false));
        event.registerEntityRenderer(LarvaeContent.LAUT_PAIN.get(), context -> new Renderer(context, true));
    }
    @SubscribeEvent
    public static void screensSetup(net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent setup) {
        setup.enqueueWork(() -> screens(new com.hp.thermalshockreforged.client.ClientBindings()));
    }

    public static void screens(com.hp.thermalshockreforged.client.ClientBindings event) { for (var page : LarvaePage.values()) event.register(LarvaeContent.menu(page), LarvaeScreen::new); }
    private static ResourceLocation id(String path) { return new ResourceLocation(ThermalShockReforged.MOD_ID, path); }
    private static final class Renderer extends GeoEntityRenderer<LarvaeEntity> {
        Renderer(EntityRendererProvider.Context context, boolean laut) { super(context, new Model()); shadowRadius = laut ? .5F : 0; }
        @Override protected float getDeathMaxRotation(LarvaeEntity entity) { return entity.isLaut() ? 0 : super.getDeathMaxRotation(entity); }
        @Override public RenderType getRenderType(LarvaeEntity entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }
    }
    private static final class Model extends AnimatedGeoModel<LarvaeEntity> {
        @Override public ResourceLocation getModelResource(LarvaeEntity entity) { return id(entity.isLaut() ? "geo/laut_pain.geo.json" : "geo/larvae.geo.json"); }
        @Override public ResourceLocation getAnimationResource(LarvaeEntity entity) { return id(entity.isLaut() ? "animations/laut_pain.animation.json" : "animations/larvae.animation.json"); }
        @Override public ResourceLocation getTextureResource(LarvaeEntity entity) { return id("textures/entities/" + entity.texture() + ".png"); }
    }
}
