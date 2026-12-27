package com.hp.thermalshockreforged.client.fauna;

import com.hp.thermalshockreforged.animation.GeoEntity;
import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.model.provider.data.EntityModelData;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;
import software.bernie.geckolib3.renderers.geo.GeoLayerRenderer;

import com.hp.thermalshockreforged.entity.fauna.*;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.extensions.common.*;
import java.util.function.Function;

public final class FaunaRenderers {
    private FaunaRenderers() { }

    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(FaunaEntities.BONERAHNA.get(), factory("bonerahna", BonerahnaEntity::texture, false, 0.2F, 1, false));
        event.registerEntityRenderer(FaunaEntities.CHROMEFISH.get(), factory("chromefish", ChromefishEntity::texture, true, 0.2F, 1, false));
        event.registerEntityRenderer(FaunaEntities.TORPEDO.get(), factory("torpedo", TorpedoEntity::texture, false, 0.4F, 1.4F, true));
        event.registerEntityRenderer(FaunaEntities.TRILOBITE.get(), factory("trilobit", TrilobiteEntity::texture, true, 0.7F, 1, false));
        event.registerEntityRenderer(FaunaEntities.WILLOGRADE.get(), factory("roly_poly", WillogradeEntity::texture, false, 1, 1, false));
        event.registerEntityRenderer(FaunaEntities.FLARE.get(), factory("flare25", FlareEntity::texture, true, 0.3F, 1, false));
        event.registerEntityRenderer(FaunaEntities.GORE_FLAYER_ORB.get(), net.minecraft.client.renderer.entity.ThrownItemRenderer::new);
        event.registerBlockEntityRenderer(FaunaEntities.CAULDRON_ENTITY.get(), CauldronRenderer::new);
    }

    public static void particles(net.minecraftforge.client.event.RegisterParticleProvidersEvent event) {
        event.register(FaunaEntities.WHITE_ORB.get(), WhiteOrbParticle.Provider::new);
    }

    public static void extensions(com.hp.thermalshockreforged.client.ClientBindings event) {
        event.registerItem(new IClientItemExtensions() {
            private CauldronItemRenderer renderer;

            @Override
            public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new CauldronItemRenderer();
                return renderer;
            }
        }, FaunaEntities.CAULDRON_ITEM.get());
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
            var bone = getAnimationProcessor().getBone(this.id.equals("chromefish") ? "body" : "head");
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
        public RenderType getRenderType(T entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }
    }

    private static final class Glow<T extends Mob & GeoEntity> extends GeoLayerRenderer<T> {
        private static final ResourceLocation TEXTURE = resource("textures/entities/torpedoglow.png");

        private Glow(software.bernie.geckolib3.renderers.geo.IGeoRenderer<T> renderer) { super(renderer); }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, T entity, float swing, float amount, float partialTick, float age, float yaw, float pitch) {
            var model = getEntityModel().getModel(getEntityModel().getModelResource(entity));
            var glow = RenderType.eyes(TEXTURE);
            getRenderer().render(model, entity, partialTick, glow, pose, buffers, buffers.getBuffer(glow), light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
        }
    }
}
