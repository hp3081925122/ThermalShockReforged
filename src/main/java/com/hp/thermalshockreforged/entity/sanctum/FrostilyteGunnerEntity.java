package com.hp.thermalshockreforged.entity.sanctum;
import com.hp.thermalshockreforged.backport.AttackGoal;

import com.hp.thermalshockreforged.animation.GeoEntity;
import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.util.GeckoLibUtil;

import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.resources.ResourceLocation;

import com.hp.thermalshockreforged.ThermalShockReforged;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;

import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class FrostilyteGunnerEntity extends Monster implements GeoEntity {
    private static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(FrostilyteGunnerEntity.class, EntityDataSerializers.STRING);
    private final AnimationFactory animations = GeckoLibUtil.createFactory(this);
    private int cooldown;
    private int movementLock;
    private boolean experiencePending;
    private UUID experienceAttacker;

    public FrostilyteGunnerEntity(EntityType<? extends FrostilyteGunnerEntity> type, Level level) { super(type, level); xpReward = 10; setPersistenceRequired(); refreshDimensions(); }
    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 32).add(Attributes.ARMOR, 8).add(Attributes.ATTACK_DAMAGE, 5)
                .add(Attributes.MOVEMENT_SPEED, .25).add(Attributes.FOLLOW_RANGE, 16).add(Attributes.ATTACK_KNOCKBACK, .2).add(net.minecraftforge.common.ForgeMod.STEP_HEIGHT_ADDITION.get(), (.6) - 0.6F);
    }
    private static final java.util.UUID MOVEMENT_LOCK = java.util.UUID.nameUUIDFromBytes(new ResourceLocation(ThermalShockReforged.MOD_ID, "gunner_movement_lock").toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
    public void beginAttack(LivingEntity victim) {
        if (!(getLevel() instanceof ServerLevel server) || !isAlive() || victim == this || cooldown > 0 || victim.getLevel() != getLevel()) return;
        if (!GunnerVolleyEntity.submit(server, this, victim)) {
            ThermalShockReforged.LOGGER.warn("Frostilyte gunner volley could not be scheduled: caster={}, target={}", getUUID(), victim.getUUID());
            return;
        }
        cooldown = 60;
        movementLock = 29;
        syncMovementLock();
        setAnimation("attack");
        server.playSound(null, victim.blockPosition(), SoundEvents.STRAY_AMBIENT, net.minecraft.sounds.SoundSource.HOSTILE, 1, 3);
        lookAt(EntityAnchorArgument.Anchor.EYES, victim.getEyePosition());
    }
    @Override public void baseTick() {
        super.baseTick();
        if (getLevel().isClientSide) return;
        if (cooldown > 0) cooldown--;
        if (movementLock > 0) movementLock--;
        syncMovementLock();
    }
    private void syncMovementLock() {
        var speed = getAttribute(Attributes.MOVEMENT_SPEED);
        if (movementLock > 0 && (speed.getModifier(MOVEMENT_LOCK) == null)) speed.addTransientModifier(new AttributeModifier(MOVEMENT_LOCK, "thermal_shock_reforged:movement_lock", -1, AttributeModifier.Operation.MULTIPLY_TOTAL));
        if (movementLock <= 0) speed.removeModifier(MOVEMENT_LOCK);
    }
    @Override protected void defineSynchedData() { super.defineSynchedData(); entityData.define(TEXTURE, "gunner_a"); }
    public String texture() { return entityData.get(TEXTURE); }
    public void setTexture(String texture) { entityData.set(TEXTURE, texture); }
    public void setAnimation(String animation) {
        if (!"empty".equals(animation) && !"undefined".equals(animation)) triggerAnim("procedure", animation);
    }
    @Override public EntityDimensions getDimensions(Pose pose) { return super.getDimensions(pose).scale(1.1F); }
    @Override public boolean removeWhenFarAway(double distance) { return false; }
    @Override protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(1, new AttackGoal(this, 1.2, true) {
            @Override protected boolean canPerformAttack(LivingEntity target) { return isTimeToAttack() && distanceToSqr(target) <= 256; }
        });
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true, true));
        goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 12));
        goalSelector.addGoal(4, new AvoidEntityGoal<>(this, Player.class, 3, 1, 1.2));
        targetSelector.addGoal(5, new HurtByTargetGoal(this).setAlertOthers());
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        goalSelector.addGoal(8, new OpenDoorGoal(this, true));
    }
    @Override public SoundEvent getAmbientSound() { return SoundEvents.STRAY_AMBIENT; }
    @Override protected void playStepSound(BlockPos pos, BlockState state) { playSound(SoundEvents.STRAY_STEP, .15F, 1); }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.STRAY_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.STRAY_DEATH; }
    @Override public boolean hurt(DamageSource source, float amount) { return !"drown".equals(source.getMsgId()) && super.hurt(source, amount); }
    @Override protected void dropExperience() { var attacker = getKillCredit(); experiencePending = true; experienceAttacker = attacker == null ? null : attacker.getUUID(); }
    @Override protected void tickDeath() {
        if (++deathTime >= 20 && !isRemoved()) {
            remove(RemovalReason.KILLED);
            if (experiencePending && getLevel() instanceof ServerLevel server) {
                experiencePending = false;
                super.dropExperience();
            }
        }
    }
    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag); tag.putString("Texture", texture()); tag.putInt("GunnerCooldown", cooldown); tag.putInt("GunnerMovementLock", movementLock);
        tag.putBoolean("GunnerExperiencePending", experiencePending);
        if (experienceAttacker != null) tag.putUUID("GunnerExperienceAttacker", experienceAttacker);
    }
    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (!tag.contains("NeoForgeData", 10) && tag.contains("ForgeData", 10)) getPersistentData().merge(tag.getCompound("ForgeData"));
        if (tag.contains("Texture")) setTexture(tag.getString("Texture"));
        cooldown = net.minecraft.util.Mth.clamp(tag.getInt("GunnerCooldown"), 0, 60);
        movementLock = net.minecraft.util.Mth.clamp(tag.getInt("GunnerMovementLock"), 0, 29);
        if (!getLevel().isClientSide) syncMovementLock();
        experiencePending = tag.getBoolean("GunnerExperiencePending");
        experienceAttacker = tag.hasUUID("GunnerExperienceAttacker") ? tag.getUUID("GunnerExperienceAttacker") : null;
    }
    @Override public void registerControllers(AnimationData controllers) {
        var procedure = new ClipController<>(this, "procedure", 4, state -> PlayState.STOP);
        for (String clip : java.util.List.of("attack", "idle", "walk", "aggro")) procedure.triggerableAnim(clip, new AnimationBuilder().playOnce(clip));
        controllers.addAnimationController(new ClipController<>(this, "movement", 4, state -> {
            if (procedure.isPlayingTriggeredAnimation()) return PlayState.STOP;
            if ((state.isMoving() || state.getLimbSwingAmount() <= -.15F || state.getLimbSwingAmount() >= .15F) && !isAggressive()) return ClipController.play(state, new AnimationBuilder().loop("walk"));
            if (isAggressive() && state.isMoving()) return ClipController.play(state, new AnimationBuilder().loop("aggro"));
            return ClipController.play(state, new AnimationBuilder().loop("idle"));
        }));
        controllers.addAnimationController(procedure);
    }
    @Override public AnimationFactory getFactory() { return animations; }
}
