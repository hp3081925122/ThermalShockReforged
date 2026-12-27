package com.hp.thermalshockreforged.entity.huntress;
import com.hp.thermalshockreforged.backport.AttackGoal;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.entity.base.AnimatedMonsterEntity;
import java.util.List;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public final class HuntressBossEntity extends AnimatedMonsterEntity {
    private static final java.util.UUID MOVEMENT_LOCK = java.util.UUID.nameUUIDFromBytes(HuntressContent.id("huntress_movement_lock").toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
    private final ServerBossEvent bossInfo = new ServerBossEvent(getDisplayName(), BossEvent.BossBarColor.PINK, BossEvent.BossBarOverlay.PROGRESS);
    private int cooldown;
    private int movementLock;
    private int gravityFailsafe;
    private boolean attributesApplied;
    private boolean loaded;
    private boolean submitting;
    private UUID activeTask;
    public HuntressBossEntity(EntityType<? extends HuntressBossEntity> type, Level level) { super(type, level, "huntress", 700); }
    public static AttributeSupplier.Builder createAttributes() { return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 300).add(Attributes.ARMOR, 8).add(Attributes.ATTACK_DAMAGE, 8).add(Attributes.MOVEMENT_SPEED, .35).add(Attributes.FOLLOW_RANGE, 32).add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.ATTACK_KNOCKBACK, 1).add(net.minecraftforge.common.ForgeMod.STEP_HEIGHT_ADDITION.get(), (.6) - 0.6F); }
    @Override protected void registerGoals() {
        goalSelector.addGoal(1, new AttackGoal(this, 1.75, false) { @Override protected boolean canPerformAttack(LivingEntity target) { return isTimeToAttack() && isWithinMeleeAttackRange(target); } });
        targetSelector.addGoal(2, new HurtByTargetGoal(this)); goalSelector.addGoal(3, new RandomLookAroundGoal(this)); targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Player.class, false, false));
    }
    @Override public boolean isWithinMeleeAttackRange(LivingEntity target) { return distanceToSqr(target) <= 81; }
    @Override public boolean doHurtTarget(Entity target) { if (target instanceof LivingEntity living) beginAttack(living); return false; }
    public void beginAttack(LivingEntity victim) {
        if (!(getLevel() instanceof ServerLevel server) || !isAlive() || cooldown > 0 || submitting || victim == this || !victim.isAlive() || victim.getLevel() != getLevel()) return;
        applyConfiguration();
        if (distanceTo(victim) <= 3) {
            cooldown = HuntressConfig.ROLLBACK_COOLDOWN.get(); triggerProcedure("rollback");
            var look = getLookAngle(); setDeltaMovement(-2 * look.x, 1, -2 * look.z); hasImpulse = true;
            return;
        }
        int skill = random.nextDouble() < HuntressConfig.TRIPLE_CHANCE.get() ? 1 : 2;
        HuntressTaskEntity task; submitting = true;
        try { task = HuntressTaskEntity.submit(server, this, victim, skill); } finally { submitting = false; }
        if (task == null) { ThermalShockReforged.LOGGER.debug("Huntress attack insertion failed: caster={}, target={}, skill={}", getUUID(), victim.getUUID(), skill); return; }
        activeTask = task.getUUID();
        cooldown = skill == 1 ? HuntressConfig.TRIPLE_COOLDOWN.get() : HuntressConfig.SLAM_COOLDOWN.get(); movementLock = skill == 1 ? 20 : 40;
        if (skill == 2) { setNoGravity(true); gravityFailsafe = 35; }
        synchronizeMovementLock(); getNavigation().stop(); triggerProcedure(skill == 1 ? "triplehit" : "dissa");
        ThermalShockReforged.LOGGER.debug("Huntress attack committed: caster={}, target={}, skill={}", getUUID(), victim.getUUID(), skill);
    }
    void releaseGravity() { gravityFailsafe = 0; setNoGravity(false); }
    private void synchronizeMovementLock() {
        var speed = getAttribute(Attributes.MOVEMENT_SPEED);
        if (movementLock > 0) { if ((speed.getModifier(MOVEMENT_LOCK) == null)) speed.addTransientModifier(new AttributeModifier(MOVEMENT_LOCK, "thermal_shock_reforged:movement_lock", -1, AttributeModifier.Operation.MULTIPLY_TOTAL)); } else speed.removeModifier(MOVEMENT_LOCK);
    }
    private void applyConfiguration() {
        if (attributesApplied || !HuntressConfig.SPEC.isLoaded() || getLevel().isClientSide) return;
        float previous = getHealth();
        boolean wasFull = previous >= getMaxHealth() - 1.0E-3F;
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(HuntressConfig.HEALTH.get()); getAttribute(Attributes.ARMOR).setBaseValue(HuntressConfig.ARMOR.get()); getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(HuntressConfig.DAMAGE.get()); getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(HuntressConfig.SPEED.get()); getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(HuntressConfig.RESISTANCE.get());
        setHealth(!loaded || wasFull ? getMaxHealth() : Math.min(previous, getMaxHealth())); attributesApplied = true;
    }
    @Override public void onAddedToWorld() { super.onAddedToWorld(); applyConfiguration(); if (!getLevel().isClientSide) synchronizeMovementLock(); }
    @Override public void tick() { if (!getLevel().isClientSide) { applyConfiguration(); if (cooldown > 0) cooldown--; if (movementLock > 0) movementLock--; if (gravityFailsafe > 0 && --gravityFailsafe == 0) setNoGravity(false); synchronizeMovementLock(); } super.tick(); }
    @Override public boolean canChangeDimensions() { return false; }
    @Override public void remove(RemovalReason reason) { if (activeTask != null && getLevel() instanceof ServerLevel server && server.getEntity(activeTask) instanceof HuntressTaskEntity task) task.captureCaster(this); super.remove(reason); }
    @Override public boolean hurt(DamageSource source, float amount) { return !("fall".equals(source.getMsgId()) || "cactus".equals(source.getMsgId()) || "drown".equals(source.getMsgId())) && super.hurt(source, amount); }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.GENERIC_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.GENERIC_DEATH; }
    @Override public void startSeenByPlayer(ServerPlayer player) { super.startSeenByPlayer(player); bossInfo.addPlayer(player); }
    @Override public void stopSeenByPlayer(ServerPlayer player) { super.stopSeenByPlayer(player); bossInfo.removePlayer(player); }
    @Override protected void customServerAiStep() { super.customServerAiStep(); bossInfo.setProgress(getHealth() / getMaxHealth()); }
    @Override protected List<String> procedureAnimations() { return List.of("rollback", "triplehit", "dissa", "reappear2"); }
    @Override protected String movementAnimation(boolean moving) { return !isOnGround() ? "reappear" : moving ? "sprint" : "idle2"; }
    @Override public void addAdditionalSaveData(CompoundTag tag) { super.addAdditionalSaveData(tag); tag.putBoolean("AttributesConfigured", attributesApplied); tag.putInt("HuntressCooldown", cooldown); tag.putInt("HuntressMovementLock", movementLock); tag.putInt("HuntressGravityFailsafe", gravityFailsafe); if (activeTask != null) tag.putUUID("HuntressActiveTask", activeTask); }
    @Override public void readAdditionalSaveData(CompoundTag tag) { loaded = true; super.readAdditionalSaveData(tag); attributesApplied = tag.getBoolean("AttributesConfigured"); applyConfiguration(); cooldown = net.minecraft.util.Mth.clamp(tag.getInt("HuntressCooldown"), 0, 72000); movementLock = net.minecraft.util.Mth.clamp(tag.getInt("HuntressMovementLock"), 0, 40); gravityFailsafe = net.minecraft.util.Mth.clamp(tag.getInt("HuntressGravityFailsafe"), 0, 35); activeTask = tag.hasUUID("HuntressActiveTask") ? tag.getUUID("HuntressActiveTask") : null; }
}
