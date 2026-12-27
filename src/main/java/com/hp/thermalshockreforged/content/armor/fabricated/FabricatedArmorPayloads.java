package com.hp.thermalshockreforged.content.armor.fabricated;

import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.network.FriendlyByteBuf;

public final class FabricatedArmorPayloads {
    public static Consumer<Visual> clientVisuals;

    public record Launch() {
        public static final Launch INSTANCE = new Launch();
    }

    public record Jump() {
        public static final Jump INSTANCE = new Jump();
    }

    public record Visual(int entityId, UUID uuid, int color, boolean active) {
    }

    public static void register(net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent event) {
        com.hp.thermalshockreforged.backport.Packets.register(3, Launch.class, net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER,
                (m, b) -> {  }, b -> Launch.INSTANCE,
                (payload, context) -> FabricatedArmorEvents.launch(context));
        com.hp.thermalshockreforged.backport.Packets.register(4, Jump.class, net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER,
                (m, b) -> {  }, b -> Jump.INSTANCE,
                (payload, context) -> FabricatedArmorEvents.jump(context));
        com.hp.thermalshockreforged.backport.Packets.register(5, Visual.class, net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT,
                (m, b) -> { b.writeVarInt(m.entityId()); b.writeUUID(m.uuid()); b.writeInt(m.color()); b.writeBoolean(m.active()); }, b -> new Visual(b.readVarInt(), b.readUUID(), b.readInt(), b.readBoolean()),
                (payload, context) -> { if (clientVisuals != null) clientVisuals.accept(payload); });
    }
}
