package com.hp.thermalshockreforged.animation;

import com.hp.thermalshockreforged.backport.Packets;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.Registry;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraftforge.network.NetworkDirection;
import software.bernie.geckolib3.core.IAnimatable;

public record AnimationSync(int entity, UUID uuid, int item, int instance, String controller, String clip) {
    private static final Set<GeoItem> ITEMS = Collections.newSetFromMap(new IdentityHashMap<>());

    public static void registerItem(GeoItem item) { ITEMS.add(item); }

    public static void register() {
        Packets.register(8, AnimationSync.class, NetworkDirection.PLAY_TO_CLIENT,
                (m, b) -> {
                    b.writeVarInt(m.entity);
                    b.writeUUID(m.uuid);
                    b.writeVarInt(m.item);
                    b.writeVarInt(m.instance);
                    b.writeUtf(m.controller);
                    b.writeUtf(m.clip);
                }, b -> new AnimationSync(b.readVarInt(), b.readUUID(), b.readVarInt(), b.readVarInt(), b.readUtf(), b.readUtf()),
                (message, sender) -> Client.receive(message));
    }

    public static void trigger(Entity actor, IAnimatable target, int id, String controller, String clip) {
        int itemId = target instanceof Item item ? Registry.ITEM.getId(item) : -1;
        AnimationSync message = new AnimationSync(actor.getId(), actor.getUUID(), itemId, id, controller, clip);
        if (actor.getLevel().isClientSide) message.play(target);
        else Packets.sendToPlayersTrackingEntityAndSelf(actor, message);
    }

    private void play(IAnimatable target) {
        var manager = target.getFactory().getOrCreateAnimationData(instance);
        var animation = manager.getAnimationControllers().get(controller);
        if (animation instanceof ClipController<?> value) {
            if (clip.startsWith("!")) value.stopClip(clip.substring(1));
            else value.tryTriggerAnimation(clip);
        }
    }

    private static final class Client {
        private static void receive(AnimationSync message) {
            var level = net.minecraft.client.Minecraft.getInstance().level;
            if (level == null) return;
            Entity owner = level.getEntity(message.entity);
            if (owner == null || !owner.getUUID().equals(message.uuid)) return;
            if (message.item < 0 && owner instanceof GeoEntity actor) message.play(actor);
            else if (message.item >= 0 && Registry.ITEM.byId(message.item) instanceof GeoItem item && ITEMS.contains(item)) message.play(item);
        }
    }
}
