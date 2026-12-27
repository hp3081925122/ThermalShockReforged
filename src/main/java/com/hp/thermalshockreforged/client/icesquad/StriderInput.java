package com.hp.thermalshockreforged.client.icesquad;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.entity.icesquad.IcidrostriderEntity;
import com.hp.thermalshockreforged.entity.icesquad.StriderFirePayload;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import com.hp.thermalshockreforged.backport.Packets;

@EventBusSubscriber(modid = ThermalShockReforged.MOD_ID, value = Dist.CLIENT)
public final class StriderInput {
    private static final KeyMapping FIRE = new KeyMapping("key.thermal_shock_reforged.icidrostrider_attack", 32, "key.categories.gameplay");
    private StriderInput() { }
    @SubscribeEvent public static void tick(ClientTickEvent event) {
        if (event.phase != net.minecraftforge.event.TickEvent.Phase.END) return;
        Minecraft client = Minecraft.getInstance();
        while (FIRE.consumeClick()) {
            if (client.screen == null && client.player != null && client.getConnection() != null && client.player.getVehicle() instanceof IcidrostriderEntity strider && strider.getControllingPassenger() == client.player) Packets.sendToServer(StriderFirePayload.INSTANCE);
        }
    }
    @EventBusSubscriber(modid = ThermalShockReforged.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
    public static final class Registration {
        @SubscribeEvent public static void register(RegisterKeyMappingsEvent event) { event.register(FIRE); }
    }
}
