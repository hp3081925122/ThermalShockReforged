package com.hp.thermalshockreforged.client.npc.laut;

import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.npc.laut.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.*;

public final class LautClient {
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) { event.registerEntityRenderer(LautContent.LAUT.get(), Renderer::new); }
    public static void screens(com.hp.thermalshockreforged.client.ClientBindings event) { for (var page : LautPage.values()) event.register(LautContent.menu(page), LautScreen::new); }
    private static ResourceLocation id(String path) { return new ResourceLocation(ThermalShockReforged.MOD_ID, path); }
    private static final class Renderer extends GeoEntityRenderer<LautEntity> {
        Renderer(EntityRendererProvider.Context context) { super(context, new Model()); shadowRadius = .5F; }
        @Override public RenderType getRenderType(LautEntity entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }
    }
    private static final class Model extends AnimatedGeoModel<LautEntity> {
        @Override public ResourceLocation getModelResource(LautEntity entity) { return id("geo/laut.geo.json"); }
        @Override public ResourceLocation getAnimationResource(LautEntity entity) { return id("animations/laut.animation.json"); }
        @Override public ResourceLocation getTextureResource(LautEntity entity) { return id("textures/entities/" + entity.texture() + ".png"); }
    }
}
