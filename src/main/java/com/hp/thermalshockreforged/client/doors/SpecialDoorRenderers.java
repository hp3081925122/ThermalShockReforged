package com.hp.thermalshockreforged.client.doors;

import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.renderers.geo.GeoItemRenderer;
import software.bernie.geckolib3.renderers.geo.GeoBlockRenderer;

import com.hp.thermalshockreforged.content.doors.*;
import net.minecraft.client.renderer.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.extensions.common.*;

public final class SpecialDoorRenderers {
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        for (DoorKind kind : DoorKind.values()) event.registerBlockEntityRenderer(SpecialDoorsContent.entity(kind), BlockRenderer::new);
    }

    public static void extensions(com.hp.thermalshockreforged.client.ClientBindings event) {
        for (DoorKind kind : DoorKind.values()) event.registerItem(new IClientItemExtensions() {
            private ItemRenderer renderer;
            @Override public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new ItemRenderer();
                return renderer;
            }
        }, SpecialDoorsContent.item(kind));
    }

    private static final class BlockRenderer extends GeoBlockRenderer<SpecialDoorBlockEntity> {
        private BlockRenderer(net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context context) { super(context, new Model<>()); }
        @Override public RenderType getRenderType(SpecialDoorBlockEntity entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) {
            return RenderType.entityTranslucent(texture);
        }
    }

    private static final class ItemRenderer extends GeoItemRenderer<SpecialDoorItem> {
        private ItemRenderer() { super(new Model<>()); }
        @Override public RenderType getRenderType(SpecialDoorItem item, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) {
            return RenderType.entityTranslucent(texture);
        }
    }

    private static final class Model<T extends IAnimatable> extends AnimatedGeoModel<T> {
        private DoorKind kind(T entity) { return entity instanceof SpecialDoorBlockEntity block ? block.kind : ((SpecialDoorItem)entity).kind; }
        @Override public ResourceLocation getModelResource(T entity) { return new ResourceLocation("thermal_shock_reforged", "geo/" + kind(entity).asset + ".geo.json"); }
        @Override public ResourceLocation getTextureResource(T entity) { return new ResourceLocation("thermal_shock_reforged", "textures/block/" + kind(entity).asset + ".png"); }
        @Override public ResourceLocation getAnimationResource(T entity) { return new ResourceLocation("thermal_shock_reforged", "animations/" + kind(entity).asset + ".animation.json"); }
    }
}
