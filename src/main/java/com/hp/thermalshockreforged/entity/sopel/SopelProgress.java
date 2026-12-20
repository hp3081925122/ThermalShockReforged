package com.hp.thermalshockreforged.entity.sopel;

import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import static com.hp.thermalshockreforged.entity.sopel.SopelEntityContent.*;

public final class SopelProgress extends SavedData {
    private static final SavedDataType<SopelProgress> FACTORY = new SavedDataType<>(id("sopel"), SopelProgress::new, CompoundTag.CODEC.xmap(SopelProgress::load, data -> data.save(new CompoundTag())));
    private boolean completed;

    private static SopelProgress load(CompoundTag tag) {
        var data = new SopelProgress();
        data.completed = tag.getBooleanOr("SopelKilled", false);
        return data;
    }

    private CompoundTag save(CompoundTag tag) {
        tag.putBoolean("SopelKilled", completed);
        return tag;
    }

    private static SopelProgress get(ServerLevel server) {
        return server.getServer().overworld().getDataStorage().computeIfAbsent(FACTORY);
    }
    public static boolean defeated(ServerLevel server) { return get(server).completed; }

    static void drop(ServerLevel server, Vec3 pos, String item) {
        var drop = new ItemEntity(server, pos.x, pos.y, pos.z, new ItemStack(BuiltInRegistries.ITEM.getValue(id(item))));
        drop.setDefaultPickUpDelay();
        server.addFreshEntity(drop);
    }

    static void drops(LivingDeathEvent event) {
        if (!(event.getEntity().level() instanceof ServerLevel server) || !defeated(server) || server.getRandom().nextInt(10) != 0) return;
        var biome = server.getBiome(event.getEntity().blockPosition());
        String item = biome.is(id("cobalt_heights")) ? "cryonic_energy" : biome.is(id("vermillion_woods")) ? "pyrogenic_energy"
                : biome.is(id("stardust_garden")) ? "resplendent_energy" : biome.is(id("graveyard")) ? "inexorable_energy" : null;
        if (item != null) drop(server, event.getEntity().position(), item);
    }

    public static void complete(HighDirectorSopelEntity body) {
        if (!(body.level() instanceof ServerLevel server) || !body.isAlive() || body.getType() != DOWNED.get()) return;
        var pos = body.position();
        var area = new AABB(pos, pos).inflate(16);
        server.sendParticles(SERVITOR_DESPAWN.get(), pos.x, pos.y, pos.z, 1, 0, 0, 0, 0);
        for (var other : server.getEntitiesOfClass(HighDirectorSopelEntity.class, area, e -> e.getType() == DOWNED.get())) other.discard();
        var advancement = server.getServer().getAdvancements().get(id("sopel_kill"));
        if (advancement != null) for (var player : server.getEntitiesOfClass(ServerPlayer.class, area)) {
            var progress = player.getAdvancements().getOrStartProgress(advancement);
            if (!progress.isDone()) for (String criterion : progress.getRemainingCriteria()) player.getAdvancements().award(advancement, criterion);
        }
        var players = server.getServer().getPlayerList();
        players.broadcastSystemMessage(Component.translatable("message.thermal_shock_reforged.sopel.defeated"), false);
        server.playSound(null, body.blockPosition(), SoundEvents.END_PORTAL_SPAWN, SoundSource.NEUTRAL, 1, -3);
        server.playSound(null, body.blockPosition(), BuiltInRegistries.SOUND_EVENT.getValue(id("thermalshockjingle")), SoundSource.NEUTRAL, 1, -3);
        if (!server.getGameRules().get(GameRules.ENTITY_DROPS)) return;
        drop(server, pos, "high_director_boss_box");
        var data = get(server);
        if (!data.completed) {
            data.completed = true;
            data.setDirty();
            drop(server, pos, "shatterstone");
            players.broadcastSystemMessage(Component.translatable("message.thermal_shock_reforged.sopel.energy"), false);
        }
    }
}
