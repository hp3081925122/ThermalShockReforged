package com.hp.thermalshockreforged.content.weapons;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.ModDamageTypes;
import com.hp.thermalshockreforged.content.status.StatusContent;
import com.hp.thermalshockreforged.entity.cavebloomer.CavebloomerContent;
import com.hp.thermalshockreforged.world.timing.ServerEndTickTask;
import com.hp.thermalshockreforged.world.timing.ServerEndTickTasks;
import java.util.Comparator;
import java.util.UUID;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public final class BladeImpactEntity extends Entity implements ServerEndTickTask {
    @Override public net.minecraft.network.protocol.Packet<?> getAddEntityPacket() {
        return net.minecraftforge.network.NetworkHooks.getEntitySpawningPacket(this);
    }

    private int remaining = 5;
    private UUID owner;
    private UUID victim;
    private boolean shock;
    private boolean armed;
    public BladeImpactEntity(EntityType<? extends BladeImpactEntity> type, Level level) { super(type, level); noPhysics = true; setNoGravity(true); }
    public static void submit(ServerLevel level, LivingEntity victim, LivingEntity attacker, boolean shock) {
        var task = WeaponContent.BLADE_IMPACT.get().create(level);
        if (task == null) return;
        task.owner = attacker.getUUID(); task.victim = victim.getUUID(); task.shock = shock; task.armed = true;
        task.setPos(victim.getX(), victim.getY(), victim.getZ());
        if (!level.addFreshEntity(task)) ThermalShockReforged.LOGGER.warn("Unable to submit delayed blade impact: victim={}, owner={}", task.victim, task.owner);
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
        armed = false; discard();
        if (shock) {
            if (level.getEntity(victim) instanceof LivingEntity target) target.addEffect(new MobEffectInstance(StatusContent.ELECTRIFIED.get(), 240, 1, false, false));
            level.playSound(null, blockPosition(), Registry.SOUND_EVENT.get(new ResourceLocation(ThermalShockReforged.MOD_ID, "sparkexplode")), SoundSource.NEUTRAL, .6F, 3);
            level.sendParticles(WeaponContent.BLUE_PLUS_BLAST.get(), getX(), getY(), getZ(), 1, .1, .1, .1, 0);
        } else {
            level.playSound(null, blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1, 1);
            level.sendParticles(CavebloomerContent.RED_EXPLODE.get(), getX(), getY(), getZ(), 5, 1, 1, 1, 0);
            var source = com.hp.thermalshockreforged.content.ModDamageTypes.source(ModDamageTypes.THERM_IFRAME_BYPASS, level.getEntity(owner));
            var nearby = level.getEntitiesOfClass(Entity.class, new AABB(position(), position()).inflate(3), other -> !other.getUUID().equals(owner) && other != this && !(other instanceof ItemEntity) && !(other instanceof net.minecraft.world.entity.ExperienceOrb) && !(other instanceof TamableAnimal pet && pet.isTame()));
            nearby.sort(Comparator.comparingDouble(other -> other.distanceToSqr(position())));
            for (var target : nearby) target.hurt(source, 10);
        }
        ThermalShockReforged.LOGGER.debug("Delayed blade impact resolved: shock={}, victim={}, owner={}, position={}", shock, victim, owner, position());
    }
    @Override protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("BladeRemaining", remaining); tag.putBoolean("BladeShock", shock); tag.putBoolean("BladeArmed", armed);
        if (owner != null) tag.putUUID("BladeOwner", owner);
        if (victim != null) tag.putUUID("BladeVictim", victim);
    }
    @Override protected void readAdditionalSaveData(CompoundTag tag) {
        remaining = net.minecraft.util.Mth.clamp(tag.getInt("BladeRemaining"), 1, 5); shock = tag.getBoolean("BladeShock");
        owner = tag.hasUUID("BladeOwner") ? tag.getUUID("BladeOwner") : null; victim = tag.hasUUID("BladeVictim") ? tag.getUUID("BladeVictim") : null;
        armed = tag.getBoolean("BladeArmed") && owner != null && victim != null;
        noPhysics = true; setNoGravity(true);
    }
}
