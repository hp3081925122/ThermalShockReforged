package com.hp.thermalshockreforged.entity.weaponcore;
import com.hp.thermalshockreforged.backport.AttackGoal;

import com.hp.thermalshockreforged.animation.GeoEntity;
import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.util.GeckoLibUtil;

import com.hp.thermalshockreforged.world.timing.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

public final class FlareGunCoreEntity extends PathfinderMob implements GeoEntity, ServerEndTickTask {
    private static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(FlareGunCoreEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Boolean> LANDED = SynchedEntityData.defineId(FlareGunCoreEntity.class, EntityDataSerializers.BOOLEAN);
    private final AnimationFactory animations = GeckoLibUtil.createFactory(this);
    private int remaining = 120;
    private boolean initialized = true;
    private boolean deathHandled;
    public FlareGunCoreEntity(EntityType<? extends FlareGunCoreEntity> type, Level level) {
        super(type, level);
        xpReward = 0;
        setCustomName(Component.translatable("entity.thermal_shock_reforged.flare_gun_core.prompt"));
        setCustomNameVisible(true);
    }
    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0).add(Attributes.MAX_HEALTH, 1).add(Attributes.ARMOR, 0)
                .add(Attributes.ATTACK_DAMAGE, 0).add(Attributes.FOLLOW_RANGE, 16).add(net.minecraftforge.common.ForgeMod.STEP_HEIGHT_ADDITION.get(), (0) - 0.6F);
    }
    @Override protected void defineSynchedData() { super.defineSynchedData(); entityData.define(TEXTURE, "flare_core"); entityData.define(LANDED, false); }
    public String texture() { return entityData.get(TEXTURE); }
    public void setTexture(String texture) { entityData.set(TEXTURE, texture); }
    @Override protected void registerGoals() {
        goalSelector.addGoal(1, new AttackGoal(this, 1.2, false) { @Override protected boolean canPerformAttack(LivingEntity target) { return isTimeToAttack() && isWithinMeleeAttackRange(target); } });
        goalSelector.addGoal(2, new RandomStrollGoal(this, 1));
        targetSelector.addGoal(3, new HurtByTargetGoal(this));
        goalSelector.addGoal(4, new RandomLookAroundGoal(this));
        goalSelector.addGoal(5, new FloatGoal(this));
    }
    @Override public boolean isWithinMeleeAttackRange(LivingEntity target) { return distanceToSqr(target) <= getBbWidth() * getBbWidth() + target.getBbWidth(); }
    @Override public boolean hurt(DamageSource source, float amount) { return !"fall".equals(source.getMsgId()) && super.hurt(source, amount); }
    @Override public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        if (!getLevel().isClientSide) entityData.set(LANDED, true);
        return super.causeFallDamage(distance, multiplier, source);
    }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.ANVIL_BREAK; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.ANVIL_BREAK; }
    @Override public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason, SpawnGroupData data, net.minecraft.nbt.CompoundTag spawnTag) {
        var result = super.finalizeSpawn(level, difficulty, reason, data, spawnTag);
        initialized = true; remaining = 120;
        addEffect(new MobEffectInstance(MobEffects.GLOWING, 9000, 1, false, false));
        return result;
    }
    @Override public void onAddedToWorld() { super.onAddedToWorld(); if (initialized && getLevel() instanceof ServerLevel server) ServerEndTickTasks.schedule(server, getUUID()); }
    @Override public void tick() {
        super.tick();
        if (initialized && !isRemoved() && getLevel() instanceof ServerLevel server) ServerEndTickTasks.schedule(server, getUUID());
    }
    @Override public void endTick(ServerLevel level) { if (initialized && !isRemoved() && --remaining <= 0) discard(); }
    @Override public void die(DamageSource source) {
        super.die(source);
        if (!dead || deathHandled || !(getLevel() instanceof ServerLevel server)) return;
        deathHandled = true;
        if (source.getEntity() == null) return;
        var origin = position();
        discard();
        CoreDetonation.submit(server, getUUID(), origin, source.getEntity());
    }
    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag); tag.putString("Texture", texture()); tag.putBoolean("FlareCoreLanded", entityData.get(LANDED));
        tag.putBoolean("FlareCoreInitialized", initialized); tag.putInt("FlareCoreRemaining", remaining); tag.putBoolean("FlareCoreDeathHandled", deathHandled);
    }
    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Texture") && tag.getString("Texture").matches("[a-z0-9_./-]+")) setTexture(tag.getString("Texture"));
        entityData.set(LANDED, tag.getBoolean("FlareCoreLanded")); initialized = !tag.contains("FlareCoreInitialized") || tag.getBoolean("FlareCoreInitialized");
        remaining = tag.contains("FlareCoreRemaining") ? net.minecraft.util.Mth.clamp(tag.getInt("FlareCoreRemaining"), 0, 120) : 120; deathHandled = tag.getBoolean("FlareCoreDeathHandled");
    }
    @Override public void registerControllers(AnimationData controllers) {
        controllers.addAnimationController(new ClipController<>(this, "movement", 4, state -> entityData.get(LANDED) ? PlayState.STOP : ClipController.play(state, new AnimationBuilder().loop("0"))));
        controllers.addAnimationController(new ClipController<>(this, "procedure", 4, state -> entityData.get(LANDED) ? ClipController.play(state, new AnimationBuilder().playAndHold("1")) : PlayState.STOP));
    }
    @Override public AnimationFactory getFactory() { return animations; }
}
