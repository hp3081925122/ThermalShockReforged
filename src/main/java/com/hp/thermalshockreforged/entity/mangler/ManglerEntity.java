package com.hp.thermalshockreforged.entity.mangler;
import com.hp.thermalshockreforged.backport.AttackGoal;

import com.hp.thermalshockreforged.animation.GeoEntity;
import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.util.GeckoLibUtil;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.status.aura.AuraContent;
import com.hp.thermalshockreforged.content.status.LegacyEffectParticles;
import com.hp.thermalshockreforged.world.timing.ServerEndTickTask;
import com.hp.thermalshockreforged.world.timing.ServerEndTickTasks;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.syncher.*;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.ai.navigation.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.sounds.*;

public class ManglerEntity extends Monster implements GeoEntity, ServerEndTickTask {
    private static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(ManglerEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Boolean> COOLDOWN_VISIBLE = SynchedEntityData.defineId(ManglerEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> COOLDOWN_AMBIENT = SynchedEntityData.defineId(ManglerEntity.class, EntityDataSerializers.BOOLEAN);
    private final AnimationFactory animations = GeckoLibUtil.createFactory(this);
    private int attackCooldown;
    private long stunSchedule;
    private boolean stunnedAnimation;
    private boolean resumeStun;
    private String combatDimension = "";
    public ManglerEntity(EntityType<? extends ManglerEntity> type, Level level) { super(type, level); xpReward = this instanceof SummonedManglerEntity ? 0 : 6; moveControl = new FlyingMoveControl(this, 10, true); }
    public static AttributeSupplier.Builder createAttributes(boolean summoned) { return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.MAX_HEALTH, summoned ? 7 : 9).add(Attributes.ARMOR, 1.5).add(Attributes.ATTACK_DAMAGE, 1).add(Attributes.FOLLOW_RANGE, 32).add(Attributes.FLYING_SPEED, 0.3).add(net.minecraftforge.common.ForgeMod.STEP_HEIGHT_ADDITION.get(), (0.6) - 0.6F); }
    @Override
    protected void defineSynchedData() { super.defineSynchedData(); entityData.define(TEXTURE, this instanceof SummonedManglerEntity ? "summoned_mangler" : "mangler25"); entityData.define(COOLDOWN_VISIBLE, false); entityData.define(COOLDOWN_AMBIENT, false); }
    public String texture() { return entityData.get(TEXTURE); }
    public void setTexture(String value) { entityData.set(TEXTURE, value); }
    public void setAnimation(String value) { stunnedAnimation = value.equals("stunned"); if (value.equals("empty")) stopTriggeredAnim("procedure", null); else triggerAnim("procedure", value); }
    @Override
    protected PathNavigation createNavigation(Level level) { return new FlyingPathNavigation(this, level); }
    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new AttackGoal(this, 1.2, false) { @Override protected boolean canPerformAttack(LivingEntity target) { return isTimeToAttack() && isWithinMeleeAttackRange(target); } });
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false, true));
        goalSelector.addGoal(3, new RandomStrollGoal(this, 0.8, 20) { @Override protected Vec3 getPosition() { return position().add((random.nextFloat() * 2 - 1) * 16, (random.nextFloat() * 2 - 1) * 16, (random.nextFloat() * 2 - 1) * 16); } });
        goalSelector.addGoal(4, new RandomLookAroundGoal(this)); targetSelector.addGoal(5, new HurtByTargetGoal(this));
    }
    @Override
    public boolean isWithinMeleeAttackRange(LivingEntity target) { return distanceToSqr(target) <= 100; }
    @Override
    public boolean doHurtTarget(Entity target) { if (target instanceof LivingEntity living) boost(living); return false; }
    public void boost(LivingEntity target) {
        if (getLevel().isClientSide || !isAlive() || attackCooldown > 0 || !target.isAlive() || target.getLevel() != getLevel()) return;
        combatDimension = getLevel().dimension().location().toString();
        attackCooldown = ManglerCombatConfig.BOOST_COOLDOWN.get(); entityData.set(COOLDOWN_VISIBLE, true); entityData.set(COOLDOWN_AMBIENT, false); setAnimation("boost");
        Player nearest = getLevel().getNearestPlayer(getX(), getY(), getZ(), -1, EntitySelector.NO_SPECTATORS);
        if (nearest != null) { lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.FEET, nearest.position()); yBodyRot = getYRot(); yHeadRot = getYRot(); }
        var look = getLookAngle(); setDeltaMovement(look.x * 2, -0.5, look.z * 2); hasImpulse = true;
        int damage = (int) Math.min(255, Math.max(0, Math.round(getAttributeValue(Attributes.ATTACK_DAMAGE) * (this instanceof SummonedManglerEntity ? 2 : 3))));
        addEffect(new MobEffectInstance(AuraContent.DAMAGING_AURA.get(), 20, damage, false, true));
    }
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!getLevel().isClientSide && !isRemoved()) {
            setAnimation("stunned");
            ThermalShockReforged.LOGGER.debug("Mangler hurt animation triggered: entity={}, summoned={}, alive={}", getUUID(), this instanceof SummonedManglerEntity, isAlive());
        }
        if (!getLevel().isClientSide && isAlive()) {
            combatDimension = getLevel().dimension().location().toString(); attackCooldown = 60; stunSchedule |= 1L << 59;
            entityData.set(COOLDOWN_VISIBLE, true); entityData.set(COOLDOWN_AMBIENT, true);
            addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1, true, true));
            if (getLevel() instanceof ServerLevel server) ServerEndTickTasks.schedule(server, getUUID());
            ThermalShockReforged.LOGGER.debug("Mangler stun armed: entity={}, summoned={}, pendingEndTickSlots={}", getUUID(), this instanceof SummonedManglerEntity, Long.bitCount(stunSchedule));
            if (!(this instanceof SummonedManglerEntity)) { var look = getLookAngle(); double recoil = 0.6 * net.minecraft.util.Mth.clamp(1 - getAttributeValue(Attributes.KNOCKBACK_RESISTANCE), 0, 1); setDeltaMovement(-look.x * recoil, 0, -look.z * recoil); hasImpulse = true; }
        }
        return (this instanceof SummonedManglerEntity || !"inFire".equals(source.getMsgId())) && super.hurt(source, amount);
    }
    @Override
    public void tick() {
        if (!getLevel().isClientSide) {
            if (resumeStun) { if (stunnedAnimation) setAnimation("stunned"); resumeStun = false; }
            if (!combatDimension.isEmpty() && !combatDimension.equals(getLevel().dimension().location().toString())) { attackCooldown = 0; stunSchedule = 0; entityData.set(COOLDOWN_VISIBLE, false); setAnimation("empty"); combatDimension = getLevel().dimension().location().toString(); }
            if (attackCooldown > 0 && --attackCooldown == 0) entityData.set(COOLDOWN_VISIBLE, false);
            if (stunSchedule != 0 && getLevel() instanceof ServerLevel server) ServerEndTickTasks.schedule(server, getUUID());
        }
        super.tick();
    }
    @Override public void onAddedToWorld() {
        super.onAddedToWorld();
        if (stunSchedule != 0 && getLevel() instanceof ServerLevel server) ServerEndTickTasks.schedule(server, getUUID());
    }
    @Override public void endTick(ServerLevel server) {
        if (isRemoved() || stunSchedule == 0) return;
        if (!combatDimension.isEmpty() && !combatDimension.equals(server.dimension().location().toString())) { attackCooldown = 0; stunSchedule = 0; entityData.set(COOLDOWN_VISIBLE, false); setAnimation("empty"); combatDimension = server.dimension().location().toString(); return; }
        boolean completed = (stunSchedule & 1L) != 0;
        stunSchedule >>>= 1;
        if (completed && stunSchedule == 0) setAnimation("empty");
        if (stunSchedule != 0) ServerEndTickTasks.schedule(server, getUUID());
    }
    @Override
    protected void tickEffects() {
        if (!getLevel().isClientSide || !entityData.get(COOLDOWN_VISIBLE)) { super.tickEffects(); return; }
        boolean ambient = entityData.get(COOLDOWN_AMBIENT);
        for (var effect : new java.util.ArrayList<>(getActiveEffects())) {
            boolean active = effect.tick(this, () -> onEffectUpdated(effect, true, null));
            if (active && effect.getDuration() % 600 == 0) onEffectUpdated(effect, false, null);
            if (effect.isVisible() && !effect.isAmbient()) ambient = false;
        }
        boolean emit = isInvisible() ? random.nextInt(15) == 0 : random.nextBoolean();
        if (ambient) emit &= random.nextInt(5) == 0;
        if (emit) LegacyEffectParticles.emit(this, -1, 2, null, ambient);
    }
    @Override
    public SoundEvent getAmbientSound() { return SoundEvents.VEX_AMBIENT; }
    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.VEX_HURT; }
    @Override
    protected SoundEvent getDeathSound() { return SoundEvents.VEX_DEATH; }
    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) { return false; }
    @Override
    protected void checkFallDamage(double distance, boolean ground, net.minecraft.world.level.block.state.BlockState state, net.minecraft.core.BlockPos pos) { }
    @Override
    public void setNoGravity(boolean ignored) { super.setNoGravity(true); }
    @Override
    public void aiStep() { super.aiStep(); setNoGravity(true); }
    @Override
    public void addAdditionalSaveData(CompoundTag tag) { super.addAdditionalSaveData(tag); tag.putString("Texture", texture()); tag.putInt("AttackCooldown", attackCooldown); tag.putLong("StunEndSchedule", stunSchedule); tag.putBoolean("StunAnimation", stunnedAnimation); tag.putString("CombatDimension", combatDimension); tag.putBoolean("CooldownVisible", entityData.get(COOLDOWN_VISIBLE)); tag.putBoolean("CooldownAmbient", entityData.get(COOLDOWN_AMBIENT)); }
    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag); if (tag.contains("Texture")) setTexture(tag.getString("Texture")); attackCooldown = Math.max(0, tag.getInt("AttackCooldown"));
        int legacyRemaining = net.minecraft.util.Mth.clamp(tag.getInt("StunRemaining"), 0, 60);
        stunSchedule = tag.contains("StunEndSchedule") ? tag.getLong("StunEndSchedule") & 0x0fffffffffffffffL : legacyRemaining > 0 ? 1L << (legacyRemaining - 1) : 0;
        stunnedAnimation = tag.contains("StunAnimation") ? tag.getBoolean("StunAnimation") : stunSchedule != 0;
        combatDimension = tag.getString("CombatDimension"); entityData.set(COOLDOWN_VISIBLE, attackCooldown > 0 && tag.getBoolean("CooldownVisible")); entityData.set(COOLDOWN_AMBIENT, tag.getBoolean("CooldownAmbient")); resumeStun = stunnedAnimation;
    }
    @Override
    public void registerControllers(AnimationData controllers) {
        var procedure = new ClipController<>(this, "procedure", 4, state -> PlayState.STOP).triggerableAnim("boost", new AnimationBuilder().playOnce("boost")).triggerableAnim("stunned", new AnimationBuilder().playOnce("stunned")).triggerableAnim("chase", new AnimationBuilder().playOnce("chase")).triggerableAnim("chaseloop", new AnimationBuilder().playOnce("chaseloop"));
        controllers.addAnimationController(new ClipController<>(this, "movement", 4, state -> procedure.isPlayingTriggeredAnimation() ? PlayState.STOP : ClipController.play(state, new AnimationBuilder().loop(isAggressive() && state.isMoving() ? "chaseloop" : "idle")))); controllers.addAnimationController(procedure);
    }
    @Override
    public AnimationFactory getFactory() { return animations; }
}
