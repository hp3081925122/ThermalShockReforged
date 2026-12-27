package com.hp.thermalshockreforged.client.status;

import com.hp.thermalshockreforged.content.status.StatusContent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraftforge.client.extensions.common.IClientMobEffectExtensions;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;

@EventBusSubscriber(modid = ThermalShockReforged.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class StatusClient {
    private static final ResourceLocation FROSTBITE_INDICATOR = new ResourceLocation(ThermalShockReforged.MOD_ID, "textures/screens/frostbite_indicator.png");

    @SubscribeEvent
    public static void registerHud(RegisterGuiOverlaysEvent event) {
        event.registerAbove(VanillaGuiOverlay.PLAYER_HEALTH.id(), "frostbite_indicator", (gui, graphics, delta, width, height) -> {
            var player = Minecraft.getInstance().player;
            if (player == null || !player.hasEffect(StatusContent.FROSTBITE.get())) return;
            // 跟随生命条左边缘，避免改变界面缩放时图标偏移到屏幕中央。
            int x = Math.max(0, width / 2 - 91 - 18);
            com.hp.thermalshockreforged.client.LegacyGui.blit(graphics, FROSTBITE_INDICATOR, x, height - 43, 0, 0, 16, 16, 16, 16);
        });
    }

    private StatusClient() { }
    public static void registerParticles(RegisterParticleProvidersEvent event) {
        event.register(StatusContent.BLOOD_SPIRAL.get(), sprites -> new InfectionParticle.Provider(sprites, "bloodspiral"));
        event.register(StatusContent.BLOOD_ATTACK.get(), sprites -> new InfectionParticle.Provider(sprites, "bloodattack"));
    }
    public static void register(com.hp.thermalshockreforged.client.ClientBindings event) {
        event.registerMobEffect(new IClientMobEffectExtensions() {
            @Override
            public boolean isVisibleInInventory(MobEffectInstance instance) { return false; }
            @Override
            public boolean isVisibleInGui(MobEffectInstance instance) { return false; }
        }, StatusContent.COOLDOWN.get(), StatusContent.TREMORS.get(), StatusContent.PARRYING.get(), com.hp.thermalshockreforged.content.weapons.WeaponContent.SICKLE_WOUND.get(), com.hp.thermalshockreforged.content.weapons.WeaponContent.LITEPRISM_BUILDUP.get());
        event.registerMobEffect(new IClientMobEffectExtensions() {
            @Override
            public boolean isVisibleInInventory(MobEffectInstance instance) { return false; }
        }, StatusContent.KNIGHTS_EDGE_CHARGE.get());
        event.registerMobEffect(new IClientMobEffectExtensions() {
            @Override
            public boolean isVisibleInGui(MobEffectInstance instance) { return false; }
        }, StatusContent.FROSTBITE.get());
    }
}
