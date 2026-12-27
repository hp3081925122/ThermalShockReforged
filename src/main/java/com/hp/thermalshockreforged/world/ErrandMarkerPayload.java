package com.hp.thermalshockreforged.world;

import com.hp.thermalshockreforged.ThermalShockReforged;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.AdvancementEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import com.hp.thermalshockreforged.backport.Packets;

public record ErrandMarkerPayload(int done) {
    public static final int CONCIERGE = 0;
    public static final int SHUTTERBUG = 1;
    public static final int ICEBREAKER = 2;
    public static final int ALLIANCE = 3;
    public static final int LAUT = 4;
    private static final List<String> FINALS = List.of("blasphemy_4", "leaf_it_to_me_3", "icebreaker_2", "uneasy_alliance_1", "babies_or_pets");
    private static volatile int clientDone;

    public static boolean pending(int errand) { return (clientDone & 1 << errand) == 0; }

    public static void resetClient() { clientDone = 0; }

    private static void send(ServerPlayer player) {
        int done = 0;
        for (int index = 0; index < FINALS.size(); index++) {
            var advancement = player.server.getAdvancements().getAdvancement(new ResourceLocation(ThermalShockReforged.MOD_ID, FINALS.get(index)));
            if (advancement != null && player.getAdvancements().getOrStartProgress(advancement).isDone()) done |= 1 << index;
        }
        Packets.sendToPlayer(player, new ErrandMarkerPayload(done));
        ThermalShockReforged.LOGGER.debug("Errand markers synced: player={}, done={}", player.getUUID(), Integer.toBinaryString(done));
    }

    private static void progress(AdvancementEvent.AdvancementProgressEvent event) {
        var id = event.getAdvancement().getId();
        if (event.getEntity() instanceof ServerPlayer player && id.getNamespace().equals(ThermalShockReforged.MOD_ID) && FINALS.contains(id.getPath())) send(player);
    }

    private static void registerPayload(net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent event) {
        com.hp.thermalshockreforged.backport.Packets.register(2, ErrandMarkerPayload.class, net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT,
                (m, b) -> { b.writeVarInt(m.done()); }, b -> new ErrandMarkerPayload(b.readVarInt()),
                (payload, context) -> clientDone = payload.done());
    }

    public static void register(IEventBus bus) {
        bus.addListener(ErrandMarkerPayload::registerPayload);
        MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent event) -> { if (event.getEntity() instanceof ServerPlayer player) send(player); });
        MinecraftForge.EVENT_BUS.addListener(ErrandMarkerPayload::progress);
    }
}
