package com.hp.thermalshockreforged.client.jellercel;

import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;
import software.bernie.geckolib3.renderers.geo.GeoLayerRenderer;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.entity.jellercel.JellercelContent;
import com.hp.thermalshockreforged.entity.jellercel.JellercelEntity;
import com.hp.thermalshockreforged.entity.jellercel.JellercelKind;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.EntityRenderersEvent;

public final class JellercelRenderers {
    private JellercelRenderers() { }
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        for (JellercelKind kind : JellercelKind.values()) event.registerEntityRenderer(JellercelContent.type(kind), context -> new Renderer(context, kind));
    }
    private static ResourceLocation resource(String path) { return new ResourceLocation(ThermalShockReforged.MOD_ID, path); }
    private static final class Model extends AnimatedGeoModel<JellercelEntity> {
        private final ResourceLocation model;
        private final ResourceLocation animation;
        private Model(JellercelKind kind) { model = resource("geo/" + kind.id + ".geo.json"); animation = resource("animations/" + kind.id + ".animation.json"); }
        @Override public ResourceLocation getModelResource(JellercelEntity entity) { return model; }
        @Override public ResourceLocation getTextureResource(JellercelEntity entity) { return resource("textures/entities/" + entity.texture() + ".png"); }
        @Override public ResourceLocation getAnimationResource(JellercelEntity entity) { return animation; }
    }
    private static final class Renderer extends GeoEntityRenderer<JellercelEntity> {
        private Renderer(EntityRendererProvider.Context context, JellercelKind kind) {
            super(context, new Model(kind));
            shadowRadius = kind.shadow;
            addLayer(new Glow(this, kind));
        }
        @Override public RenderType getRenderType(JellercelEntity entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }
    }
    private static final class Glow extends GeoLayerRenderer<JellercelEntity> {
        private final ResourceLocation texture;
        private Glow(Renderer renderer, JellercelKind kind) { super(renderer); texture = resource("textures/entities/" + kind.glow + ".png"); }
        @Override public void render(PoseStack pose, MultiBufferSource buffers, int light, JellercelEntity entity, float swing, float amount, float partialTick, float age, float yaw, float pitch) {
            var model = getEntityModel().getModel(getEntityModel().getModelResource(entity));
            RenderType glow = RenderType.eyes(texture);
            getRenderer().render(model, entity, partialTick, glow, pose, buffers, buffers.getBuffer(glow), light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
        }
    }
}
