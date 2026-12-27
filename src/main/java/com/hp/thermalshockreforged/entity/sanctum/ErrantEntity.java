package com.hp.thermalshockreforged.entity.sanctum;
import com.hp.thermalshockreforged.backport.AttackGoal;

import com.hp.thermalshockreforged.animation.GeoEntity;
import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.util.GeckoLibUtil;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.status.StatusContent;
import java.util.UUID;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public final class ErrantEntity extends Monster implements GeoEntity, com.hp.thermalshockreforged.world.timing.ServerEndTickTask {
    private static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(ErrantEntity.class, EntityDataSerializers.STRING);
    private static final ResourceLocation ADVANCEMENT = new ResourceLocation(ThermalShockReforged.MOD_ID, "errant_get");
    private final AnimationFactory animations = GeckoLibUtil.createFactory(this);
    private final ErrantCombat combat = new ErrantCombat(this);
    private boolean attributesApplied;
    private boolean loadedFromSave;
    private boolean deathCommitted;
    private boolean experiencePending;
    private UUID experienceAttacker;

    public ErrantEntity(EntityType<? extends ErrantEntity> type, Level level) {
        super(type, level);
        xpReward = 30;
        if (sanctum()) setPersistenceRequired();
        applyConfiguredAttributes();
    }
    public boolean sanctum() { return Registry.ENTITY_TYPE.getKey(getType()).getPath().equals("sanctum_errant"); }
    public static AttributeSupplier.Builder createAttributes(boolean sanctum) {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, .3).add(Attributes.MAX_HEALTH, sanctum ? 40 : 62).add(Attributes.ARMOR, 6)
                .add(Attributes.ATTACK_DAMAGE, 6).add(Attributes.FOLLOW_RANGE, sanctum ? 12 : 32).add(Attributes.KNOCKBACK_RESISTANCE, .3)
                .add(Attributes.ATTACK_KNOCKBACK, 1).add(net.minecraftforge.common.ForgeMod.STEP_HEIGHT_ADDITION.get(), (1) - 0.6F);
    }
    private void applyConfiguredAttributes() {
        if (getLevel().isClientSide || attributesApplied || !SanctumConfig.SPEC.isLoaded()) return;
        float previousHealth = getHealth();
        boolean wasFull = previousHealth >= getMaxHealth() - 1.0E-3F;
        var values = sanctum() ? SanctumConfig.SANCTUM_ERRANT : SanctumConfig.ERRANT;
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(values.health().get());
        getAttribute(Attributes.ARMOR).setBaseValue(values.armor().get());
        getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(values.damage().get());
        getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(values.speed().get());
        getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(values.resistance().get());
        getAttribute(Attributes.ATTACK_KNOCKBACK).setBaseValue(values.knockback().get());
        setHealth(!loadedFromSave || wasFull ? getMaxHealth() : Math.min(previousHealth, getMaxHealth()));
        attributesApplied = true;
        ThermalShockReforged.LOGGER.debug("Sanctum errant attributes applied: entity={}, loaded={}, health={}, maxHealth={}, attackDamage={}", getUUID(), loadedFromSave, getHealth(), getMaxHealth(), getAttributeValue(Attributes.ATTACK_DAMAGE));
    }
    @Override public void onAddedToWorld() { super.onAddedToWorld(); applyConfiguredAttributes(); if (getLevel() instanceof ServerLevel server) combat.schedule(server); }
    public void beginAttack(LivingEntity victim) { combat.begin(victim); }
    @Override public void baseTick() { super.baseTick(); combat.baseTick(); }
    @Override public void tick() { super.tick(); if (getLevel() instanceof ServerLevel server) combat.schedule(server); }
    @Override public void endTick(ServerLevel level) { combat.endTick(level); }
    @Override protected void defineSynchedData() { super.defineSynchedData(); entityData.define(TEXTURE, "dweller"); }
    public String texture() { return entityData.get(TEXTURE); }
    public void setTexture(String texture) { entityData.set(TEXTURE, texture); }
    public void setAnimation(String animation) {
        if (!"empty".equals(animation) && !"undefined".equals(animation)) triggerAnim("procedure", animation);
    }
    @Override protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(1, new AttackGoal(this, 1, false) {
            @Override protected boolean canPerformAttack(LivingEntity target) { return isTimeToAttack() && distanceToSqr(target) <= 9; }
        });
        targetSelector.addGoal(2, new HurtByTargetGoal(this).setAlertOthers());
        goalSelector.addGoal(3, new RandomStrollGoal(this, 1));
        goalSelector.addGoal(4, new RandomLookAroundGoal(this));
        targetSelector.addGoal(5, new NearestAttackableTargetGoal<>(this, Player.class, true, false));
    }
    @Override public boolean removeWhenFarAway(double distance) { return sanctum() ? false : super.removeWhenFarAway(distance); }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.GENERIC_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.GENERIC_HURT; }
    @Override public boolean hurt(DamageSource source, float amount) {
        if (hasEffect(StatusContent.PARRYING.get()) && getLevel() instanceof ServerLevel server) {
            addEffect(new MobEffectInstance(MobEffects.HEAL, 1, 0, true, false));
            server.playSound(null, blockPosition(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.NEUTRAL, .8F, 3);
        }
        return super.hurt(source, amount);
    }
    @Override public void die(DamageSource source) {
        super.die(source);
        if (!dead || deathCommitted || !(getLevel() instanceof ServerLevel server)) return;
        deathCommitted = true;
        if (source.getEntity() instanceof ServerPlayer player) {
            var advancement = server.getServer().getAdvancements().getAdvancement(ADVANCEMENT);
            if (advancement == null) { ThermalShockReforged.LOGGER.warn("Sanctum errant advancement is missing: {}", ADVANCEMENT); return; }
            var progress = player.getAdvancements().getOrStartProgress(advancement);
            if (!progress.isDone()) for (String criterion : progress.getRemainingCriteria()) player.getAdvancements().award(advancement, criterion);
        }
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
        super.addAdditionalSaveData(tag);
        tag.putBoolean("AttributesConfigured", attributesApplied);
        tag.putString("Texture", texture());
        combat.save(tag);
        tag.putBoolean("SanctumErrantDeathCommitted", deathCommitted);
        tag.putBoolean("SanctumErrantExperiencePending", experiencePending);
        if (experienceAttacker != null) tag.putUUID("SanctumErrantExperienceAttacker", experienceAttacker);
    }
    @Override public void readAdditionalSaveData(CompoundTag tag) {
        loadedFromSave = true;
        super.readAdditionalSaveData(tag);
        attributesApplied = tag.getBoolean("AttributesConfigured");
        if (!tag.contains("NeoForgeData", 10) && tag.contains("ForgeData", 10)) getPersistentData().merge(tag.getCompound("ForgeData"));
        if (tag.contains("Texture")) setTexture(tag.getString("Texture"));
        deathCommitted = tag.getBoolean("SanctumErrantDeathCommitted");
        experiencePending = tag.getBoolean("SanctumErrantExperiencePending");
        experienceAttacker = tag.hasUUID("SanctumErrantExperienceAttacker") ? tag.getUUID("SanctumErrantExperienceAttacker") : null;
        applyConfiguredAttributes();
        combat.load(tag);
    }
    @Override public void registerControllers(AnimationData controllers) {
        var procedure = new ClipController<>(this, "procedure", 2, state -> PlayState.STOP);
        for (String clip : java.util.List.of("idle", "walk", "aggroidle", "aggro", "attack", "block", "hold", "dodge")) procedure.triggerableAnim(clip, new AnimationBuilder().playOnce(clip));
        controllers.addAnimationController(new ClipController<>(this, "movement", 2, state -> {
            if (procedure.isPlayingTriggeredAnimation()) return PlayState.STOP;
            if ((state.isMoving() || state.getLimbSwingAmount() <= -.15F || state.getLimbSwingAmount() >= .15F) && !isAggressive()) return ClipController.play(state, new AnimationBuilder().loop("walk"));
            if (isShiftKeyDown()) return ClipController.play(state, new AnimationBuilder().loop("idle"));
            if (isAggressive() && state.isMoving()) return ClipController.play(state, new AnimationBuilder().loop("aggro"));
            return ClipController.play(state, new AnimationBuilder().loop("aggroidle"));
        }));
        controllers.addAnimationController(procedure);
    }
    @Override public AnimationFactory getFactory() { return animations; }
}
