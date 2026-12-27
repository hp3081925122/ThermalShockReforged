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
import net.minecraft.core.Registry;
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

public final class RippleEntity extends Monster implements GeoEntity {
    private static final ResourceLocation SQUALL = new ResourceLocation(ThermalShockReforged.MOD_ID, "squall");
    private static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(RippleEntity.class, EntityDataSerializers.STRING);
    private final AnimationFactory animations = GeckoLibUtil.createFactory(this);
    private int cooldown;
    private int movementLock;
    private boolean deathCommitted;
    private boolean experiencePending;
    private UUID experienceAttacker;

    public RippleEntity(EntityType<? extends RippleEntity> type, Level level) { super(type, level); xpReward = 8; }
    public static AttributeSupplier.Builder createAttributes(boolean sanctum) {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, sanctum ? 35 : 40).add(Attributes.ARMOR, 6).add(Attributes.ATTACK_DAMAGE, 7)
                .add(Attributes.MOVEMENT_SPEED, 0.15).add(Attributes.FOLLOW_RANGE, sanctum ? 16 : 32).add(Attributes.ATTACK_KNOCKBACK, 0.8).add(net.minecraftforge.common.ForgeMod.STEP_HEIGHT_ADDITION.get(), (1.6) - 0.6F);
    }
    private static final java.util.UUID MOVEMENT_LOCK = java.util.UUID.nameUUIDFromBytes(new ResourceLocation(ThermalShockReforged.MOD_ID, "ripple_movement_lock").toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
    public void beginAttack(LivingEntity victim) {
        if (!(getLevel() instanceof ServerLevel server) || !isAlive() || victim == this || cooldown > 0 || victim.getLevel() != getLevel()) return;
        if (!RippleCastEntity.submit(server, this, victim)) {
            ThermalShockReforged.LOGGER.warn("Ripple cast could not be scheduled: caster={}, target={}", getUUID(), victim.getUUID());
            return;
        }
        cooldown = 180;
        movementLock = 40;
        syncMovementLock();
        setAnimation("attack");
        server.playSound(null, victim.blockPosition(), sound("galvanitehurt"), net.minecraft.sounds.SoundSource.HOSTILE, .8F, 3);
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
    @Override protected void defineSynchedData() { super.defineSynchedData(); entityData.define(TEXTURE, "ripple"); }
    public String texture() { return entityData.get(TEXTURE); }
    public void setTexture(String texture) { entityData.set(TEXTURE, texture); }
    public void setAnimation(String animation) {
        if (!"empty".equals(animation) && !"undefined".equals(animation)) triggerAnim("procedure", animation);
    }
    @Override public EntityDimensions getDimensions(Pose pose) { return super.getDimensions(pose); }
    @Override protected float getStandingEyeHeight(Pose pose, EntityDimensions dimensions) { return 0.8F; }
    @Override protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(1, new AttackGoal(this, 1.2, false) {
            @Override protected boolean canPerformAttack(LivingEntity target) {
                return isTimeToAttack() && distanceToSqr(target) <= 25;
            }
        });
        targetSelector.addGoal(2, new HurtByTargetGoal(this).setAlertOthers());
        goalSelector.addGoal(3, new RandomStrollGoal(this, 1));
        goalSelector.addGoal(4, new RandomLookAroundGoal(this));
        targetSelector.addGoal(5, new NearestAttackableTargetGoal<>(this, Player.class, true, false));
        goalSelector.addGoal(6, new AvoidEntityGoal<>(this, Monster.class, 32, 1, 1.2,
                entity -> SQUALL.equals(Registry.ENTITY_TYPE.getKey(entity.getType()))) {
            @Override public boolean canUse() { return Registry.ENTITY_TYPE.getOptional(SQUALL).isPresent() && super.canUse(); }
        });
    }
    @Override protected void playStepSound(BlockPos pos, BlockState state) { playSound(SoundEvents.CHAIN_PLACE, 0.15F, 1); }
    private SoundEvent sound(String path) { return Registry.SOUND_EVENT.get(new ResourceLocation(ThermalShockReforged.MOD_ID, path)); }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return sound("galvanitehurt"); }
    @Override protected SoundEvent getDeathSound() { return sound("galvanitedeath"); }
    @Override public boolean hurt(DamageSource source, float amount) { return !"lightningBolt".equals(source.getMsgId()) && !"wither".equals(source.getMsgId()) && !"witherSkull".equals(source.getMsgId()) && super.hurt(source, amount); }
    @Override public void die(DamageSource source) {
        super.die(source);
        if (!dead || deathCommitted || !(getLevel() instanceof ServerLevel server)) return;
        deathCommitted = true;
    }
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
        super.addAdditionalSaveData(tag); tag.putString("Texture", texture()); tag.putInt("RippleCooldown", cooldown); tag.putInt("RippleMovementLock", movementLock);
        tag.putBoolean("RippleDeathCommitted", deathCommitted); tag.putBoolean("RippleExperiencePending", experiencePending);
        if (experienceAttacker != null) tag.putUUID("RippleExperienceAttacker", experienceAttacker);
    }
    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (!tag.contains("NeoForgeData", 10) && tag.contains("ForgeData", 10)) getPersistentData().merge(tag.getCompound("ForgeData"));
        if (tag.contains("Texture")) setTexture(tag.getString("Texture"));
        cooldown = net.minecraft.util.Mth.clamp(tag.getInt("RippleCooldown"), 0, 180);
        movementLock = net.minecraft.util.Mth.clamp(tag.getInt("RippleMovementLock"), 0, 40);
        if (!getLevel().isClientSide) syncMovementLock();
        deathCommitted = tag.getBoolean("RippleDeathCommitted");
        experiencePending = tag.getBoolean("RippleExperiencePending");
        experienceAttacker = tag.hasUUID("RippleExperienceAttacker") ? tag.getUUID("RippleExperienceAttacker") : null;
    }
    @Override public void registerControllers(AnimationData controllers) {
        var procedure = new ClipController<>(this, "procedure", 4, state -> PlayState.STOP);
        for (String clip : java.util.List.of("attack", "idle", "walk", "melee")) procedure.triggerableAnim(clip, new AnimationBuilder().playOnce(clip));
        controllers.addAnimationController(new ClipController<>(this, "movement", 4, state -> {
            if (procedure.isPlayingTriggeredAnimation()) return PlayState.STOP;
            if (state.isMoving() || state.getLimbSwingAmount() <= -.15F || state.getLimbSwingAmount() >= .15F) return ClipController.play(state, new AnimationBuilder().loop("walk"));
            return ClipController.play(state, new AnimationBuilder().loop("idle"));
        }));
        controllers.addAnimationController(procedure);
    }
    @Override public AnimationFactory getFactory() { return animations; }
}
