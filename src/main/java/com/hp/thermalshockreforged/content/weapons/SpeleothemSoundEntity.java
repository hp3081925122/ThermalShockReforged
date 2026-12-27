package com.hp.thermalshockreforged.content.weapons;

import com.hp.thermalshockreforged.world.timing.ServerEndTickTask;
import com.hp.thermalshockreforged.world.timing.ServerEndTickTasks;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public final class SpeleothemSoundEntity extends Entity implements ServerEndTickTask {
    @Override public net.minecraft.network.protocol.Packet<?> getAddEntityPacket() {
        return net.minecraftforge.network.NetworkHooks.getEntitySpawningPacket(this);
    }

    private int remaining = 35;
    private int firstRemaining = 3;
    private boolean armed;
    private boolean single;
    private java.util.UUID wielder;
    private float singleVolume = .7F;
    private float singlePitch = 3;
    public SpeleothemSoundEntity(EntityType<? extends SpeleothemSoundEntity> type, Level level) { super(type, level); noPhysics = true; setNoGravity(true); }
    public static void submit(ServerLevel level, double x, double y, double z, int first, int last) {
        var task = WeaponContent.SPELEOTHEM_SOUND.get().create(level);
        if (task == null) return;
        task.setPos(x, y, z); task.remaining = last; task.firstRemaining = last - first; task.armed = true; level.addFreshEntity(task);
    }
    public static void follow(ServerLevel level, Entity owner, int first, int last) {
        var task = WeaponContent.SPELEOTHEM_SOUND.get().create(level);
        if (task == null) return;
        task.setPos(owner.position());
        task.wielder = owner.getUUID();
        task.remaining = last;
        task.firstRemaining = last - first;
        task.armed = true;
        level.addFreshEntity(task);
    }
    public static void submitSingle(ServerLevel level, double x, double y, double z, int delay, float volume, float pitch) {
        var task = WeaponContent.SPELEOTHEM_SOUND.get().create(level);
        if (task == null) return;
        task.setPos(x, y, z); task.remaining = delay; task.single = true; task.singleVolume = volume; task.singlePitch = pitch; task.armed = true; level.addFreshEntity(task);
    }
    @Override public void onAddedToWorld() { super.onAddedToWorld(); if (armed && getLevel() instanceof ServerLevel server) ServerEndTickTasks.schedule(server, getUUID()); }
    @Override public boolean canChangeDimensions() { return false; }
    @Override public void tick() { super.tick(); if (getLevel() instanceof ServerLevel server) { if (armed) ServerEndTickTasks.schedule(server, getUUID()); else discard(); } }
    @Override public void endTick(ServerLevel level) {
        if (!armed || isRemoved()) return;
        remaining--;
        if (single) {
            if (remaining <= 0) { armed = false; level.playSound(null, blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.NEUTRAL, singleVolume, singlePitch); discard(); }
            else ServerEndTickTasks.schedule(level, getUUID());
            return;
        }
        var owner = wielder == null ? null : level.getEntity(wielder);
        var origin = owner == null ? blockPosition() : owner.blockPosition();
        if (remaining == firstRemaining) level.playSound(null, origin, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.NEUTRAL, .4F, 3);
        if (remaining == 0) { level.playSound(null, origin, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.NEUTRAL, .4F, 1); armed = false; discard(); }
        else ServerEndTickTasks.schedule(level, getUUID());
    }
    @Override protected void defineSynchedData() { }
    @Override protected void addAdditionalSaveData(CompoundTag tag) {
        if (wielder != null) tag.putUUID("SpearSoundWielder", wielder);
        tag.putInt("SpearSoundRemaining", remaining); tag.putInt("SpearSoundFirst", firstRemaining); tag.putBoolean("SpearSoundArmed", armed); tag.putBoolean("SpearSoundSingle", single); tag.putFloat("SpearSoundVolume", singleVolume); tag.putFloat("SpearSoundPitch", singlePitch); }
    @Override protected void readAdditionalSaveData(CompoundTag tag) {
        wielder = tag.hasUUID("SpearSoundWielder") ? tag.getUUID("SpearSoundWielder") : null;
        remaining = net.minecraft.util.Mth.clamp(tag.getInt("SpearSoundRemaining"), 1, 55); firstRemaining = net.minecraft.util.Mth.clamp(tag.getInt("SpearSoundFirst"), 1, 29); armed = tag.getBoolean("SpearSoundArmed"); single = tag.getBoolean("SpearSoundSingle");
        singleVolume = Float.isFinite(tag.getFloat("SpearSoundVolume")) ? net.minecraft.util.Mth.clamp(tag.getFloat("SpearSoundVolume"), 0, 1) : .7F;
        singlePitch = Float.isFinite(tag.getFloat("SpearSoundPitch")) ? net.minecraft.util.Mth.clamp(tag.getFloat("SpearSoundPitch"), 0, 4) : 3;
    }
}
