package com.hp.thermalshockreforged.client.lights;

import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.renderers.geo.GeoItemRenderer;
import software.bernie.geckolib3.renderers.geo.GeoBlockRenderer;

import com.hp.thermalshockreforged.content.lights.*;
import net.minecraft.client.renderer.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.extensions.common.*;

public final class LightsRenderers {
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(LightsContent.GLOWSTICK_ENTITY.get(), BlockRenderer::new);
    }

    public static void extensions(com.hp.thermalshockreforged.client.ClientBindings event) {
        event.registerItem(new IClientItemExtensions() {
            private ItemRenderer renderer;
            @Override public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new ItemRenderer();
                return renderer;
            }
        }, LightsContent.GLOWSTICK_ITEM.get());
    }

    private static final class BlockRenderer extends GeoBlockRenderer<GlowstickBlockEntity> {
        private BlockRenderer(net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context context) { super(context, new Model<>()); }
        @Override public RenderType getRenderType(GlowstickBlockEntity entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) {
            return RenderType.entityTranslucent(texture);
        }
    }

    private static final class ItemRenderer extends GeoItemRenderer<GlowstickItem> {
        private ItemRenderer() { super(new Model<>()); }
        @Override public RenderType getRenderType(GlowstickItem item, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) {
            return RenderType.entityTranslucent(texture);
        }
    }

    private static final class Model<T extends IAnimatable> extends AnimatedGeoModel<T> {
        @Override public ResourceLocation getModelResource(T entity) { return new ResourceLocation("thermal_shock_reforged", "geo/glowstick.geo.json"); }
        @Override public ResourceLocation getTextureResource(T entity) { return new ResourceLocation("thermal_shock_reforged", "textures/block/glowstick.png"); }
        @Override public ResourceLocation getAnimationResource(T entity) { return new ResourceLocation("thermal_shock_reforged", "animations/glowstick.animation.json"); }
    }
}
