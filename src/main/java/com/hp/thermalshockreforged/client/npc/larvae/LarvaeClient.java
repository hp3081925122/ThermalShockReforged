package com.hp.thermalshockreforged.client.npc.larvae;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.npc.larvae.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.*;
import com.hp.thermalshockreforged.client.geo.*;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.rendertype.RenderType;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(modid = ThermalShockReforged.MOD_ID, value = Dist.CLIENT)
public final class LarvaeClient {
    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(LarvaeContent.LARVAE.get(), context -> new Renderer(context, false));
        event.registerEntityRenderer(LarvaeContent.LAUT_PAIN.get(), context -> new Renderer(context, true));
    }
    @SubscribeEvent
    public static void screens(RegisterMenuScreensEvent event) { for (var page : LarvaePage.values()) event.register(LarvaeContent.menu(page), LarvaeScreen::new); }
    private static Identifier id(String path) { return Identifier.fromNamespaceAndPath(ThermalShockReforged.MOD_ID, path); }
    private static final class Renderer extends TsrGeoEntityRenderer<LarvaeEntity> {
        private final boolean laut;
        Renderer(EntityRendererProvider.Context context, boolean laut) { super(context, new Model()); this.laut = laut; shadowRadius = laut ? .5F : 0; }
        @Override protected float getDeathMaxRotation(GeoRenderState state) { return laut ? 0 : super.getDeathMaxRotation(state); }
        @Override protected RenderType visibleRenderType(EntityRenderState state, Identifier texture) { return RenderTypes.entityTranslucent(texture); }
    }
    private static final class Model extends TsrGeoModel<LarvaeEntity> {
        @Override public Identifier getModelResource(LarvaeEntity entity) { return id(entity.isLaut() ? "laut_pain" : "larvae"); }
        @Override public Identifier getAnimationResource(LarvaeEntity entity) { return id(entity.isLaut() ? "laut_pain" : "larvae"); }
        @Override public Identifier getTextureResource(LarvaeEntity entity) { return id("textures/entities/" + entity.texture() + ".png"); }
    }
}
