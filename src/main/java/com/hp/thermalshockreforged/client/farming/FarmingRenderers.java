package com.hp.thermalshockreforged.client.farming;

import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.renderers.geo.GeoItemRenderer;
import software.bernie.geckolib3.renderers.geo.GeoBlockRenderer;

import com.hp.thermalshockreforged.content.farming.*;
import net.minecraft.client.renderer.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.extensions.common.*;

public final class FarmingRenderers {
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        for (CropKind kind : CropKind.values()) if (kind.geo) event.registerBlockEntityRenderer(FarmingContent.cropEntity(kind), BlockRenderer::new);
    }

    public static void extensions(com.hp.thermalshockreforged.client.ClientBindings event) {
        for (CropKind kind : CropKind.values()) if (kind.geo) event.registerItem(new IClientItemExtensions() {
            private ItemRenderer renderer;
            @Override public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new ItemRenderer();
                return renderer;
            }
        }, FarmingContent.geoItem(kind));
    }

    public static void layers() {
        net.minecraft.client.renderer.ItemBlockRenderTypes.setRenderLayer(FarmingContent.crop(CropKind.SKORIO), RenderType.cutout());
        net.minecraft.client.renderer.ItemBlockRenderTypes.setRenderLayer(FarmingContent.crop(CropKind.BARBUBBLE), RenderType.cutout());
        for (CropKind kind : CropKind.values()) net.minecraft.client.renderer.ItemBlockRenderTypes.setRenderLayer(FarmingContent.seed(kind), RenderType.cutout());
    }

    public static void particles(net.minecraftforge.client.event.RegisterParticleProvidersEvent event) {
        event.register(FarmingContent.HEARTHFLY.get(), HearthflyParticle.Provider::new);
    }

    private static final class BlockRenderer extends GeoBlockRenderer<GeoCropBlockEntity> {
        private BlockRenderer(net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context context) { super(context, new Model<>()); }
        @Override public RenderType getRenderType(GeoCropBlockEntity entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) {
            return RenderType.entityTranslucent(texture);
        }
    }

    private static final class ItemRenderer extends GeoItemRenderer<GeoCropItem> {
        private ItemRenderer() { super(new Model<>()); }
        @Override public RenderType getRenderType(GeoCropItem item, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) {
            return RenderType.entityTranslucent(texture);
        }
    }

    private static final class Model<T extends IAnimatable> extends AnimatedGeoModel<T> {
        private CropKind kind(T entity) { return entity instanceof GeoCropBlockEntity block ? block.kind : ((GeoCropItem)entity).kind; }
        @Override public ResourceLocation getModelResource(T entity) { return new ResourceLocation("thermal_shock_reforged", "geo/" + kind(entity).model() + ".geo.json"); }
        @Override public ResourceLocation getTextureResource(T entity) { return new ResourceLocation("thermal_shock_reforged", "textures/block/" + kind(entity).id + ".png"); }
        @Override public ResourceLocation getAnimationResource(T entity) { return new ResourceLocation("thermal_shock_reforged", "animations/" + kind(entity).model() + ".animation.json"); }
    }
}
