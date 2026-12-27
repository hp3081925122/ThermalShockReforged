package com.hp.thermalshockreforged.world;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.world.level.Level;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerEvent;
import com.hp.thermalshockreforged.backport.Packets;

public record AltarProgressPayload(boolean unlocked) {
    private static volatile boolean clientUnlocked;
    public static boolean unlocked(Level level) { return level instanceof ServerLevel server ? WorldProgressData.get(server).altarUnlocked() : clientUnlocked; }
    public static void resetClient() { clientUnlocked = false; }
    public static void broadcast(ServerLevel level) {
        var payload = new AltarProgressPayload(WorldProgressData.get(level).altarUnlocked());
        for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) Packets.sendToPlayer(player, payload);
    }
    private static void send(PlayerEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) Packets.sendToPlayer(player, new AltarProgressPayload(WorldProgressData.get(player.getLevel()).altarUnlocked()));
    }
    private static void registerPayload(net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent event) {
        com.hp.thermalshockreforged.backport.Packets.register(0, AltarProgressPayload.class, net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT,
                (m, b) -> { b.writeBoolean(m.unlocked()); }, b -> new AltarProgressPayload(b.readBoolean()),
                (payload, context) -> clientUnlocked = payload.unlocked());
    }
    public static void register(IEventBus bus) {
        bus.addListener(AltarProgressPayload::registerPayload);
        MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent event) -> send(event));
        MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerRespawnEvent event) -> send(event));
        MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerChangedDimensionEvent event) -> send(event));
    }
}
