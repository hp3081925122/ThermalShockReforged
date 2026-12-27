package com.hp.thermalshockreforged.entity.icesquad;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public record StriderFirePayload() {
    public static final StriderFirePayload INSTANCE = new StriderFirePayload();
    public static void register(net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent event) {
        com.hp.thermalshockreforged.backport.Packets.register(7, StriderFirePayload.class, net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER,
                (m, b) -> {  }, b -> StriderFirePayload.INSTANCE,
                (payload, context) -> {
            var player = context;
            if (player.getVehicle() instanceof IcidrostriderEntity strider) strider.requestFire(player);
        });
    }
}
