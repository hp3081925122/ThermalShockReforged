package com.hp.thermalshockreforged.client.whisper;

import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.model.provider.data.EntityModelData;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;

import com.hp.thermalshockreforged.entity.base.AnimatedPathfinderEntity;
import com.hp.thermalshockreforged.entity.whisper.WhisperContent;
import com.hp.thermalshockreforged.entity.liftbug.LiftbugContent;
import com.hp.thermalshockreforged.entity.aerocel.AerocelContent;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.EntityRenderersEvent;

public final class PassiveTrioRenderers {
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(WhisperContent.WHISPER.get(), context -> new Renderer<>(context, "whisper", .5F, true));
        event.registerEntityRenderer(LiftbugContent.LIFTBUG.get(), context -> new Renderer<>(context, "liftbug", 2.5F, false));
        event.registerEntityRenderer(AerocelContent.AEROCEL.get(), context -> new Renderer<>(context, "cloudercel", 3, false));
    }
    private static final class Renderer<T extends AnimatedPathfinderEntity> extends GeoEntityRenderer<T> {
        Renderer(EntityRendererProvider.Context context, String id, float shadow, boolean head) { super(context, new Model<>(id, head)); shadowRadius = shadow; widthScale = heightScale = 1; }
        @Override public RenderType getRenderType(T entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }
    }
    private static final class Model<T extends AnimatedPathfinderEntity> extends AnimatedGeoModel<T> {
        private final String id;
        private final boolean head;
        Model(String id, boolean head) { this.id = id; this.head = head; }
        @Override public ResourceLocation getModelResource(T entity) { return WhisperContent.id("geo/" + id + ".geo.json"); }
        @Override public ResourceLocation getAnimationResource(T entity) { return WhisperContent.id("animations/" + id + ".animation.json"); }
        @Override public ResourceLocation getTextureResource(T entity) { return WhisperContent.id("textures/entities/" + entity.texture() + ".png"); }
        @Override public void setCustomAnimations(T entity, int instanceId, AnimationEvent state) {
            super.setCustomAnimations(entity, instanceId, state);
            if (!head) return;
            var bone = getAnimationProcessor().getBone("head"); var data = ClipController.extra(state, EntityModelData.class);
            if (bone != null && data != null) { bone.setRotationX(data.headPitch * net.minecraft.util.Mth.DEG_TO_RAD); bone.setRotationY(data.netHeadYaw * net.minecraft.util.Mth.DEG_TO_RAD); }
        }
    }
    private PassiveTrioRenderers() { }
}
