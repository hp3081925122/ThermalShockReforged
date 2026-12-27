package com.hp.thermalshockreforged.client.mangler;

import com.hp.thermalshockreforged.animation.GeoEntity;
import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.model.provider.data.EntityModelData;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;
import software.bernie.geckolib3.renderers.geo.GeoLayerRenderer;

import com.hp.thermalshockreforged.entity.mangler.*;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.extensions.common.*;
import java.util.function.Function;

public final class ManglerRenderers {
    private ManglerRenderers() { }

    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ManglerContent.MANGLER.get(), factory("mangler25", ManglerEntity::texture, false, 0.5F, 1, false));
        event.registerEntityRenderer(ManglerContent.SUMMONED_MANGLER.get(), factory("mangler25", SummonedManglerEntity::texture, false, 0.5F, 1, false));
        event.registerEntityRenderer(ManglerContent.HERALD.get(), factory("herald", HeraldEntity::texture, false, 1.5F, 1, true));
        event.registerEntityRenderer(ManglerContent.HERALD_DEATH_EFFECT.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
    }

    private static <T extends Mob & GeoEntity> EntityRendererProvider<T> factory(String id, Function<T, String> texture, boolean head, float shadow, float scale, boolean glow) {
        return context -> new Renderer<>(context, new Model<>(id, texture, head), shadow, scale, glow);
    }

    private static ResourceLocation resource(String path) { return new ResourceLocation("thermal_shock_reforged", path); }

    private static final class Model<T extends Mob & GeoEntity> extends AnimatedGeoModel<T> {
        private final String id;
        private final Function<T, String> texture;
        private final boolean head;

        private Model(String id, Function<T, String> texture, boolean head) {
            this.id = id;
            this.texture = texture;
            this.head = head;
        }

        @Override
        public ResourceLocation getModelResource(T entity) { return resource("geo/" + id + ".geo.json"); }

        @Override
        public ResourceLocation getTextureResource(T entity) { return resource("textures/entities/" + texture.apply(entity) + ".png"); }

        @Override
        public ResourceLocation getAnimationResource(T entity) { return resource("animations/" + id + ".animation.json"); }

        @Override
        public void setCustomAnimations(T entity, int id, AnimationEvent state) {
            super.setCustomAnimations(entity, id, state);
            if (!head) return;
            var bone = getAnimationProcessor().getBone(this.id.equals("flare_wrangler") ? "body" : "head");
            var data = ClipController.extra(state, EntityModelData.class);
            if (bone != null && data != null) {
                bone.setRotationX(data.headPitch * net.minecraft.util.Mth.DEG_TO_RAD);
                bone.setRotationY(data.netHeadYaw * net.minecraft.util.Mth.DEG_TO_RAD);
            }
        }
    }

    private static final class Renderer<T extends Mob & GeoEntity> extends GeoEntityRenderer<T> {
        private Renderer(EntityRendererProvider.Context context, AnimatedGeoModel<T> model, float shadow, float scale, boolean glow) {
            super(context, model);
            shadowRadius = shadow;
            widthScale = heightScale = scale;
            if (glow) addLayer(new Glow<>(this));
        }

        @Override
        protected float getDeathMaxRotation(T entity) { return entity instanceof HeraldEntity ? 0 : super.getDeathMaxRotation(entity); }
        @Override
        public RenderType getRenderType(T entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }
    }

    private static final class Glow<T extends Mob & GeoEntity> extends GeoLayerRenderer<T> {


        private Glow(software.bernie.geckolib3.renderers.geo.IGeoRenderer<T> renderer) { super(renderer); }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, T entity, float swing, float amount, float partialTick, float age, float yaw, float pitch) {
            var model = getEntityModel().getModel(getEntityModel().getModelResource(entity));
            var glow = RenderType.eyes(resource("textures/entities/heraldglow.png"));
            getRenderer().render(model, entity, partialTick, glow, pose, buffers, buffers.getBuffer(glow), light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
        }
    }
}
