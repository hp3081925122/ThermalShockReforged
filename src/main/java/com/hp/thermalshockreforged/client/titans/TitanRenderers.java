package com.hp.thermalshockreforged.client.titans;

import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.model.provider.data.EntityModelData;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;
import software.bernie.geckolib3.renderers.geo.GeoLayerRenderer;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.entity.titans.SkeletalTitanEntity;
import com.hp.thermalshockreforged.entity.titans.TitanContent;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.client.event.EntityRenderersEvent;

public final class TitanRenderers {
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(TitanContent.SKELETITAN.get(), Renderer::new);
        event.registerEntityRenderer(TitanContent.FROST_TITAN.get(), Renderer::new);
        event.registerEntityRenderer(TitanContent.MANTLETITAN.get(), Renderer::new);
    }

    private static ResourceLocation resource(String path) { return new ResourceLocation(ThermalShockReforged.MOD_ID, path); }
    private static final class Model extends AnimatedGeoModel<SkeletalTitanEntity> {
        private String modelName(SkeletalTitanEntity entity) { return entity.kind() == SkeletalTitanEntity.Kind.FROST ? "frosttitan" : "skeletitan"; }
        @Override public ResourceLocation getModelResource(SkeletalTitanEntity entity) { return resource("geo/" + modelName(entity) + ".geo.json"); }
        @Override public ResourceLocation getTextureResource(SkeletalTitanEntity entity) { return resource("textures/entities/" + entity.texture() + ".png"); }
        @Override public ResourceLocation getAnimationResource(SkeletalTitanEntity entity) { return resource("animations/" + modelName(entity) + ".animation.json"); }
        @Override public void setCustomAnimations(SkeletalTitanEntity entity, int instanceId, AnimationEvent state) {
            super.setCustomAnimations(entity, instanceId, state);
            var head = getAnimationProcessor().getBone("head");
            var data = ClipController.extra(state, EntityModelData.class);
            if (head != null && data != null) {
                head.setRotationX(data.headPitch * Mth.DEG_TO_RAD);
                head.setRotationY(data.netHeadYaw * Mth.DEG_TO_RAD);
            }
        }
    }

    private static final class Renderer extends GeoEntityRenderer<SkeletalTitanEntity> {
        private Renderer(EntityRendererProvider.Context context) {
            super(context, new Model());
            shadowRadius = .8F;
            addLayer(new Glow(this));
        }
        @Override public RenderType getRenderType(SkeletalTitanEntity entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }
        @Override public void renderEarly(SkeletalTitanEntity entity, PoseStack pose, float partialTick, MultiBufferSource buffers, VertexConsumer buffer, int light, int overlay, float red, float green, float blue, float alpha) {
            widthScale = 1.6F;
            heightScale = 1.6F;
            super.renderEarly(entity, pose, partialTick, buffers, buffer, light, overlay, red, green, blue, alpha);
        }
    }

    private static final class Glow extends GeoLayerRenderer<SkeletalTitanEntity> {
        private Glow(Renderer renderer) { super(renderer); }
        @Override public void render(PoseStack pose, MultiBufferSource buffers, int light, SkeletalTitanEntity entity, float swing, float amount, float partialTick, float age, float yaw, float pitch) {
            var model = getEntityModel().getModel(getEntityModel().getModelResource(entity));
            if (entity.kind() != SkeletalTitanEntity.Kind.MANTLE) return;
            var glow = RenderType.eyes(resource("textures/entities/mantletitanglow.png"));
            getRenderer().render(model, entity, partialTick, glow, pose, buffers, buffers.getBuffer(glow), light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
        }
    }

    private TitanRenderers() { }
}
