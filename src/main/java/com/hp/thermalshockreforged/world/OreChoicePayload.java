package com.hp.thermalshockreforged.world;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerEvent;
import com.hp.thermalshockreforged.backport.Packets;

public record OreChoicePayload(int tier1, int tier2) {
    private static volatile int clientTier1;
    private static volatile int clientTier2;
    public static int tier1(Level level) {
        if (level instanceof ServerLevel server) return WorldProgressData.get(server).oreTier1();
        return clientTier1;
    }
    public static int tier2(Level level) {
        if (level instanceof ServerLevel server) return WorldProgressData.get(server).oreTier2();
        return clientTier2;
    }
    public static void resetClient() {
        clientTier1 = 0;
        clientTier2 = 0;
    }
    private static OreChoicePayload of(ServerLevel level) {
        var data = WorldProgressData.get(level);
        return new OreChoicePayload(data.oreTier1(), data.oreTier2());
    }
    public static void broadcast(ServerLevel level) {
        var payload = of(level);
        for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) Packets.sendToPlayer(player, payload);
    }
    private static void send(PlayerEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) Packets.sendToPlayer(player, of(player.getLevel()));
    }
    private static void registerPayload(net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent event) {
        com.hp.thermalshockreforged.backport.Packets.register(1, OreChoicePayload.class, net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT,
                (m, b) -> { b.writeVarInt(m.tier1()).writeVarInt(m.tier2()); }, b -> new OreChoicePayload(b.readVarInt(), b.readVarInt()),
                (payload, context) -> {
            clientTier1 = payload.tier1();
            clientTier2 = payload.tier2();
            ThermalShockReforged.LOGGER.debug("Ore choices synchronized: tier1={}, tier2={}", payload.tier1(), payload.tier2());
        });
    }
    public static void register(IEventBus bus) {
        bus.addListener(OreChoicePayload::registerPayload);
        MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent event) -> send(event));
    }
}
