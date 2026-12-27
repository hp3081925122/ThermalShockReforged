package com.hp.thermalshockreforged.client.moonoid;

import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;

import com.hp.thermalshockreforged.entity.base.AnimatedMonsterEntity;
import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.entity.moonoid.LunarFaunaContent;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.EntityRenderersEvent;

public final class LunarFaunaRenderers {
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(LunarFaunaContent.MOONOID.get(), Renderer::new);
        event.registerEntityRenderer(LunarFaunaContent.STARRITE.get(), Renderer::new);
    }
    private static final class Renderer extends GeoEntityRenderer<AnimatedMonsterEntity> {
        Renderer(EntityRendererProvider.Context context) { super(context, new Model()); shadowRadius = .2F; }
        @Override public RenderType getRenderType(AnimatedMonsterEntity entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }
    }
    private static final class Model extends AnimatedGeoModel<AnimatedMonsterEntity> {
        private ResourceLocation id(String path) { return new ResourceLocation(ThermalShockReforged.MOD_ID, path); }
        @Override public ResourceLocation getModelResource(AnimatedMonsterEntity entity) { return id("geo/moonoid.geo.json"); }
        @Override public ResourceLocation getAnimationResource(AnimatedMonsterEntity entity) { return id("animations/moonoid.animation.json"); }
        @Override public ResourceLocation getTextureResource(AnimatedMonsterEntity entity) { return id("textures/entities/" + entity.texture() + ".png"); }
    }
    private LunarFaunaRenderers() { }
}
