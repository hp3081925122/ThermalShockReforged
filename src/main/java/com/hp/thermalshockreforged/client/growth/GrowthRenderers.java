package com.hp.thermalshockreforged.client.growth;

import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.model.provider.data.EntityModelData;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;
import software.bernie.geckolib3.renderers.geo.GeoItemRenderer;
import software.bernie.geckolib3.renderers.geo.GeoBlockRenderer;

import com.hp.thermalshockreforged.content.growth.*;
import com.hp.thermalshockreforged.entity.growth.*;
import net.minecraft.client.renderer.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.extensions.common.*;

public final class GrowthRenderers {
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(GrowthContent.GEL_ENTITY.get(), BlockRenderer::new);
        event.registerEntityRenderer(GrowthEntities.GELSHOOTER.get(), GelshooterRenderer::new);
        event.registerEntityRenderer(GrowthEntities.GELSHOOTER_BULLET.get(), net.minecraft.client.renderer.entity.ThrownItemRenderer::new);
    }

    public static void extensions(com.hp.thermalshockreforged.client.ClientBindings event) {
        event.registerItem(new IClientItemExtensions() {
            private ItemRenderer renderer;
            @Override public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new ItemRenderer();
                return renderer;
            }
        }, GrowthContent.GEL_BULB_ITEM.get());
    }

    private static final class BlockRenderer extends GeoBlockRenderer<GelBulbBlockEntity> {
        private BlockRenderer(net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context context) { super(context, new Model<>()); }
        @Override public RenderType getRenderType(GelBulbBlockEntity entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) {
            return RenderType.entityTranslucent(texture);
        }
    }

    private static final class ItemRenderer extends GeoItemRenderer<GelBulbItem> {
        private ItemRenderer() { super(new Model<>()); }
        @Override public RenderType getRenderType(GelBulbItem item, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) {
            return RenderType.entityTranslucent(texture);
        }
    }

    private static final class Model<T extends IAnimatable> extends AnimatedGeoModel<T> {
        @Override public ResourceLocation getModelResource(T entity) { return new ResourceLocation("thermal_shock_reforged", "geo/gelbulb.geo.json"); }
        @Override public ResourceLocation getTextureResource(T entity) { return new ResourceLocation("thermal_shock_reforged", "textures/block/geldrop.png"); }
        @Override public ResourceLocation getAnimationResource(T entity) { return new ResourceLocation("thermal_shock_reforged", "animations/gelbulb.animation.json"); }
    }

    private static final class GelshooterRenderer extends GeoEntityRenderer<GelshooterEntity> {
        private GelshooterRenderer(net.minecraft.client.renderer.entity.EntityRendererProvider.Context context) { super(context,new GelshooterModel()); shadowRadius=.2f; }
        @Override public RenderType getRenderType(GelshooterEntity entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }
    }
    private static final class GelshooterModel extends AnimatedGeoModel<GelshooterEntity> {
        @Override public ResourceLocation getModelResource(GelshooterEntity entity) { return new ResourceLocation("thermal_shock_reforged","geo/gelshooter.geo.json"); }
        @Override public ResourceLocation getTextureResource(GelshooterEntity entity) { return new ResourceLocation("thermal_shock_reforged","textures/entities/"+entity.texture()+".png"); }
        @Override public ResourceLocation getAnimationResource(GelshooterEntity entity) { return new ResourceLocation("thermal_shock_reforged","animations/gelshooter.animation.json"); }
        @Override public void setCustomAnimations(GelshooterEntity entity, int id, AnimationEvent state) {
            var head=getAnimationProcessor().getBone("head");
            if(head!=null) {
                var data=ClipController.extra(state, EntityModelData.class);
                head.setRotationX(data.headPitch*(float)(Math.PI/180));
                head.setRotationY(data.netHeadYaw*(float)(Math.PI/180));
            }
        }
    }
}
