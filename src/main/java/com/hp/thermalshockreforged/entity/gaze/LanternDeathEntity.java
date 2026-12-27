package com.hp.thermalshockreforged.entity.gaze;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.world.timing.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.Vec3;

public final class LanternDeathEntity extends Entity implements ServerEndTickTask {
    @Override public net.minecraft.network.protocol.Packet<?> getAddEntityPacket() {
        return net.minecraftforge.network.NetworkHooks.getEntitySpawningPacket(this);
    }

    private int elapsed;
    private boolean armed;
    private double damageScale = 1;
    public LanternDeathEntity(EntityType<? extends LanternDeathEntity> type, Level level) { super(type, level); noPhysics = true; }
    static void submit(ServerLevel level, Vec3 position, double attackDamage) {
        var task = GazeContent.LANTERN_DEATH.get().create(level);
        if (task == null) return;
        task.setPos(position);
        task.armed = true;
        task.damageScale = Double.isFinite(attackDamage) ? net.minecraft.util.Mth.clamp(attackDamage / 3, 0, 1000000) : 0;
        if (level.addFreshEntity(task) && level.getEntity(task.getUUID()) == task) task.pulse(level);
        else ThermalShockReforged.LOGGER.debug("Lanternbearer death task submission rejected at {}", position);
    }
    private void pulse(ServerLevel level) {
        level.sendParticles(ParticleTypes.EXPLOSION, getX(), getY(), getZ(), 1, .5, .5, .5, 0);
        level.playSound(null, new BlockPos(position()), Registry.SOUND_EVENT.get(new ResourceLocation(ThermalShockReforged.MOD_ID, "mob_death_explode")), SoundSource.HOSTILE, 1, 3);
    }
    @Override protected void defineSynchedData() { }
    @Override public void onAddedToWorld() { super.onAddedToWorld(); if (armed && getLevel() instanceof ServerLevel server) ServerEndTickTasks.schedule(server, getUUID()); }
    @Override public void tick() { super.tick(); if (getLevel() instanceof ServerLevel server) { if (armed) ServerEndTickTasks.schedule(server, getUUID()); else discard(); } }
    @Override public void endTick(ServerLevel level) {
        if (!armed || isRemoved()) return;
        var anchor = blockPosition();
        if (elapsed >= 23 && !level.hasChunksAt(anchor.getX() - 8, anchor.getZ() - 8, anchor.getX() + 8, anchor.getZ() + 8)) { ServerEndTickTasks.schedule(level, getUUID()); return; }
        elapsed++;
        if (elapsed <= 16 && elapsed % 4 == 0) pulse(level);
        if (elapsed < 24) { ServerEndTickTasks.schedule(level, getUUID()); return; }
        armed = false;
        var origin = position();
        discard();
        var calculator = new com.hp.thermalshockreforged.backport.Blast() {
            @Override public float getEntityDamageAmount(float originalDamage, Entity target) {

                return (float)(originalDamage * damageScale);
            }
            @Override public float getKnockbackMultiplier(Entity target) { return target instanceof LivingEntity living ? (float)(1 - living.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE)) : 1; }
        };
        level.explode(null, null, calculator, origin.x, origin.y, origin.z, 3, false, com.hp.thermalshockreforged.backport.Blast.interaction(level));
        level.sendParticles(ParticleTypes.FLAME, origin.x, origin.y, origin.z, 25, 1, 1, 1, 1);
    }
    @Override protected void addAdditionalSaveData(CompoundTag tag) { tag.putInt("Elapsed", elapsed); tag.putBoolean("Armed", armed); tag.putDouble("DamageScale", damageScale); }
    @Override protected void readAdditionalSaveData(CompoundTag tag) { elapsed = net.minecraft.util.Mth.clamp(tag.getInt("Elapsed"), 0, 24); armed = tag.getBoolean("Armed"); double saved = tag.getDouble("DamageScale"); damageScale = Double.isFinite(saved) ? net.minecraft.util.Mth.clamp(saved, 0, 1000000) : 0; }
}
