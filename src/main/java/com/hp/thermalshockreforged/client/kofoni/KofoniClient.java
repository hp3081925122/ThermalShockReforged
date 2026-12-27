package com.hp.thermalshockreforged.client.kofoni;

import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.entity.kofoni.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.*;

public final class KofoniClient {
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) { event.registerEntityRenderer(KofoniContent.KOFONI.get(), Renderer::new); }
    public static void screens(com.hp.thermalshockreforged.client.ClientBindings event) { for (var page : KofoniPage.values()) event.register(KofoniContent.menu(page), KofoniScreen::new); }
    private static ResourceLocation id(String path) { return new ResourceLocation(ThermalShockReforged.MOD_ID, path); }
    private static final class Renderer extends GeoEntityRenderer<KofoniEntity> {
        Renderer(EntityRendererProvider.Context context) { super(context, new Model()); shadowRadius = .5F; widthScale = heightScale = 1; }
        @Override public RenderType getRenderType(KofoniEntity entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }
    }
    private static final class Model extends AnimatedGeoModel<KofoniEntity> {
        @Override public ResourceLocation getModelResource(KofoniEntity entity) { return id("geo/kofoni.geo.json"); }
        @Override public ResourceLocation getAnimationResource(KofoniEntity entity) { return id("animations/kofoni.animation.json"); }
        @Override public ResourceLocation getTextureResource(KofoniEntity entity) { return id("textures/entities/" + entity.texture() + ".png"); }
    }
}
