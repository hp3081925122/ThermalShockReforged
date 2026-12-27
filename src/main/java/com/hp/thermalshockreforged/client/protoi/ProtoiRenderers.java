package com.hp.thermalshockreforged.client.protoi;

import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.model.provider.data.EntityModelData;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;
import software.bernie.geckolib3.renderers.geo.GeoLayerRenderer;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.entity.protoi.*;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraftforge.client.event.EntityRenderersEvent;
import com.hp.thermalshockreforged.entity.magnetite.MagnetiteContent;
import com.hp.thermalshockreforged.client.legacy.LegacyMonsterRenderers;

public final class ProtoiRenderers {
    private ProtoiRenderers() { }
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ProtoiContent.GAMMA.get(), context -> new Renderer(context, "protoi_gamma", 1, .3F));
        event.registerEntityRenderer(ProtoiContent.DELTA.get(), context -> new Renderer(context, "protoi_delta", 1, .8F));
        event.registerEntityRenderer(ProtoiContent.EPSILON.get(), ProtoiEpsilonRenderer::new);
        event.registerEntityRenderer(ProtoiContent.EPSILON_ATTACK.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        event.registerEntityRenderer(ProtoiContent.DELTA_VOLLEY.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        event.registerEntityRenderer(ProtoiContent.SUNBEAM_ATTACK.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        event.registerEntityRenderer(ProtoiContent.SUNBEAM.get(), context -> new Renderer(context, "protoi_sunbeam", 1, 1));
        event.registerEntityRenderer(ProtoiContent.SUNBEAM_BULLET.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(MagnetiteContent.BULLET.get(), ThrownItemRenderer::new);
        LegacyMonsterRenderers.register(event);
    }
    private static final class Model extends AnimatedGeoModel<ProtoiEntityBase> {
        private final String id;
        private Model(String id) { this.id = id; }
        @Override public ResourceLocation getModelResource(ProtoiEntityBase entity) { return new ResourceLocation(ThermalShockReforged.MOD_ID, "geo/" + id + ".geo.json"); }
        @Override public ResourceLocation getTextureResource(ProtoiEntityBase entity) { return new ResourceLocation(ThermalShockReforged.MOD_ID, "textures/entities/" + entity.texture() + ".png"); }
        @Override public ResourceLocation getAnimationResource(ProtoiEntityBase entity) { return new ResourceLocation(ThermalShockReforged.MOD_ID, "animations/" + id + ".animation.json"); }
        @Override public void setCustomAnimations(ProtoiEntityBase entity, int instanceId, AnimationEvent state) {
            super.setCustomAnimations(entity, instanceId, state);
            if (entity instanceof ProtoiDeltaEntity || entity instanceof ProtoiSunbeamEntity) {
                var head = getAnimationProcessor().getBone("head");
                var data = ClipController.extra(state, EntityModelData.class);
                if (head != null && data != null) { head.setRotationX(data.headPitch * Mth.DEG_TO_RAD); head.setRotationY(data.netHeadYaw * Mth.DEG_TO_RAD); }
            }
        }
    }
    private static final class Renderer extends GeoEntityRenderer<ProtoiEntityBase> {
        private Renderer(EntityRendererProvider.Context context, String id, float scale, float shadow) { super(context, new Model(id)); widthScale = heightScale = scale; shadowRadius = shadow; if (id.equals("protoi_sunbeam")) addLayer(new SunbeamGlow(this)); }
        @Override public RenderType getRenderType(ProtoiEntityBase entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return entity instanceof ProtoiGammaEntity || entity instanceof ProtoiDeltaEntity || entity instanceof ProtoiSunbeamEntity ? RenderType.entityTranslucent(texture) : super.getRenderType(entity, partialTick, pose, buffers, vertices, light, texture); }
        @Override protected float getDeathMaxRotation(ProtoiEntityBase entity) { return entity instanceof ProtoiSunbeamEntity ? 0 : super.getDeathMaxRotation(entity); }
    }
    private static final class SunbeamGlow extends GeoLayerRenderer<ProtoiEntityBase> {
        private static final ResourceLocation TEXTURE = new ResourceLocation(ThermalShockReforged.MOD_ID, "textures/entities/sunbeam_glow.png");
        private SunbeamGlow(Renderer renderer) { super(renderer); }
        @Override public void render(PoseStack pose, MultiBufferSource buffers, int light, ProtoiEntityBase entity, float swing, float amount, float partialTick, float age, float yaw, float pitch) {
            var model = getEntityModel().getModel(getEntityModel().getModelResource(entity));
            RenderType glow = RenderType.eyes(TEXTURE);
            getRenderer().render(model, entity, partialTick, glow, pose, buffers, buffers.getBuffer(glow), light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
        }
    }
}
