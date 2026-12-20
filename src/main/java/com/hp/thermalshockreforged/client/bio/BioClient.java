package com.hp.thermalshockreforged.client.bio;

import com.hp.thermalshockreforged.entity.bio.*;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.extensions.common.*;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.*;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;
import java.util.function.Function;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.bio.BioContent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(modid = ThermalShockReforged.MOD_ID, value = Dist.CLIENT)
public final class BioClient {
    private BioClient() { }

    @SubscribeEvent
    public static void screens(RegisterMenuScreensEvent event) { event.register(BioContent.MENU.get(), BiofuserScreen::new); }

    @SubscribeEvent
    public static void extensions(RegisterClientExtensionsEvent event) { SurstrommingClient.extensions(event); }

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

    private static ResourceLocation resource(String path) { return ResourceLocation.fromNamespaceAndPath("thermal_shock_reforged", path); }

    private static final class Model<T extends Mob & GeoEntity> extends GeoModel<T> {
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
        public void setCustomAnimations(T entity, long id, AnimationState<T> state) {
            super.setCustomAnimations(entity, id, state);
            if (entity instanceof MistakeEntity mistake) {
                // 原版控制器引用的攻击片段未随模型发布，资源包补上时恢复播放。
                float swing = mistake.getAttackAnim(state.getPartialTick());
                boolean hasClip = swing > 0 && getAnimation(entity, "attack") != null;
                mistake.updateAttackAnimation(swing > 0, hasClip);
                if (!hasClip && swing > 0) {
                    var body = getAnimationProcessor().getBone("body");
                    if (body != null) body.setRotX(body.getRotX() + .35F * net.minecraft.util.Mth.sin(swing * net.minecraft.util.Mth.PI));
                }
            }
            if (!head) return;
            var bone = getAnimationProcessor().getBone("head");
            var data = state.getData(DataTickets.ENTITY_MODEL_DATA);
            if (bone != null && data != null) {
                bone.setRotX(data.headPitch() * net.minecraft.util.Mth.DEG_TO_RAD);
                bone.setRotY(data.netHeadYaw() * net.minecraft.util.Mth.DEG_TO_RAD);
            }
        }
    }

    private static final class Renderer<T extends Mob & GeoEntity> extends GeoEntityRenderer<T> {
        private Renderer(EntityRendererProvider.Context context, GeoModel<T> model, float shadow, boolean glow) {
            super(context, model);
            shadowRadius = shadow;
            if (glow) addRenderLayer(new Glow<>(this));
        }

        @Override
        public RenderType getRenderType(T entity, ResourceLocation texture, MultiBufferSource buffers, float partialTick) { return RenderType.entityTranslucent(texture); }
    }

    private static final class Glow<T extends Mob & GeoEntity> extends GeoRenderLayer<T> {


        private Glow(GeoRenderer<T> renderer) { super(renderer); }

        @Override
        public void render(PoseStack pose, T entity, BakedGeoModel model, RenderType type, MultiBufferSource buffers, VertexConsumer vertices, float partialTick, int light, int overlay) {
            var glow = RenderType.eyes(resource("textures/entities/" + (entity instanceof SummonedPixieEntity ? "pixie_rubicon" : "havenlinglow") + ".png"));
            getRenderer().reRender(model, pose, buffers, entity, glow, buffers.getBuffer(glow), partialTick, light, OverlayTexture.NO_OVERLAY, -1);
        }
    }
}
