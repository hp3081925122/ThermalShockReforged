package com.hp.thermalshockreforged.client.glastrekker;

import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.model.provider.data.EntityModelData;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.entity.glastrekker.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.client.event.EntityRenderersEvent;

public final class GlastrekkerRenderers {
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(GlastrekkerContent.GLASTREKKER.get(), Renderer::new);
        event.registerEntityRenderer(GlastrekkerContent.ARMOURED_GLASTREKKER.get(), Renderer::new);
    }
    private static ResourceLocation resource(String path) { return new ResourceLocation(ThermalShockReforged.MOD_ID, path); }
    private static final class Model extends AnimatedGeoModel<GlastrekkerEntity> {
        @Override public ResourceLocation getModelResource(GlastrekkerEntity entity) { return resource("geo/sea_treader.geo.json"); }
        @Override public ResourceLocation getTextureResource(GlastrekkerEntity entity) { return resource("textures/entities/" + entity.texture() + ".png"); }
        @Override public ResourceLocation getAnimationResource(GlastrekkerEntity entity) { return resource("animations/sea_treader.animation.json"); }
        @Override public void setCustomAnimations(GlastrekkerEntity entity, int instanceId, AnimationEvent state) {
            super.setCustomAnimations(entity, instanceId, state);
            var body = getAnimationProcessor().getBone("body");
            var data = ClipController.extra(state, EntityModelData.class);
            if (body != null && data != null) {
                body.setRotationX(data.headPitch * Mth.DEG_TO_RAD);
                body.setRotationY(data.netHeadYaw * Mth.DEG_TO_RAD);
            }
        }
    }
    private static final class Renderer extends GeoEntityRenderer<GlastrekkerEntity> {
        private Renderer(EntityRendererProvider.Context context) { super(context, new Model()); shadowRadius = 1; }
        @Override public RenderType getRenderType(GlastrekkerEntity entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }
    }
    private GlastrekkerRenderers() { }
}
