package com.hp.thermalshockreforged.client.gravers;

import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.model.provider.data.EntityModelData;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;
import software.bernie.geckolib3.renderers.geo.GeoLayerRenderer;

import com.hp.thermalshockreforged.entity.gravers.*;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.client.event.EntityRenderersEvent;

public final class GraverRenderers {
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(GraverContent.GRAVER.get(), context -> new Renderer<>(context, "chorpse", .5F, null));
        event.registerEntityRenderer(GraverContent.NEON.get(), context -> new Renderer<>(context, "lime_graver", .5F, "neon_lime_graver"));
        event.registerEntityRenderer(GraverContent.ASSIMILATOR.get(), context -> new Renderer<>(context, "infected_snobol", .5F, null));
        event.registerEntityRenderer(GraverContent.ASSIMILATED.get(), context -> new Renderer<>(context, "infected_graver", .5F, null));
        event.registerEntityRenderer(GraverContent.RAZORAPTOR.get(), context -> new Renderer<>(context, "infected_razorwing", .7F, "razoraptroglow"));
        event.registerEntityRenderer(GraverContent.STRIKE.get(), NoopRenderer::new);
    }
    private static final class Model<T extends GraverFamilyEntity> extends AnimatedGeoModel<T> {
        private final String name;
        private Model(String name) { this.name = name; }
        @Override public ResourceLocation getModelResource(T entity) { return GraverContent.id("geo/" + name + ".geo.json"); }
        @Override public ResourceLocation getAnimationResource(T entity) { return GraverContent.id("animations/" + name + ".animation.json"); }
        @Override public ResourceLocation getTextureResource(T entity) { return GraverContent.id("textures/entities/" + entity.texture() + ".png"); }
        @Override public void setCustomAnimations(T entity, int instance, AnimationEvent state) {
            super.setCustomAnimations(entity, instance, state);
            var head = getAnimationProcessor().getBone("head"); var data = ClipController.extra(state, EntityModelData.class);
            if (head != null && data != null) { head.setRotationX(data.headPitch * Mth.DEG_TO_RAD); head.setRotationY(data.netHeadYaw * Mth.DEG_TO_RAD); }
        }
    }
    private static final class Renderer<T extends GraverFamilyEntity> extends GeoEntityRenderer<T> {
        private Renderer(EntityRendererProvider.Context context, String model, float shadow, String glow) { super(context, new Model<>(model)); shadowRadius = shadow; if (glow != null) addLayer(new Glow<>(this, glow)); }
        @Override public RenderType getRenderType(T entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }
    }
    private static final class Glow<T extends GraverFamilyEntity> extends GeoLayerRenderer<T> {
        private final ResourceLocation texture;
        private Glow(Renderer<T> renderer, String texture) { super(renderer); this.texture = GraverContent.id("textures/entities/" + texture + ".png"); }
        @Override public void render(PoseStack pose, MultiBufferSource buffers, int light, T entity, float swing, float amount, float partialTick, float age, float yaw, float pitch) {
            var model = getEntityModel().getModel(getEntityModel().getModelResource(entity));
            var glow = RenderType.eyes(texture);
            getRenderer().render(model, entity, partialTick, glow, pose, buffers, buffers.getBuffer(glow), light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
        }
    }
    private GraverRenderers() { }
}
