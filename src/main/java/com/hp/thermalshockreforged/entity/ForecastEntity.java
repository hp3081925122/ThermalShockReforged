package com.hp.thermalshockreforged.entity;

import com.hp.thermalshockreforged.animation.GeoEntity;
import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.util.GeckoLibUtil;

import com.hp.thermalshockreforged.config.CombatConfig;
import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.combat.AttackAttemptEvent;
import com.hp.thermalshockreforged.world.timing.ServerEndTickTask;
import com.hp.thermalshockreforged.world.timing.ServerEndTickTasks;
import java.util.Comparator;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;

import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import com.hp.thermalshockreforged.backport.AttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import java.util.UUID;

public final class ForecastEntity extends Monster implements GeoEntity, ServerEndTickTask {
    private static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(ForecastEntity.class, EntityDataSerializers.STRING);
    private static final java.util.UUID DRIFT_SPEED = java.util.UUID.nameUUIDFromBytes(new ResourceLocation(ThermalShockReforged.MOD_ID, "forecast_drift_speed").toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
    private final AnimationFactory animations = GeckoLibUtil.createFactory(this);
    private int driftCooldown;
    private boolean driftMovePending;
    private boolean driftSlowPending;
    private int attackCooldown;
    private boolean spawnInitialized;
    private boolean attributesApplied;
    private boolean loadedFromSave;
    private boolean experiencePending;
    private UUID experienceAttacker;

    public ForecastEntity(EntityType<? extends ForecastEntity> type, Level level) {
        super(type, level);
        xpReward = 8;
        setNoGravity(true);
        applyConfiguredAttributes();
    }

    private void applyConfiguredAttributes() {
        if (!(getLevel() instanceof ServerLevel) || attributesApplied || !CombatConfig.SPEC.isLoaded()) return;
        float previous = getHealth();
        boolean wasFull = previous >= getMaxHealth() - 1.0E-3F;
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(CombatConfig.FORECAST_HEALTH.get());
        getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(CombatConfig.FORECAST_DAMAGE.get());
        setHealth(!loadedFromSave || wasFull ? getMaxHealth() : Math.min(previous, getMaxHealth()));
        attributesApplied = true;
        ThermalShockReforged.LOGGER.debug("Configured Forecast entity={} loaded={} health={} maxHealth={} attackDamage={}",
                getUUID(), loadedFromSave, getHealth(), getMaxHealth(), getAttributeValue(Attributes.ATTACK_DAMAGE));
    }

    public static void join(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof ForecastEntity forecast) forecast.applyConfiguredAttributes();
    }

    public static void attack(AttackAttemptEvent event) {
        if (event.getSource().getEntity() instanceof ForecastEntity forecast) {
            event.setCanceled(true);
            forecast.doHurtTarget(event.getEntity());
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 36).add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.ARMOR, 6).add(Attributes.ATTACK_DAMAGE, 10).add(Attributes.FOLLOW_RANGE, 16).add(net.minecraftforge.common.ForgeMod.STEP_HEIGHT_ADDITION.get(), (0.6) - 0.6F);
    }

    @Override protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(TEXTURE, "forecast");
    }
    public String texture() { return entityData.get(TEXTURE); }
    public void setTexture(String texture) { entityData.set(TEXTURE, texture); }
    public void setAnimation(String animation) {
        if (!"empty".equals(animation) && !"undefined".equals(animation)) triggerAnim("procedure", animation);
    }

    @Override protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(1, new AttackGoal(this, 1.2, false) {
            @Override protected boolean canPerformAttack(net.minecraft.world.entity.LivingEntity target) {
                return isTimeToAttack() && distanceToSqr(target) <= 100;
            }
        });
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false, true));
        targetSelector.addGoal(3, new HurtByTargetGoal(this));
        goalSelector.addGoal(4, new RandomLookAroundGoal(this));
    }

    @Override public boolean doHurtTarget(Entity target) {
        if (!(getLevel() instanceof ServerLevel server) || !isAlive() || target == this || attackCooldown > 0 || !target.isAlive() || target.getLevel() != getLevel()) return false;
        attackCooldown = CombatConfig.FORECAST_COOLDOWN.get();
        setAnimation("attack2");
        server.playSound(null, target.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 1, 3);
        ZapWarningEntity zap = ModEntities.ZAP.get().spawn(server, null, null, null, target.blockPosition(), MobSpawnType.MOB_SUMMONED, false, false);
        if (zap != null) {
            zap.arm(this, CombatConfig.FORECAST_ZAP_MULTIPLIER.get());
            zap.setYRot(random.nextFloat() * 360);
        } else {
            ThermalShockReforged.LOGGER.debug("Forecast zap spawn rejected: caster={}, target={}", getUUID(), target.getUUID());
        }
        return true;
    }

    @Override public void baseTick() {
        super.baseTick();
        if (!getLevel().isClientSide) {
            if (attackCooldown > 0) attackCooldown--;
            if (driftCooldown > 0) driftCooldown--;
            if (isAlive() && driftCooldown == 0 && !hasEffect(MobEffects.MOVEMENT_SLOWDOWN)) driftMovePending = true;
            updateDriftSpeed();
            if ((driftMovePending || driftSlowPending) && getLevel() instanceof ServerLevel server) ServerEndTickTasks.schedule(server, getUUID());
        }
    }

    @Override public void tick() {
        super.tick();
        if (!(getLevel() instanceof ServerLevel server) || !isAlive()) return;
        var nearby = server.getEntitiesOfClass(Player.class, AABB.ofSize(position(), 10, 10, 10), EntitySelector.NO_SPECTATORS);
        if (!nearby.isEmpty()) {
            Player nearest = server.getNearestPlayer(getX(), getY(), getZ(), -1.0, EntitySelector.NO_SPECTATORS);
            if (nearest == null) {
                nearby.sort(Comparator.comparingDouble(this::distanceToSqr));
                nearest = nearby.get(0);
            }
            lookAt(EntityAnchorArgument.Anchor.FEET, nearest.position());
            setYBodyRot(getYRot());
        }
    }

    @Override public void onAddedToWorld() {
        super.onAddedToWorld();
        applyConfiguredAttributes();
        if ((driftMovePending || driftSlowPending) && getLevel() instanceof ServerLevel server) ServerEndTickTasks.schedule(server, getUUID());
    }

    @Override public void endTick(ServerLevel server) {
        if (isRemoved() || !isAlive()) { driftMovePending = false; driftSlowPending = false; return; }
        if (driftSlowPending) {
            driftCooldown = 40;
            driftSlowPending = false;
            updateDriftSpeed();
        }
        if (driftMovePending) {
            driftMovePending = false;
            setDeltaMovement(new Vec3(random.nextDouble() * 2 - 1, random.nextDouble() * 0.4 - 0.2, random.nextDouble() * 2 - 1));
            hasImpulse = true;
            driftSlowPending = true;
            ThermalShockReforged.LOGGER.debug("Forecast drift pulse: entity={}, slowPending={}", getUUID(), driftSlowPending);
            ServerEndTickTasks.schedule(server, getUUID());
        }
    }

    private void updateDriftSpeed() {
        var attribute = getAttribute(Attributes.MOVEMENT_SPEED);
        var actual = getEffect(MobEffects.MOVEMENT_SLOWDOWN);
        double factor = actual == null ? 1 : 1 - (double) 0.15F * (actual.getAmplifier() + 1);
        double amount = driftCooldown > 0 && factor > 1 - (double) 0.15F * 3 ? (1 - (double) 0.15F * 3) / factor - 1 : 0;
        var previous = attribute.getModifier(DRIFT_SPEED);
        if (previous != null && previous.getAmount() == amount) return;
        if (previous != null) attribute.removeModifier(DRIFT_SPEED);
        if (amount != 0) attribute.addTransientModifier(new AttributeModifier(DRIFT_SPEED, "thermal_shock_reforged:drift_speed", amount, AttributeModifier.Operation.MULTIPLY_TOTAL));
    }

    @Override public boolean hurt(DamageSource source, float amount) {
        return !"fall".equals(source.getMsgId()) && !"lightningBolt".equals(source.getMsgId()) && super.hurt(source, amount);
    }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.GENERIC_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.GENERIC_DEATH; }
    @Override public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason, SpawnGroupData data, net.minecraft.nbt.CompoundTag spawnTag) {
        SpawnGroupData result = super.finalizeSpawn(level, difficulty, reason, data, spawnTag);
        if (!spawnInitialized) { spawnInitialized = true; setNoGravity(true); setPos(getX(), getY() + 1, getZ()); }
        return result;
    }

    @Override protected void dropExperience() { var attacker = getKillCredit();
        experiencePending = true;
        experienceAttacker = attacker == null ? null : attacker.getUUID();
    }
    @Override protected void tickDeath() {
        driftMovePending = false;
        driftSlowPending = false;
        setDeltaMovement(Vec3.ZERO);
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
        tag.putString("Texture", texture()); tag.putInt("ZapCooldown", attackCooldown); tag.putInt("DriftCooldown", driftCooldown);
        tag.putBoolean("DriftMovePending", driftMovePending); tag.putBoolean("DriftSlowPending", driftSlowPending); tag.putBoolean("ForecastSpawnInitialized", spawnInitialized);
        tag.putBoolean("AttributesConfigured", attributesApplied);
        tag.putBoolean("ForecastExperiencePending", experiencePending);
        if (experienceAttacker != null) tag.putUUID("ForecastExperienceAttacker", experienceAttacker);
    }
    @Override public void readAdditionalSaveData(CompoundTag tag) {
        loadedFromSave = true;
        super.readAdditionalSaveData(tag);
        if (tag.contains("Texture")) setTexture(tag.getString("Texture"));
        attackCooldown = net.minecraft.util.Mth.clamp(tag.getInt("ZapCooldown"), 0, 72000);
        driftCooldown = net.minecraft.util.Mth.clamp(tag.getInt("DriftCooldown"), 0, 40);
        driftMovePending = tag.getBoolean("DriftMovePending"); driftSlowPending = tag.getBoolean("DriftSlowPending"); spawnInitialized = tag.getBoolean("ForecastSpawnInitialized");
        attributesApplied = tag.getBoolean("AttributesConfigured");
        applyConfiguredAttributes();
        experiencePending = tag.getBoolean("ForecastExperiencePending");
        experienceAttacker = tag.hasUUID("ForecastExperienceAttacker") ? tag.getUUID("ForecastExperienceAttacker") : null;
        if (!getLevel().isClientSide) updateDriftSpeed();
    }

    @Override public void registerControllers(AnimationData controllers) {
        var procedure = new ClipController<>(this, "procedure", 4, state -> PlayState.STOP)
                .triggerableAnim("idle", new AnimationBuilder().playOnce("idle"))
                .triggerableAnim("attack", new AnimationBuilder().playOnce("attack"))
                .triggerableAnim("attack2", new AnimationBuilder().playOnce("attack2"));
        controllers.addAnimationController(new ClipController<>(this, "movement", 4, state -> procedure.isPlayingTriggeredAnimation()
                ? PlayState.STOP : ClipController.play(state, new AnimationBuilder().loop("idle"))));
        controllers.addAnimationController(procedure);
    }
    @Override public AnimationFactory getFactory() { return animations; }
}
