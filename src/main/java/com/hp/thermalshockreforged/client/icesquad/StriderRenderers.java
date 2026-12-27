package com.hp.thermalshockreforged.client.icesquad;

import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.model.provider.data.EntityModelData;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;
import software.bernie.geckolib3.renderers.geo.GeoLayerRenderer;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.entity.icesquad.*;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.client.event.EntityRenderersEvent;

public final class StriderRenderers {
    private StriderRenderers() { }
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(IceSquadContent.STRIDER.get(), context -> new Renderer(context, "icidrovehicle", null, 1, 1, "striderglow"));
    }
    private static ResourceLocation resource(String path) { return new ResourceLocation(ThermalShockReforged.MOD_ID, path); }
    private static final class Model extends AnimatedGeoModel<IcidrostriderEntity> {
        private final String id;
        private final String bone;
        private Model(String id, String bone) { this.id = id; this.bone = bone; }
        @Override public ResourceLocation getModelResource(IcidrostriderEntity entity) { return resource("geo/" + id + ".geo.json"); }
        @Override public ResourceLocation getAnimationResource(IcidrostriderEntity entity) { return resource("animations/" + id + ".animation.json"); }
        @Override public ResourceLocation getTextureResource(IcidrostriderEntity entity) { return resource("textures/entities/" + entity.texture() + ".png"); }
        @Override public void setCustomAnimations(IcidrostriderEntity entity, int instanceId, AnimationEvent state) {
            super.setCustomAnimations(entity, instanceId, state);
            if (bone == null) return;
            var current = getAnimationProcessor().getBone(bone); var data = ClipController.extra(state, EntityModelData.class);
            if (current != null && data != null) { current.setRotationX(data.headPitch * Mth.DEG_TO_RAD); current.setRotationY(data.netHeadYaw * Mth.DEG_TO_RAD); }
        }
    }
    private static final class Renderer extends GeoEntityRenderer<IcidrostriderEntity> {
        private Renderer(EntityRendererProvider.Context context, String id, String bone, float scale, float shadow, String glow) {
            super(context, new Model(id, bone)); widthScale = heightScale = scale; shadowRadius = shadow; if (glow != null) addLayer(new Glow(this, glow));
        }
        @Override protected float getDeathMaxRotation(IcidrostriderEntity entity) { return 0; }
        @Override public RenderType getRenderType(IcidrostriderEntity entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }
    }
    private static final class Glow extends GeoLayerRenderer<IcidrostriderEntity> {
        private final ResourceLocation texture;
        private Glow(software.bernie.geckolib3.renderers.geo.IGeoRenderer<IcidrostriderEntity> renderer, String texture) { super(renderer); this.texture = resource("textures/entities/" + texture + ".png"); }
        @Override public void render(PoseStack pose, MultiBufferSource buffers, int light, IcidrostriderEntity entity, float swing, float amount, float partialTick, float age, float yaw, float pitch) {
            var model = getEntityModel().getModel(getEntityModel().getModelResource(entity));
            var glow = RenderType.eyes(texture);
            getRenderer().render(model, entity, partialTick, glow, pose, buffers, buffers.getBuffer(glow), light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
        }
    }
}
