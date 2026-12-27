package com.hp.thermalshockreforged.client.beetles;

import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.model.provider.data.EntityModelData;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;

import com.hp.thermalshockreforged.entity.beetles.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.client.event.EntityRenderersEvent;

public final class BeetleRenderers {
    public static void register(EntityRenderersEvent.RegisterRenderers event) { event.registerEntityRenderer(BeetleContent.CRASHER.get(), CrasherRenderer::new); event.registerEntityRenderer(BeetleContent.THRASHER.get(), ThrasherRenderer::new); event.registerEntityRenderer(BeetleContent.DORMANT.get(), DormantRenderer::new); event.registerEntityRenderer(BeetleContent.ATTACK.get(), net.minecraft.client.renderer.entity.NoopRenderer::new); }
    private static ResourceLocation resource(String path) { return BeetleContent.id(path); }
    private static final class CombatModel<T extends BeetleCombatEntity> extends AnimatedGeoModel<T> {
        private final String model;
        private final boolean headTracking;
        private CombatModel(String model, boolean headTracking) { this.model = model; this.headTracking = headTracking; }
        @Override public ResourceLocation getModelResource(T entity) { return resource("geo/" + model + ".geo.json"); }
        @Override public ResourceLocation getAnimationResource(T entity) { return resource("animations/" + model + ".animation.json"); }
        @Override public ResourceLocation getTextureResource(T entity) { return resource("textures/entities/" + entity.texture() + ".png"); }
        @Override public void setCustomAnimations(T entity, int instance, AnimationEvent state) { super.setCustomAnimations(entity, instance, state); if (headTracking) { var head = getAnimationProcessor().getBone("head"); var data = ClipController.extra(state, EntityModelData.class); if (head != null && data != null) { head.setRotationX(data.headPitch * Mth.DEG_TO_RAD); head.setRotationY(data.netHeadYaw * Mth.DEG_TO_RAD); } } }
    }
    private static final class CrasherRenderer extends GeoEntityRenderer<BeetleCrasherEntity> {
        private CrasherRenderer(EntityRendererProvider.Context context) { super(context, new CombatModel<>("beetle_bastion", false)); shadowRadius = 1.5F; }
        @Override public RenderType getRenderType(BeetleCrasherEntity entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }
        @Override protected float getDeathMaxRotation(BeetleCrasherEntity entity) { return 0; }
    }
    private static final class ThrasherRenderer extends GeoEntityRenderer<BeetleThrasherEntity> {
        private ThrasherRenderer(EntityRendererProvider.Context context) { super(context, new CombatModel<>("blood_beetle", true)); shadowRadius = .5F; }
        @Override public RenderType getRenderType(BeetleThrasherEntity entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }
    }
    private static final class DormantModel extends AnimatedGeoModel<DormantBeetleCrasherEntity> {
        @Override public ResourceLocation getModelResource(DormantBeetleCrasherEntity entity) { return resource("geo/springy.geo.json"); }
        @Override public ResourceLocation getAnimationResource(DormantBeetleCrasherEntity entity) { return resource("animations/springy.animation.json"); }
        @Override public ResourceLocation getTextureResource(DormantBeetleCrasherEntity entity) { return resource("textures/entities/" + entity.texture() + ".png"); }
    }
    private static final class DormantRenderer extends GeoEntityRenderer<DormantBeetleCrasherEntity> {
        private DormantRenderer(EntityRendererProvider.Context context) { super(context, new DormantModel()); shadowRadius = 0; }
        @Override public RenderType getRenderType(DormantBeetleCrasherEntity entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }
    }
    private BeetleRenderers() { }
}
