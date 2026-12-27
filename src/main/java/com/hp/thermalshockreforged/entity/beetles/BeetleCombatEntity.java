package com.hp.thermalshockreforged.entity.beetles;
import com.hp.thermalshockreforged.backport.AttackGoal;

import com.hp.thermalshockreforged.animation.GeoEntity;
import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.util.GeckoLibUtil;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.status.LegacyEffectParticles;
import java.util.*;
import net.minecraft.core.particles.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public abstract class BeetleCombatEntity extends Monster implements GeoEntity {
    private static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(BeetleCombatEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Boolean> EMERGING = SynchedEntityData.defineId(BeetleCombatEntity.class, EntityDataSerializers.BOOLEAN);
    private static final java.util.UUID MOVEMENT_LOCK = java.util.UUID.nameUUIDFromBytes(BeetleContent.id("beetle_movement_lock").toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
    private final AnimationFactory animations = GeckoLibUtil.createFactory(this);
    protected int cooldown;
    protected int movementLock;
    private int sleepLock;
    private boolean attributesApplied;
    private boolean loadedFromSave;
    private boolean experiencePending;
    private boolean submittingAttack;
    private UUID experienceAttacker;
    private String pendingAnimation = "";

    protected BeetleCombatEntity(EntityType<? extends BeetleCombatEntity> type, Level level, String texture, int experience) { super(type, level); entityData.set(TEXTURE, texture); xpReward = experience; setPersistenceRequired(); }
    public final boolean thrasher() { return this instanceof BeetleThrasherEntity; }
    public String texture() { return entityData.get(TEXTURE); }
    public void setTexture(String value) { entityData.set(TEXTURE, value); }
    @Override protected void defineSynchedData() { super.defineSynchedData(); entityData.define(TEXTURE, ""); entityData.define(EMERGING, false); }
    public static AttributeSupplier.Builder createAttributes(boolean thrasher) { return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, thrasher ? 45 : 82).add(Attributes.ARMOR, thrasher ? 8 : 10).add(Attributes.ATTACK_DAMAGE, thrasher ? 3 : 8).add(Attributes.MOVEMENT_SPEED, thrasher ? .2 : 0).add(Attributes.FOLLOW_RANGE, 16).add(Attributes.KNOCKBACK_RESISTANCE, thrasher ? 0 : 1).add(net.minecraftforge.common.ForgeMod.STEP_HEIGHT_ADDITION.get(), (thrasher ? .6 : 1) - 0.6F); }
    @Override protected void registerGoals() {
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, false, false));
        goalSelector.addGoal(thrasher() ? 3 : 2, new AttackGoal(this, 1.2, false) { @Override protected boolean canPerformAttack(LivingEntity target) { return isTimeToAttack() && isWithinMeleeAttackRange(target); } });
        goalSelector.addGoal(thrasher() ? 4 : 3, new RandomStrollGoal(this, 1));
        targetSelector.addGoal(thrasher() ? 5 : 4, new HurtByTargetGoal(this));
    }
    @Override public boolean isWithinMeleeAttackRange(LivingEntity target) { return distanceToSqr(target) <= (thrasher() ? 36 : 121); }
    @Override public boolean doHurtTarget(Entity target) { if (target instanceof LivingEntity living) beginAttack(living); return false; }
    public void beginAttack(LivingEntity victim) {
        if (!(getLevel() instanceof ServerLevel server) || !isAlive() || cooldown > 0 || submittingAttack || victim == this || !victim.isAlive() || victim.getLevel() != getLevel()) return;
        boolean first = random.nextDouble() < (thrasher() ? BeetleConfig.THRASHER_TRIPLE_CHANCE.get() : BeetleConfig.CRASHER_HEAVY_CHANCE.get());
        int skill = thrasher() ? (first ? 2 : 3) : (first ? 0 : 1);
        boolean submitted;
        submittingAttack = true;
        try { submitted = BeetleAttackEntity.submit(server, this, victim, skill); }
        finally { submittingAttack = false; }
        if (!submitted) { ThermalShockReforged.LOGGER.debug("Beetle attack insertion failed: caster={}, target={}, skill={}", getUUID(), victim.getUUID(), skill); return; }
        cooldown = switch (skill) { case 0 -> BeetleConfig.CRASHER_STRIKE_COOLDOWN.get(); case 1 -> BeetleConfig.CRASHER_DASH_COOLDOWN.get(); case 2 -> BeetleConfig.THRASHER_TRIPLE_COOLDOWN.get(); default -> BeetleConfig.THRASHER_DODGE_COOLDOWN.get(); };
        movementLock = switch (skill) { case 0 -> 15; case 1 -> 25; case 2 -> 18; default -> 35; };
        entityData.set(EMERGING, false);
        synchronizeMovementLock();
        getNavigation().stop();
        if (!thrasher()) faceNearestPlayer(server);
        triggerAnim("procedure", skill == 0 || skill == 3 ? "attack2" : "attack");
        server.playSound(null, victim.blockPosition(), SoundEvents.WOODEN_BUTTON_CLICK_ON, SoundSource.NEUTRAL, 1, 1);
        server.playSound(null, victim.blockPosition(), SoundEvents.IRON_GOLEM_HURT, SoundSource.NEUTRAL, 1, thrasher() ? 5 : -2);
        ThermalShockReforged.LOGGER.debug("Beetle attack committed: caster={}, target={}, skill={}, cooldown={}", getUUID(), victim.getUUID(), skill, cooldown);
    }
    void faceNearestPlayer(ServerLevel server) { var player = server.players().stream().min(Comparator.comparingDouble(candidate -> candidate.distanceToSqr(this))).orElse(null); if (player != null) { lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.FEET, player.position()); yBodyRot = getYRot(); yHeadRot = getYRot(); } }
    protected void startEmergence() { cooldown = Math.max(cooldown, 60); entityData.set(EMERGING, true); pendingAnimation = "unbury"; }
    private void synchronizeMovementLock() {
        if (getLevel().isClientSide) return;
        var speed = getAttribute(Attributes.MOVEMENT_SPEED);
        if (movementLock > 0 || sleepLock > 0) { if ((speed.getModifier(MOVEMENT_LOCK) == null)) speed.addTransientModifier(new AttributeModifier(MOVEMENT_LOCK, "thermal_shock_reforged:movement_lock", -1, AttributeModifier.Operation.MULTIPLY_TOTAL)); }
        else speed.removeModifier(MOVEMENT_LOCK);
    }
    @Override public void tick() {
        if (!getLevel().isClientSide) {
            applyConfiguredAttributes();
            if (cooldown > 0 && --cooldown == 0) entityData.set(EMERGING, false);
            if (movementLock > 0) movementLock--;
            if (sleepLock > 0) sleepLock--;
            if (thrasher() && getLevel().getNearestPlayer(getX(), getY(), getZ(), 8, true) == null) sleepLock = 5;
            synchronizeMovementLock();
        }
        super.tick();
        if (!getLevel().isClientSide && !pendingAnimation.isEmpty()) { triggerAnim("procedure", pendingAnimation); pendingAnimation = ""; }
    }
    @Override protected void tickEffects() {
        if (!getLevel().isClientSide || !entityData.get(EMERGING)) { super.tickEffects(); return; }
        for (var effect : new ArrayList<>(getActiveEffects())) { effect.tick(this, () -> onEffectUpdated(effect, true, null)); if (effect.getDuration() % 600 == 0) onEffectUpdated(effect, false, null); }
        boolean emit = isInvisible() ? random.nextInt(15) == 0 : random.nextBoolean();
        if (emit) LegacyEffectParticles.emit(this, -1, 2);
    }
    @Override public void aiStep() { super.aiStep(); updateSwingTime(); }
    @Override public boolean removeWhenFarAway(double distance) { return false; }
    @Override public boolean hurt(DamageSource source, float amount) { return !("cactus".equals(source.getMsgId()) || "drown".equals(source.getMsgId()) || "anvil".equals(source.getMsgId()) || "wither".equals(source.getMsgId()) || "witherSkull".equals(source.getMsgId())) && super.hurt(source, amount); }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.GENERIC_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.GENERIC_DEATH; }
    @Override protected void dropExperience() { var attacker = getKillCredit(); experiencePending = true; experienceAttacker = attacker == null ? null : attacker.getUUID(); }
    @Override protected void tickDeath() { if (++deathTime >= (thrasher() ? 20 : 60) && !isRemoved()) { remove(RemovalReason.KILLED); if (experiencePending && getLevel() instanceof ServerLevel server) { experiencePending = false; super.dropExperience(); } } }
    private void applyConfiguredAttributes() {
        if (getLevel().isClientSide || attributesApplied || !BeetleConfig.SPEC.isLoaded()) return;
        int index = thrasher() ? 1 : 0;
        float previous = getHealth();
        boolean wasFull = previous >= getMaxHealth() - 1.0E-3F;
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(BeetleConfig.HEALTH[index].get());
        getAttribute(Attributes.ARMOR).setBaseValue(BeetleConfig.ARMOR[index].get());
        getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(BeetleConfig.DAMAGE[index].get());
        getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(BeetleConfig.SPEED[index].get());
        getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(BeetleConfig.RESISTANCE[index].get());
        setHealth(!loadedFromSave || wasFull ? getMaxHealth() : Math.min(previous, getMaxHealth()));
        attributesApplied = true;
    }
    @Override public void onAddedToWorld() { super.onAddedToWorld(); applyConfiguredAttributes(); synchronizeMovementLock(); }
    @Override public void addAdditionalSaveData(CompoundTag tag) { super.addAdditionalSaveData(tag); tag.putBoolean("AttributesConfigured", attributesApplied); tag.putString("Texture", texture()); tag.putInt("BeetleCooldown", cooldown); tag.putInt("BeetleMovementLock", movementLock); tag.putInt("BeetleSleepLock", sleepLock); tag.putBoolean("BeetleEmerging", entityData.get(EMERGING)); tag.putBoolean("BeetleExperiencePending", experiencePending); if (experienceAttacker != null) tag.putUUID("BeetleExperienceAttacker", experienceAttacker); }
    @Override public void readAdditionalSaveData(CompoundTag tag) {
        loadedFromSave = true; super.readAdditionalSaveData(tag); attributesApplied = tag.getBoolean("AttributesConfigured");
        if (tag.contains("Texture")) setTexture(tag.getString("Texture"));
        cooldown = net.minecraft.util.Mth.clamp(tag.getInt("BeetleCooldown"), 0, 72000); movementLock = net.minecraft.util.Mth.clamp(tag.getInt("BeetleMovementLock"), 0, 35); sleepLock = net.minecraft.util.Mth.clamp(tag.getInt("BeetleSleepLock"), 0, 5); entityData.set(EMERGING, tag.getBoolean("BeetleEmerging") && cooldown > 0);
        var legacySleep = getEffect(MobEffects.MOVEMENT_SLOWDOWN);
        if (thrasher() && legacySleep != null && legacySleep.getAmplifier() == 255 && legacySleep.getDuration() <= 5 && legacySleep.isAmbient() && !legacySleep.isVisible()) { sleepLock = Math.max(sleepLock, Math.max(0, legacySleep.getDuration())); removeEffect(MobEffects.MOVEMENT_SLOWDOWN); }
        experiencePending = tag.getBoolean("BeetleExperiencePending"); experienceAttacker = tag.hasUUID("BeetleExperienceAttacker") ? tag.getUUID("BeetleExperienceAttacker") : null;
        applyConfiguredAttributes(); synchronizeMovementLock();
    }
    @Override public void registerControllers(AnimationData controllers) {
        var procedure = new ClipController<>(this, "procedure", 4, state -> PlayState.STOP).triggerableAnim("attack", new AnimationBuilder().playOnce("attack")).triggerableAnim("attack2", new AnimationBuilder().playOnce("attack2"));
        if (!thrasher()) procedure.triggerableAnim("unbury", new AnimationBuilder().playOnce("unbury"));
        controllers.addAnimationController(new ClipController<>(this, "movement", 4, state -> procedure.isPlayingTriggeredAnimation() ? PlayState.STOP : ClipController.play(state, new AnimationBuilder().loop(thrasher() && (state.isMoving() || Math.abs(state.getLimbSwingAmount()) >= .15F) ? "walk" : "idle")))); controllers.addAnimationController(procedure);
    }
    @Override public AnimationFactory getFactory() { return animations; }
}
