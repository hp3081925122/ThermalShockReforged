package com.hp.thermalshockreforged.client.status.aura;

import com.hp.thermalshockreforged.content.status.aura.AuraContent;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.client.extensions.common.*;

public final class AuraClient {
    private AuraClient() { }
    public static void particles(RegisterParticleProvidersEvent event) { event.register(AuraContent.BLOOMER_AURA.get(), BloomerAuraParticle.Provider::new); }
    public static void extensions(com.hp.thermalshockreforged.client.ClientBindings event) {
        event.registerMobEffect(new IClientMobEffectExtensions() {
            @Override
            public boolean isVisibleInInventory(MobEffectInstance instance) { return false; }
            @Override
            public boolean isVisibleInGui(MobEffectInstance instance) { return false; }
            @Override
            public boolean renderInventoryText(MobEffectInstance instance, EffectRenderingInventoryScreen<?> screen, PoseStack graphics, int x, int y, int blitOffset) { return false; }
        }, AuraContent.DAMAGING_AURA.get());
    }
}
