package com.hp.thermalshockreforged.client.status;

import com.hp.thermalshockreforged.content.status.StatusContent;
import net.minecraft.world.effect.MobEffectInstance;
import net.neoforged.neoforge.client.extensions.common.IClientMobEffectExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

@EventBusSubscriber(modid = ThermalShockReforged.MOD_ID, value = Dist.CLIENT)
public final class StatusClient {
    private static final Identifier FROSTBITE_INDICATOR = Identifier.fromNamespaceAndPath(ThermalShockReforged.MOD_ID, "textures/screens/frostbite_indicator.png");

    @SubscribeEvent
    public static void registerHud(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.PLAYER_HEALTH, Identifier.fromNamespaceAndPath(ThermalShockReforged.MOD_ID, "frostbite_indicator"), (graphics, delta) -> {
            var player = Minecraft.getInstance().player;
            if (player == null || !player.hasEffect(StatusContent.FROSTBITE)) return;
            // 跟随生命条左边缘，避免改变界面缩放时图标偏移到屏幕中央。
            int x = Math.max(0, graphics.guiWidth() / 2 - 91 - 18);
            graphics.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, FROSTBITE_INDICATOR, x, graphics.guiHeight() - 43, 0, 0, 16, 16, 16, 16);
        });
    }

    private StatusClient() { }
    public static void registerParticles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(StatusContent.BLOOD_SPIRAL.get(), sprites -> new InfectionParticle.Provider(sprites, "bloodspiral"));
        event.registerSpriteSet(StatusContent.BLOOD_ATTACK.get(), sprites -> new InfectionParticle.Provider(sprites, "bloodattack"));
    }
    public static void register(RegisterClientExtensionsEvent event) {
        event.registerMobEffect(new IClientMobEffectExtensions() {
            @Override
            public boolean isVisibleInInventory(MobEffectInstance instance) { return false; }
            @Override
            public boolean isVisibleInGui(MobEffectInstance instance) { return false; }
        }, StatusContent.COOLDOWN, StatusContent.TREMORS, StatusContent.PARRYING, com.hp.thermalshockreforged.content.weapons.WeaponContent.SICKLE_WOUND, com.hp.thermalshockreforged.content.weapons.WeaponContent.LITEPRISM_BUILDUP);
        event.registerMobEffect(new IClientMobEffectExtensions() {
            @Override
            public boolean isVisibleInInventory(MobEffectInstance instance) { return false; }
        }, StatusContent.KNIGHTS_EDGE_CHARGE);
        event.registerMobEffect(new IClientMobEffectExtensions() {
            @Override
            public boolean isVisibleInGui(MobEffectInstance instance) { return false; }
        }, StatusContent.FROSTBITE);
    }
}
