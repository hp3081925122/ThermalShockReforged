package com.hp.thermalshockreforged.entity.gravers;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class AssimilatorEntity extends GraverFamilyEntity {
    private boolean converted;
    private boolean converting;
    public AssimilatorEntity(EntityType<? extends AssimilatorEntity> type, Level level) { super(type, level, "infected_snobol", 3); }
    @Override public void awardKillScore(Entity victim, int score, DamageSource source) {
        super.awardKillScore(victim, score, source);
        if (!(victim instanceof GraverEntity) || !(getLevel() instanceof ServerLevel server) || !isAlive() || converted || converting || victim.getLevel() != getLevel()) return;
        converting = true;
        try {
            var replacement = GraverContent.ASSIMILATED.get().spawn(server, null, null, null, blockPosition(), MobSpawnType.MOB_SUMMONED, false, false);
            if (replacement != null && !replacement.isRemoved() && server.getEntity(replacement.getUUID()) == replacement) {
                converted = true;
                replacement.setDeltaMovement(Vec3.ZERO);
                discard();
            } else ThermalShockReforged.LOGGER.debug("Assimilator transformation rejected: source={}, victim={}", getUUID(), victim.getUUID());
        } finally { converting = false; }
    }
    @Override public void addAdditionalSaveData(CompoundTag tag) { super.addAdditionalSaveData(tag); tag.putBoolean("AssimilatorConverted", converted); }
    @Override public void readAdditionalSaveData(CompoundTag tag) { super.readAdditionalSaveData(tag); converted = tag.getBoolean("AssimilatorConverted"); }
}
