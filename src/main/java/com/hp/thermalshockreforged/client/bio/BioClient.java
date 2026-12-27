package com.hp.thermalshockreforged.client.bio;

import com.hp.thermalshockreforged.animation.GeoEntity;
import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.model.provider.data.EntityModelData;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;
import software.bernie.geckolib3.renderers.geo.GeoLayerRenderer;

import com.hp.thermalshockreforged.entity.bio.*;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.extensions.common.*;
import java.util.function.Function;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.bio.BioContent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(modid = ThermalShockReforged.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class BioClient {
    private BioClient() { }

    @SubscribeEvent
    public static void screensSetup(net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent setup) {
        setup.enqueueWork(() -> screens(new com.hp.thermalshockreforged.client.ClientBindings()));
    }

    public static void screens(com.hp.thermalshockreforged.client.ClientBindings event) { event.register(BioContent.MENU.get(), BiofuserScreen::new); }

    @SubscribeEvent
    public static void extensionsSetup(net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent setup) {
        setup.enqueueWork(() -> extensions(new com.hp.thermalshockreforged.client.ClientBindings()));
    }

    public static void extensions(com.hp.thermalshockreforged.client.ClientBindings event) { SurstrommingClient.extensions(event); }

    @SubscribeEvent
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(BioMobs.SLICKPEDE.get(), factory("slickpede", SlickpedeEntity::texture, false, .3F, false));
        event.registerEntityRenderer(BioMobs.BUTTERBUG.get(), factory("butterbug", ButterbugEntity::texture, false, .7F, false));
        event.registerEntityRenderer(BioMobs.MISTAKE.get(), factory("mistake", MistakeEntity::texture, true, .4F, false));
        event.registerEntityRenderer(BioMobs.FLYTRAP.get(), factory("flytrap", FlytrapEntity::texture, false, .5F, false));
        event.registerEntityRenderer(BioMobs.HAVENLING.get(), factory("havenling", HavenlingEntity::texture, false, .8F, true));
        event.registerEntityRenderer(BioMobs.DORMANT_HAVENLING.get(), factory("havenling", HavenlingEntity::texture, false, .8F, false));
        event.registerEntityRenderer(BioMobs.SUMMONED_PIXIE.get(), factory("pixie", SummonedPixieEntity::texture, false, 0, true));
    }

    private static <T extends Mob & GeoEntity> EntityRendererProvider<T> factory(String id, Function<T, String> texture, boolean head, float shadow, boolean glow) {
        return context -> new Renderer<>(context, new Model<>(id, texture, head), shadow, glow);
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
            if (entity instanceof MistakeEntity mistake) {
                // 原版控制器引用的攻击片段未随模型发布，资源包补上时恢复播放。
                float swing = mistake.getAttackAnim(state.getPartialTick());
                boolean hasClip = swing > 0 && getAnimation("attack", entity) != null;
                mistake.updateAttackAnimation(swing > 0, hasClip);
                if (!hasClip && swing > 0) {
                    var body = getAnimationProcessor().getBone("body");
                    if (body != null) body.setRotationX(body.getRotationX() + .35F * net.minecraft.util.Mth.sin(swing * net.minecraft.util.Mth.PI));
                }
            }
            if (!head) return;
            var bone = getAnimationProcessor().getBone("head");
            var data = ClipController.extra(state, EntityModelData.class);
            if (bone != null && data != null) {
                bone.setRotationX(data.headPitch * net.minecraft.util.Mth.DEG_TO_RAD);
                bone.setRotationY(data.netHeadYaw * net.minecraft.util.Mth.DEG_TO_RAD);
            }
        }
    }

    private static final class Renderer<T extends Mob & GeoEntity> extends GeoEntityRenderer<T> {
        private Renderer(EntityRendererProvider.Context context, AnimatedGeoModel<T> model, float shadow, boolean glow) {
            super(context, model);
            shadowRadius = shadow;
            if (glow) addLayer(new Glow<>(this));
        }

        @Override
        public RenderType getRenderType(T entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }
    }

    private static final class Glow<T extends Mob & GeoEntity> extends GeoLayerRenderer<T> {


        private Glow(software.bernie.geckolib3.renderers.geo.IGeoRenderer<T> renderer) { super(renderer); }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, T entity, float swing, float amount, float partialTick, float age, float yaw, float pitch) {
            var model = getEntityModel().getModel(getEntityModel().getModelResource(entity));
            var glow = RenderType.eyes(resource("textures/entities/" + (entity instanceof SummonedPixieEntity ? "pixie_rubicon" : "havenlinglow") + ".png"));
            getRenderer().render(model, entity, partialTick, glow, pose, buffers, buffers.getBuffer(glow), light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
        }
    }
}
