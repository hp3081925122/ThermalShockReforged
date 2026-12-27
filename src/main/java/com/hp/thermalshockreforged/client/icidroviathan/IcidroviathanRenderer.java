package com.hp.thermalshockreforged.client.icidroviathan;

import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;

import com.hp.thermalshockreforged.entity.icidroviathan.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.EntityRenderersEvent;

public final class IcidroviathanRenderer extends GeoEntityRenderer<IcidroviathanEntity> {
    public IcidroviathanRenderer(EntityRendererProvider.Context context) { super(context, new Model()); shadowRadius = 2; }
    public static void register(EntityRenderersEvent.RegisterRenderers event) { event.registerEntityRenderer(IcidroviathanContent.ICIDROVIATHAN.get(), IcidroviathanRenderer::new); }
    @Override public RenderType getRenderType(IcidroviathanEntity entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }
    private static final class Model extends AnimatedGeoModel<IcidroviathanEntity> {
        private ResourceLocation id(String path) { return new ResourceLocation("thermal_shock_reforged", path); }
        @Override public ResourceLocation getModelResource(IcidroviathanEntity entity) { return id("geo/icidroviathan.geo.json"); }
        @Override public ResourceLocation getAnimationResource(IcidroviathanEntity entity) { return id("animations/icidroviathan.animation.json"); }
        @Override public ResourceLocation getTextureResource(IcidroviathanEntity entity) { return id("textures/entities/" + entity.texture() + ".png"); }
    }
}
