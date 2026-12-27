package com.hp.thermalshockreforged.content.remaininggui;

import net.minecraft.network.FriendlyByteBuf;

public record VaultCodePayload(int containerId, String code) {
    public static void register(net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent event) {
        com.hp.thermalshockreforged.backport.Packets.register(6, VaultCodePayload.class, net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER,
                (m, b) -> { b.writeVarInt(m.containerId()); b.writeUtf(m.code(), 64); }, b -> new VaultCodePayload(b.readVarInt(), b.readUtf(64)),
                (payload, context) -> {
            var player = context;
            if (player.containerMenu instanceof RemainingGuiMenu menu && menu.containerId == payload.containerId()) menu.submitVaultCode(player, payload.code());
        });
    }
}
