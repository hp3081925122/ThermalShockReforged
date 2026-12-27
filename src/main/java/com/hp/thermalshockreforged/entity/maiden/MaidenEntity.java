package com.hp.thermalshockreforged.entity.maiden;
import com.hp.thermalshockreforged.backport.AttackGoal;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.status.StatusContent;
import com.hp.thermalshockreforged.entity.base.AnimatedMonsterEntity;
import com.hp.thermalshockreforged.entity.attack.BossDeathEffectEntity;
import com.hp.thermalshockreforged.entity.mangler.ManglerContent;
import java.util.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public final class MaidenEntity extends AnimatedMonsterEntity {
    private static final java.util.UUID MOVEMENT_LOCK = java.util.UUID.nameUUIDFromBytes(MaidenContent.id("maiden_movement_lock").toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
    private int cooldown;
    private int movementLock;
    private boolean submitting;
    private boolean deathVisual;
    private boolean configured;
    private boolean loaded;
    private UUID activeTask;
    public MaidenEntity(EntityType<? extends MaidenEntity> type, Level level) { super(type, level, "maiden", 50); }
    public static AttributeSupplier.Builder createAttributes() { return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 50).add(Attributes.ARMOR, 6).add(Attributes.ATTACK_DAMAGE, 10).add(Attributes.MOVEMENT_SPEED, .3).add(Attributes.FOLLOW_RANGE, 16).add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.ATTACK_KNOCKBACK, 1).add(net.minecraftforge.common.ForgeMod.STEP_HEIGHT_ADDITION.get(), (1) - 0.6F); }
    @Override protected void registerGoals() {
        goalSelector.addGoal(1, new AttackGoal(this, 1.2, false) { @Override protected boolean canPerformAttack(LivingEntity target) { return isTimeToAttack() && isWithinMeleeAttackRange(target); } }); targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false, true)); goalSelector.addGoal(3, new RandomStrollGoal(this, 1)); targetSelector.addGoal(4, new HurtByTargetGoal(this)); goalSelector.addGoal(5, new FloatGoal(this));
    }
    @Override public boolean isWithinMeleeAttackRange(LivingEntity target) { return distanceToSqr(target) <= 256; }
    public boolean canBeginAttack() { return cooldown <= 0 && !submitting && isAlive(); }
    @Override public boolean doHurtTarget(Entity target) { if (target instanceof LivingEntity living) beginAttack(living); return false; }
    public void beginAttack(LivingEntity victim) {
        if (!(getLevel() instanceof ServerLevel server) || !canBeginAttack() || victim == this || !victim.isAlive() || victim.getLevel() != getLevel()) return;
        applyConfiguration(); boolean single = random.nextDouble() < MaidenConfig.SINGLE_CHANCE.get(); MaidenVolleyEntity task;
        submitting = true; try { task = MaidenVolleyEntity.submit(server, this, victim, single); } finally { submitting = false; }
        if (task == null) { ThermalShockReforged.LOGGER.debug("Maiden volley insertion failed: caster={}, target={}", getUUID(), victim.getUUID()); return; }
        activeTask = task.getUUID(); cooldown = MaidenConfig.COOLDOWN.get(); movementLock = single ? 44 : 56; synchronizeMovementLock(); getNavigation().stop(); triggerProcedure(single ? "attack1" : "attack2");
        ThermalShockReforged.LOGGER.debug("Maiden volley committed: caster={}, target={}, single={}", getUUID(), victim.getUUID(), single);
    }
    private void synchronizeMovementLock() { var speed = getAttribute(Attributes.MOVEMENT_SPEED); if (movementLock > 0) { if ((speed.getModifier(MOVEMENT_LOCK) == null)) speed.addTransientModifier(new AttributeModifier(MOVEMENT_LOCK, "thermal_shock_reforged:movement_lock", -1, AttributeModifier.Operation.MULTIPLY_TOTAL)); } else speed.removeModifier(MOVEMENT_LOCK); }
    private void applyConfiguration() {
        if (configured || getLevel().isClientSide || !MaidenConfig.SPEC.isLoaded()) return; float health = getHealth(); boolean wasFull = health >= getMaxHealth() - 1.0E-3F;
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(MaidenConfig.HEALTH.get()); getAttribute(Attributes.ARMOR).setBaseValue(MaidenConfig.ARMOR.get()); getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(MaidenConfig.DAMAGE.get()); getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(MaidenConfig.SPEED.get()); getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(MaidenConfig.RESISTANCE.get()); setHealth(!loaded || wasFull ? getMaxHealth() : Math.min(health, getMaxHealth())); configured = true;
    }
    @Override public void onAddedToWorld() { super.onAddedToWorld(); applyConfiguration(); if (!getLevel().isClientSide) synchronizeMovementLock(); }
    @Override public void tick() { if (!getLevel().isClientSide) { applyConfiguration(); if (cooldown > 0) cooldown--; if (movementLock > 0) movementLock--; synchronizeMovementLock(); } super.tick(); }
    @Override public void baseTick() {
        super.baseTick();
        if (hasEffect(StatusContent.STUNNED.get())) {
            if (getLevel() instanceof ServerLevel server) server.sendParticles(ParticleTypes.ENCHANTED_HIT, getX(), getY() + 3.5, getZ(), 1, .001, .001, .001, 0);
            if (getLevel().isClientSide) getLevel().playLocalSound(getX(), getY(), getZ(), SoundEvents.DISPENSER_FAIL, SoundSource.NEUTRAL, .2F, 5, false); else getLevel().playSound(null, blockPosition(), SoundEvents.DISPENSER_FAIL, SoundSource.NEUTRAL, .2F, 5);
        }
    }
    @Override public boolean hurt(DamageSource source, float amount) { return !("inFire".equals(source.getMsgId()) || "fall".equals(source.getMsgId()) || "cactus".equals(source.getMsgId()) || "drown".equals(source.getMsgId()) || "explosion".equals(source.getMsgId())) && super.hurt(source, amount); }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.IRON_GOLEM_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.IRON_GOLEM_DEATH; }
    @Override public void die(DamageSource source) { super.die(source); if (dead && !deathVisual && getLevel() instanceof ServerLevel server) { deathVisual = true; BossDeathEffectEntity.submit(server, ManglerContent.HERALD_DEATH_EFFECT.get(), position(), getEyeHeight()); } }
    @Override public void remove(RemovalReason reason) { if (activeTask != null && getLevel() instanceof ServerLevel server && server.getEntity(activeTask) instanceof MaidenVolleyEntity task) task.captureCaster(this); super.remove(reason); }
    @Override protected int deathDuration() { return 60; }
    @Override protected List<String> procedureAnimations() { return List.of("attack1", "attack2"); }
    @Override public void addAdditionalSaveData(CompoundTag tag) { super.addAdditionalSaveData(tag); tag.putBoolean("AttributesConfigured", configured); tag.putInt("MaidenCooldown", cooldown); tag.putInt("MaidenMovementLock", movementLock); tag.putBoolean("MaidenDeathVisual", deathVisual); if (activeTask != null) tag.putUUID("MaidenActiveTask", activeTask); }
    @Override public void readAdditionalSaveData(CompoundTag tag) { loaded = true; super.readAdditionalSaveData(tag); configured = tag.getBoolean("AttributesConfigured"); applyConfiguration(); cooldown = net.minecraft.util.Mth.clamp(tag.getInt("MaidenCooldown"), 0, 72000); movementLock = net.minecraft.util.Mth.clamp(tag.getInt("MaidenMovementLock"), 0, 56); deathVisual = tag.getBoolean("MaidenDeathVisual"); activeTask = tag.hasUUID("MaidenActiveTask") ? tag.getUUID("MaidenActiveTask") : null; }
}
