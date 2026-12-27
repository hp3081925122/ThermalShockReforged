package com.hp.thermalshockreforged.backport;

import com.hp.thermalshockreforged.ThermalShockReforged;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class Packets {
    private static final String VERSION = "1";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(ThermalShockReforged.MOD_ID, "main"), () -> VERSION, VERSION::equals, VERSION::equals);

    public static <T> void register(int id, Class<T> type, NetworkDirection direction, BiConsumer<T, FriendlyByteBuf> encode,
                                    Function<FriendlyByteBuf, T> decode, BiConsumer<T, ServerPlayer> handler) {
        CHANNEL.messageBuilder(type, id, direction).encoder(encode).decoder(decode)
                .consumerMainThread((message, context) -> {
                    ServerPlayer sender = context.get().getSender();
                    if (direction == NetworkDirection.PLAY_TO_CLIENT || sender != null) handler.accept(message, sender);
                }).add();
    }

    public static void sendToServer(Object message) { CHANNEL.sendToServer(message); }
    public static void sendToPlayer(ServerPlayer player, Object message) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), message);
    }
    public static void sendToPlayersTrackingEntityAndSelf(Entity entity, Object message) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> entity), message);
    }
}
