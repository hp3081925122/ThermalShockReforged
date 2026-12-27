package com.hp.thermalshockreforged.client.spore;

import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;

import com.hp.thermalshockreforged.entity.spore.*;
import net.minecraft.client.renderer.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.extensions.common.*;

public final class SporeRenderers {
    private SporeRenderers() { }
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(SporeContent.BLIGHTED_SPORE.get(), context -> new Renderer(context));
        event.registerBlockEntityRenderer(SporeContent.SPORE_POD_ENTITY.get(), SporePodRenderer::new);
    }
    public static void extensions(com.hp.thermalshockreforged.client.ClientBindings event) {
        event.registerItem(new IClientItemExtensions() {
            private SporePodItemRenderer renderer;
            @Override
            public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() { if (renderer == null) renderer = new SporePodItemRenderer(); return renderer; }
        }, SporeContent.SPORE_POD_ITEM.get());
    }
    private static ResourceLocation resource(String path) { return new ResourceLocation("thermal_shock_reforged", path); }
    private static final class Renderer extends GeoEntityRenderer<BlightedSporeEntity> {
        private Renderer(net.minecraft.client.renderer.entity.EntityRendererProvider.Context context) { super(context, new Model()); shadowRadius = 0.3F; widthScale = heightScale = 1; }
        @Override
        public RenderType getRenderType(BlightedSporeEntity entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }
        @Override
        protected float getDeathMaxRotation(BlightedSporeEntity entity) { return 0; }
    }
    private static final class Model extends AnimatedGeoModel<BlightedSporeEntity> {
        @Override
        public ResourceLocation getModelResource(BlightedSporeEntity entity) { return resource("geo/blighted_spore.geo.json"); }
        @Override
        public ResourceLocation getTextureResource(BlightedSporeEntity entity) { return resource("textures/entities/" + entity.texture() + ".png"); }
        @Override
        public ResourceLocation getAnimationResource(BlightedSporeEntity entity) { return resource("animations/blighted_spore.animation.json"); }
    }
}
