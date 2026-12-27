package com.hp.thermalshockreforged.content.weapons;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.world.timing.ServerEndTickTask;
import com.hp.thermalshockreforged.world.timing.ServerEndTickTasks;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public final class MagneticCycleSoundEntity extends Entity implements ServerEndTickTask {
    @Override public net.minecraft.network.protocol.Packet<?> getAddEntityPacket() {
        return net.minecraftforge.network.NetworkHooks.getEntitySpawningPacket(this);
    }

    private int remaining = 5;
    private int phase;
    private boolean armed;
    public MagneticCycleSoundEntity(EntityType<? extends MagneticCycleSoundEntity> type, Level level) { super(type, level); noPhysics = true; setNoGravity(true); }
    public static void submit(ServerLevel level, double x, double y, double z) {
        var task = WeaponContent.MAGNETIC_CYCLE_SOUND.get().create(level);
        if (task == null) return;
        task.setPos(x, y, z); task.armed = true;
        if (!level.addFreshEntity(task)) ThermalShockReforged.LOGGER.warn("Unable to submit magnetic crossbow cycle sounds at {}", task.blockPosition());
    }
    @Override protected void defineSynchedData() { }
    @Override public boolean canChangeDimensions() { return false; }
    @Override public void onAddedToWorld() { super.onAddedToWorld(); if (armed && getLevel() instanceof ServerLevel server) ServerEndTickTasks.schedule(server, getUUID()); }
    @Override public void tick() {
        super.tick();
        if (getLevel() instanceof ServerLevel server) {
            if (!armed) discard();
            else ServerEndTickTasks.schedule(server, getUUID());
        }
    }
    @Override public void endTick(ServerLevel level) {
        if (!armed || isRemoved()) return;
        if (--remaining > 0) { ServerEndTickTasks.schedule(level, getUUID()); return; }
        float volume = phase == 0 ? .3F : phase == 1 ? .2F : .1F;
        float pitch = phase == 0 ? -1 : phase == 1 ? 1 : 2;
        phase++; remaining = 5;
        level.playSound(null, blockPosition(), SoundEvents.CROSSBOW_SHOOT, SoundSource.NEUTRAL, volume, pitch);
        if (phase == 3) { armed = false; discard(); }
        else ServerEndTickTasks.schedule(level, getUUID());
    }
    @Override protected void addAdditionalSaveData(CompoundTag tag) { tag.putInt("Remaining", remaining); tag.putInt("Phase", phase); tag.putBoolean("Armed", armed); }
    @Override protected void readAdditionalSaveData(CompoundTag tag) { remaining = net.minecraft.util.Mth.clamp(tag.getInt("Remaining"), 1, 5); phase = net.minecraft.util.Mth.clamp(tag.getInt("Phase"), 0, 3); armed = tag.getBoolean("Armed") && phase < 3; }
}
