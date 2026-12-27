package com.hp.thermalshockreforged.client.gaze;

import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.model.provider.data.EntityModelData;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.entity.base.AnimatedMonsterEntity;
import com.hp.thermalshockreforged.entity.gaze.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.client.event.*;

public final class GazeRenderers {
    private GazeRenderers() { }
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(GazeContent.LANTERNBEARER.get(), context -> new Renderer(context, "lanternbearer", .5F, true));
        event.registerEntityRenderer(GazeContent.LENS.get(), context -> new Renderer(context, "lens", .5F, false));
        event.registerEntityRenderer(GazeContent.SPIRIT.get(), context -> new Renderer(context, "spirit", .3F, false));
        event.registerEntityRenderer(GazeContent.LANTERN_DEATH.get(), NoopRenderer::new);
    }
    public static void particles(RegisterParticleProvidersEvent event) {
        event.register(GazeContent.LENS_VISAGE_1.get(), LensVisageParticle.Provider::new);
        event.register(GazeContent.LENS_VISAGE_2.get(), LensVisageParticle.Provider::new);
    }
    private static final class Model extends AnimatedGeoModel<AnimatedMonsterEntity> {
        private final ResourceLocation model;
        private final ResourceLocation animation;
        private Model(String name) {
            model = new ResourceLocation(ThermalShockReforged.MOD_ID, "geo/" + name + ".geo.json");
            animation = new ResourceLocation(ThermalShockReforged.MOD_ID, "animations/" + name + ".animation.json");
        }
        @Override public ResourceLocation getModelResource(AnimatedMonsterEntity entity) { return model; }
        @Override public ResourceLocation getAnimationResource(AnimatedMonsterEntity entity) { return animation; }
        @Override public ResourceLocation getTextureResource(AnimatedMonsterEntity entity) { return new ResourceLocation(ThermalShockReforged.MOD_ID, "textures/entities/" + entity.texture() + ".png"); }
        @Override public void setCustomAnimations(AnimatedMonsterEntity entity, int instance, AnimationEvent state) {
            super.setCustomAnimations(entity, instance, state);
            if (!(entity instanceof SpiritEntity)) return;
            var head = getAnimationProcessor().getBone("head");
            var data = ClipController.extra(state, EntityModelData.class);
            if (head != null && data != null) { head.setRotationX(data.headPitch * Mth.DEG_TO_RAD); head.setRotationY(data.netHeadYaw * Mth.DEG_TO_RAD); }
        }
    }
    private static final class Renderer extends GeoEntityRenderer<AnimatedMonsterEntity> {
        private final boolean fixedDeath;
        private Renderer(EntityRendererProvider.Context context, String name, float shadow, boolean fixedDeath) { super(context, new Model(name)); shadowRadius = shadow; this.fixedDeath = fixedDeath; }
        @Override public RenderType getRenderType(AnimatedMonsterEntity entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }
        @Override protected float getDeathMaxRotation(AnimatedMonsterEntity entity) { return fixedDeath ? 0 : super.getDeathMaxRotation(entity); }
    }
}
