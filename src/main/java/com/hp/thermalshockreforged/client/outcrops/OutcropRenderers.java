package com.hp.thermalshockreforged.client.outcrops;

import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.renderers.geo.GeoItemRenderer;
import software.bernie.geckolib3.renderers.geo.GeoBlockRenderer;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.outcrops.*;
import net.minecraft.client.renderer.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.extensions.common.*;

public final class OutcropRenderers {
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        for (var kind : OutcropKind.values()) event.registerBlockEntityRenderer(OutcropContent.entity(kind), BlockRenderer::new);
    }
    public static void extensions(com.hp.thermalshockreforged.client.ClientBindings event) {
        for (var kind : OutcropKind.values()) event.registerItem(new IClientItemExtensions() {
            private ItemRenderer renderer;
            @Override public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new ItemRenderer();
                return renderer;
            }
        }, OutcropContent.item(kind));
    }
    private static final class BlockRenderer extends GeoBlockRenderer<OutcropBlockEntity> {
        private BlockRenderer(net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context context) { super(context, new Model<>()); }
        @Override public RenderType getRenderType(OutcropBlockEntity entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucentCull(texture); }
    }
    private static final class ItemRenderer extends GeoItemRenderer<OutcropItem> {
        private ItemRenderer() { super(new Model<>()); }
        @Override public RenderType getRenderType(OutcropItem item, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }
    }
    private static final class Model<T extends IAnimatable> extends AnimatedGeoModel<T> {
        @Override public ResourceLocation getModelResource(T entity) { return new ResourceLocation(ThermalShockReforged.MOD_ID, "geo/fluorite_ore.geo.json"); }
        @Override public ResourceLocation getAnimationResource(T entity) { return new ResourceLocation(ThermalShockReforged.MOD_ID, "animations/fluorite_ore.animation.json"); }
        @Override public ResourceLocation getTextureResource(T entity) {
            var kind = entity instanceof OutcropBlockEntity block ? block.kind : ((OutcropItem)entity).kind;
            return new ResourceLocation(ThermalShockReforged.MOD_ID, "textures/block/" + kind.id + ".png");
        }
    }
}
