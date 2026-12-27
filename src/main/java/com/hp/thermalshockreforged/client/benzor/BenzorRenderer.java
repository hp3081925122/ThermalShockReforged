package com.hp.thermalshockreforged.client.benzor;

import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.model.provider.data.EntityModelData;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;
import software.bernie.geckolib3.renderers.geo.GeoLayerRenderer;

import com.hp.thermalshockreforged.entity.benzor.*;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.client.event.EntityRenderersEvent;

public final class BenzorRenderer extends GeoEntityRenderer<BenzorEntity> {
    public BenzorRenderer(EntityRendererProvider.Context context) { super(context, new Model()); shadowRadius = 2.2F; addLayer(new Glow(this)); }
    public static void register(EntityRenderersEvent.RegisterRenderers event) { event.registerEntityRenderer(BenzorContent.BENZOR.get(), BenzorRenderer::new); }
    @Override public RenderType getRenderType(BenzorEntity entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }
    private static final class Model extends AnimatedGeoModel<BenzorEntity> {
        @Override public ResourceLocation getModelResource(BenzorEntity entity) { return BenzorContent.id("geo/benzor.geo.json"); }
        @Override public ResourceLocation getAnimationResource(BenzorEntity entity) { return BenzorContent.id("animations/benzor.animation.json"); }
        @Override public ResourceLocation getTextureResource(BenzorEntity entity) { return BenzorContent.id("textures/entities/" + entity.texture() + ".png"); }
        @Override public void setCustomAnimations(BenzorEntity entity, int instanceId, AnimationEvent state) { super.setCustomAnimations(entity, instanceId, state); var head = getAnimationProcessor().getBone("head"); var data = ClipController.extra(state, EntityModelData.class); if (head != null && data != null) { head.setRotationX(data.headPitch * Mth.DEG_TO_RAD); head.setRotationY(data.netHeadYaw * Mth.DEG_TO_RAD); } }
    }
    private static final class Glow extends GeoLayerRenderer<BenzorEntity> {
        private Glow(BenzorRenderer renderer) { super(renderer); }
        @Override public void render(PoseStack pose, MultiBufferSource buffers, int light, BenzorEntity entity, float swing, float amount, float partialTick, float age, float yaw, float pitch) {
            var model = getEntityModel().getModel(getEntityModel().getModelResource(entity)); var glow = RenderType.eyes(BenzorContent.id("textures/entities/benzorglow.png")); getRenderer().render(model, entity, partialTick, glow, pose, buffers, buffers.getBuffer(glow), light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1); }
    }
}
