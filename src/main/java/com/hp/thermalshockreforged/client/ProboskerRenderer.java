package com.hp.thermalshockreforged.client;

import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.model.provider.data.EntityModelData;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.entity.ProboskerEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public final class ProboskerRenderer extends GeoEntityRenderer<ProboskerEntity> {
    public ProboskerRenderer(EntityRendererProvider.Context context) {
        super(context, new Model());
        shadowRadius = 0.7F;
    }

    @Override
    public RenderType getRenderType(ProboskerEntity entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) {
        return RenderType.entityTranslucent(texture);
    }

    private static final class Model extends AnimatedGeoModel<ProboskerEntity> {
        @Override
        public ResourceLocation getModelResource(ProboskerEntity entity) {
            return new ResourceLocation(ThermalShockReforged.MOD_ID, "geo/probosker.geo.json");
        }

        @Override
        public ResourceLocation getTextureResource(ProboskerEntity entity) {
            return new ResourceLocation(ThermalShockReforged.MOD_ID, "textures/entities/" + entity.texture() + ".png");
        }

        @Override
        public ResourceLocation getAnimationResource(ProboskerEntity entity) {
            return new ResourceLocation(ThermalShockReforged.MOD_ID, "animations/probosker.animation.json");
        }

        @Override
        public void setCustomAnimations(ProboskerEntity entity, int instance, AnimationEvent state) {
            var head = getAnimationProcessor().getBone("head");
            if (head != null) {
                var data = ClipController.extra(state, EntityModelData.class);
                head.setRotationX(data.headPitch * ((float) Math.PI / 180));
                head.setRotationY(data.netHeadYaw * ((float) Math.PI / 180));
            }
        }
    }
}
