package com.hp.thermalshockreforged.client.bio;

import com.hp.thermalshockreforged.entity.bio.*;
import com.hp.thermalshockreforged.client.geo.*;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.animatable.GeoEntity;
import com.geckolib.constant.dataticket.DataTicket;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.extensions.common.*;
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

    private static Identifier resource(String path) { return Identifier.fromNamespaceAndPath("thermal_shock_reforged", path); }

    private static final class Model<T extends Mob & GeoEntity> extends TsrGeoModel<T> {
        private final String id;
        private final Function<T, String> texture;
        private final boolean head;

        private Model(String id, Function<T, String> texture, boolean head) {
            this.id = id;
            this.texture = texture;
            this.head = head;
        }

        @Override
        public Identifier getModelResource(T entity) { return resource(id); }

        @Override
        public Identifier getTextureResource(T entity) { return resource("textures/entities/" + texture.apply(entity) + ".png"); }

        @Override
        public Identifier getAnimationResource(T entity) { return resource(id); }

        private static final DataTicket<Float> SWING = DataTicket.create("thermal_shock_reforged:mistake_swing", Float.class);
        @Override public void adjustBones(GeoRenderState state, BoneSnapshots bones) {
            if (head) lookAt(state, bones, "head");
            float swing = state.getOrDefaultGeckolibData(SWING, 0F);
            if (swing > 0) bones.ifPresent("body", bone -> bone.setRotX(bone.getRotX() + .35F * net.minecraft.util.Mth.sin(swing * net.minecraft.util.Mth.PI)));
        }
    }

    private static final class Renderer<T extends Mob & GeoEntity> extends TsrGeoEntityRenderer<T> {
        private final TsrGeoModel<T> model;
        private Renderer(EntityRendererProvider.Context context, TsrGeoModel<T> model, float shadow, boolean glow) {
            super(context, model);
            this.model = model;
            shadowRadius = shadow;
            if (glow) withRenderLayer(new Glow<>(this));
        }

        @Override public void addRenderData(T entity, Void related, EntityRenderState state, float partialTick) {
            super.addRenderData(entity, related, state, partialTick);
            if (entity instanceof MistakeEntity mistake) {
                // 原版控制器引用的攻击片段未随模型发布，资源包补上时恢复播放。
                float swing = mistake.getAttackAnim(partialTick);
                boolean hasClip = swing > 0 && model.getBakedAnimation(entity, "attack") != null;
                mistake.updateAttackAnimation(swing > 0, hasClip);
                state.addGeckolibData(Model.SWING, hasClip ? 0F : swing);
            }
        }

        @Override protected RenderType visibleRenderType(EntityRenderState state, Identifier texture) { return RenderTypes.entityTranslucent(texture); }
    }

    private static final class Glow<T extends Mob & GeoEntity> extends GeoEyesLayer<T, Void, EntityRenderState> {


        private Glow(TsrGeoEntityRenderer<T> renderer) { super(renderer); }

        @Override protected Identifier texture(T entity) { return resource("textures/entities/" + (entity instanceof SummonedPixieEntity ? "pixie_rubicon" : "havenlinglow") + ".png"); }
    }
}
