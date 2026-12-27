package com.hp.thermalshockreforged.client.monolith;

import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.model.provider.data.EntityModelData;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;
import software.bernie.geckolib3.renderers.geo.GeoLayerRenderer;

import com.hp.thermalshockreforged.entity.monolith.*;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.client.event.EntityRenderersEvent;

public final class MonolithRenderers {
    public static void register(EntityRenderersEvent.RegisterRenderers event) { event.registerEntityRenderer(MonolithContent.ACTIVE.get(), ActiveRenderer::new); event.registerEntityRenderer(MonolithContent.DORMANT.get(), DormantRenderer::new); event.registerEntityRenderer(MonolithContent.TASK.get(), net.minecraft.client.renderer.entity.NoopRenderer::new); }
    private static ResourceLocation resource(String path) { return MonolithContent.id(path); }
    private static final class Model<T extends MonolithBaseEntity> extends AnimatedGeoModel<T> {
        private final boolean headTracking;
        private Model(boolean headTracking) { this.headTracking = headTracking; }
        @Override public ResourceLocation getModelResource(T entity) { return resource("geo/monolith.geo.json"); }
        @Override public ResourceLocation getAnimationResource(T entity) { return resource("animations/monolith.animation.json"); }
        @Override public ResourceLocation getTextureResource(T entity) { return resource("textures/entities/" + entity.texture() + ".png"); }
        @Override public void setCustomAnimations(T entity, int instance, AnimationEvent state) { super.setCustomAnimations(entity, instance, state); if (headTracking) { var head = getAnimationProcessor().getBone("head"); var data = ClipController.extra(state, EntityModelData.class); if (head != null && data != null) { head.setRotationX(data.headPitch * Mth.DEG_TO_RAD); head.setRotationY(data.netHeadYaw * Mth.DEG_TO_RAD); } } }
    }
    private static class Renderer<T extends MonolithBaseEntity> extends GeoEntityRenderer<T> {
        private Renderer(EntityRendererProvider.Context context, boolean headTracking) { super(context, new Model<>(headTracking)); shadowRadius = .5F; }
        @Override public RenderType getRenderType(T entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }
        @Override public void renderEarly(T entity, PoseStack pose, float partialTick, MultiBufferSource buffers, VertexConsumer buffer, int light, int overlay, float red, float green, float blue, float alpha) { widthScale = 1.7F; heightScale = 1.7F; super.renderEarly(entity, pose, partialTick, buffers, buffer, light, overlay, red, green, blue, alpha); }
    }
    private static final class ActiveRenderer extends Renderer<MonolithEntity> {
        private ActiveRenderer(EntityRendererProvider.Context context) { super(context, true); addLayer(new Glow(this)); }
        @Override protected float getDeathMaxRotation(MonolithEntity entity) { return 0; }
    }
    private static final class DormantRenderer extends Renderer<DormantMonolithEntity> { private DormantRenderer(EntityRendererProvider.Context context) { super(context, false); } }
    private static final class Glow extends GeoLayerRenderer<MonolithEntity> {
        private Glow(ActiveRenderer renderer) { super(renderer); }
        @Override public void render(PoseStack pose, MultiBufferSource buffers, int light, MonolithEntity entity, float swing, float amount, float partialTick, float age, float yaw, float pitch) {
            var model = getEntityModel().getModel(getEntityModel().getModelResource(entity)); var glow = RenderType.eyes(resource("textures/entities/monolith25glow.png")); getRenderer().render(model, entity, partialTick, glow, pose, buffers, buffers.getBuffer(glow), light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1); }
    }
    private MonolithRenderers() { }
}
