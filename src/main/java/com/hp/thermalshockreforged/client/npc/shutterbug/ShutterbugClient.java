package com.hp.thermalshockreforged.client.npc.shutterbug;

import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.npc.shutterbug.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.*;

public final class ShutterbugClient {
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) { event.registerEntityRenderer(ShutterbugContent.SHUTTERBUG.get(), Renderer::new); }
    public static void screens(com.hp.thermalshockreforged.client.ClientBindings event) { for (var page : ShutterbugPage.values()) event.register(ShutterbugContent.menu(page), ShutterbugScreen::new); }
    private static ResourceLocation id(String path) { return new ResourceLocation(ThermalShockReforged.MOD_ID, path); }
    private static final class Renderer extends GeoEntityRenderer<ShutterbugEntity> {
        Renderer(EntityRendererProvider.Context context) { super(context, new Model()); shadowRadius = .5F; }
        @Override public RenderType getRenderType(ShutterbugEntity entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }
    }
    private static final class Model extends AnimatedGeoModel<ShutterbugEntity> {
        @Override public ResourceLocation getModelResource(ShutterbugEntity entity) { return id("geo/unette.geo.json"); }
        @Override public ResourceLocation getAnimationResource(ShutterbugEntity entity) { return id("animations/unette.animation.json"); }
        @Override public ResourceLocation getTextureResource(ShutterbugEntity entity) { return id("textures/entities/" + entity.texture() + ".png"); }
    }
}
