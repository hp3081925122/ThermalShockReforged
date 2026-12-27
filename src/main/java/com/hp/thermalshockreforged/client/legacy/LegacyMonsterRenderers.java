package com.hp.thermalshockreforged.client.legacy;

import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.model.provider.data.EntityModelData;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;
import software.bernie.geckolib3.renderers.geo.GeoLayerRenderer;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.entity.base.AnimatedMonsterEntity;
import com.hp.thermalshockreforged.entity.legacy.LegacyContent;
import com.hp.thermalshockreforged.entity.legacy.SolaEntity;
import com.hp.thermalshockreforged.entity.legacy.LilJellyEntity;
import com.hp.thermalshockreforged.entity.magnetite.MagnetiteContent;
import com.hp.thermalshockreforged.entity.magnetite.MagnetiteEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.client.event.EntityRenderersEvent;

public final class LegacyMonsterRenderers {
    private LegacyMonsterRenderers() { }
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(LegacyContent.SOLA.get(), context -> new Renderer(context, "sola", .3F, "sola"));
        event.registerEntityRenderer(MagnetiteContent.MAGNETITE.get(), context -> new Renderer(context, "magnetite", .5F, "magnetite_glow"));
        event.registerEntityRenderer(LegacyContent.SPECTRE.get(), context -> new Renderer(context, "specter", 0, "specter"));
        event.registerEntityRenderer(LegacyContent.LIL_JELLY.get(), context -> new Renderer(context, "liljelly", .2F, null));
    }

    private static final class Model extends AnimatedGeoModel<AnimatedMonsterEntity> {
        private final ResourceLocation model;
        private final ResourceLocation animation;
        private Model(String id) {
            model = new ResourceLocation(ThermalShockReforged.MOD_ID, "geo/" + id + ".geo.json");
            animation = new ResourceLocation(ThermalShockReforged.MOD_ID, "animations/" + id + ".animation.json");
        }
        @Override public ResourceLocation getModelResource(AnimatedMonsterEntity entity) { return model; }
        @Override public ResourceLocation getTextureResource(AnimatedMonsterEntity entity) { return new ResourceLocation(ThermalShockReforged.MOD_ID, "textures/entities/" + entity.texture() + ".png"); }
        @Override public ResourceLocation getAnimationResource(AnimatedMonsterEntity entity) { return animation; }
        @Override public void setCustomAnimations(AnimatedMonsterEntity entity, int instanceId, AnimationEvent state) {
            super.setCustomAnimations(entity, instanceId, state);
            if (entity instanceof MagnetiteEntity || entity instanceof LilJellyEntity) {
                var head = getAnimationProcessor().getBone("head");
                var data = ClipController.extra(state, EntityModelData.class);
                if (head != null && data != null) { head.setRotationX(data.headPitch * Mth.DEG_TO_RAD); head.setRotationY(data.netHeadYaw * Mth.DEG_TO_RAD); }
            }
        }
    }

    private static final class Renderer extends GeoEntityRenderer<AnimatedMonsterEntity> {
        private Renderer(EntityRendererProvider.Context context, String id, float shadow, String glow) {
            super(context, new Model(id));
            shadowRadius = shadow;
            if (glow != null) addLayer(new Glow(this, glow));
        }
        @Override public RenderType getRenderType(AnimatedMonsterEntity entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }
        @Override public void renderEarly(AnimatedMonsterEntity entity, PoseStack pose, float partialTick, MultiBufferSource buffers, VertexConsumer buffer, int light, int overlay, float red, float green, float blue, float alpha) {
            float scale = entity instanceof SolaEntity sola ? sola.visualScale() : 1;
            widthScale = scale; heightScale = scale;
            super.renderEarly(entity, pose, partialTick, buffers, buffer, light, overlay, red, green, blue, alpha);
        }
    }

    private static final class Glow extends GeoLayerRenderer<AnimatedMonsterEntity> {
        private final ResourceLocation texture;
        private Glow(Renderer renderer, String id) { super(renderer); texture = new ResourceLocation(ThermalShockReforged.MOD_ID, "textures/entities/" + id + ".png"); }
        @Override public void render(PoseStack pose, MultiBufferSource buffers, int light, AnimatedMonsterEntity entity, float swing, float amount, float partialTick, float age, float yaw, float pitch) {
            var model = getEntityModel().getModel(getEntityModel().getModelResource(entity));
            RenderType glow = RenderType.eyes(texture);
            getRenderer().render(model, entity, partialTick, glow, pose, buffers, buffers.getBuffer(glow), light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
        }
    }
}
