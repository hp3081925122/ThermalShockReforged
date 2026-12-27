package com.hp.thermalshockreforged.client.springslime;

import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.entity.springslime.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.EntityRenderersEvent;

public final class SpringslimeRenderers {
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(SpringslimeContent.SPRING.get(), Renderer::new);
        event.registerEntityRenderer(SpringslimeContent.PROJECTILE.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(SpringslimeContent.FADE.get(), NoopRenderer::new);
    }
    private static ResourceLocation id(String path) { return new ResourceLocation(ThermalShockReforged.MOD_ID, path); }
    private static final class Renderer extends GeoEntityRenderer<SpringslimeEntity> {
        Renderer(EntityRendererProvider.Context context) { super(context, new Model()); shadowRadius = 1.2F; }
        @Override public RenderType getRenderType(SpringslimeEntity entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }
        @Override protected float getDeathMaxRotation(SpringslimeEntity entity) { return 0; }
    }
    private static final class Model extends AnimatedGeoModel<SpringslimeEntity> {
        @Override public ResourceLocation getModelResource(SpringslimeEntity entity) { return id("geo/violetsplat.geo.json"); }
        @Override public ResourceLocation getAnimationResource(SpringslimeEntity entity) { return id("animations/violetsplat.animation.json"); }
        @Override public ResourceLocation getTextureResource(SpringslimeEntity entity) { return id("textures/entities/" + entity.texture() + ".png"); }
    }
}
