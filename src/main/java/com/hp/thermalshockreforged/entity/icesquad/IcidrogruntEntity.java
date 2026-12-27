package com.hp.thermalshockreforged.entity.icesquad;
import com.hp.thermalshockreforged.backport.AttackGoal;

import com.hp.thermalshockreforged.animation.GeoEntity;
import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.util.GeckoLibUtil;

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
import java.util.UUID;

public final class IcidrogruntEntity extends Monster implements GeoEntity {
    private static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(IcidrogruntEntity.class, EntityDataSerializers.STRING);
    private final AnimationFactory animations = GeckoLibUtil.createFactory(this);
    private boolean experiencePending;
    private UUID experienceAttacker;

    public IcidrogruntEntity(EntityType<? extends IcidrogruntEntity> type, Level level) { super(type, level); xpReward = 5; refreshDimensions(); }
    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.2).add(Attributes.MAX_HEALTH, 8).add(Attributes.ARMOR, 1)
                .add(Attributes.ATTACK_DAMAGE, 2).add(Attributes.FOLLOW_RANGE, 8).add(net.minecraftforge.common.ForgeMod.STEP_HEIGHT_ADDITION.get(), (0.6) - 0.6F);
    }
    @Override protected void defineSynchedData() { super.defineSynchedData(); entityData.define(TEXTURE, "icidrosentinel"); }
    public String texture() { return entityData.get(TEXTURE); }
    public void setTexture(String texture) { entityData.set(TEXTURE, texture); }
    public void setAnimation(String animation) { if (!"undefined".equals(animation) && !"empty".equals(animation)) triggerAnim("procedure", animation); }
    @Override public EntityDimensions getDimensions(Pose pose) { return super.getDimensions(pose).scale(0.9F); }
    @Override protected float getStandingEyeHeight(Pose pose, EntityDimensions dimensions) { return 0.9F; }
    @Override protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(1, new AttackGoal(this, 1.8, true) {
            @Override protected boolean canPerformAttack(LivingEntity target) { return isTimeToAttack() && distanceToSqr(target) <= 2.25; }
        });
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true, true));
        goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 12));
        targetSelector.addGoal(4, new HurtByTargetGoal(this).setAlertOthers());
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1));
        goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        goalSelector.addGoal(7, new BreakDoorGoal(this, difficulty -> true));
    }
    @Override public boolean hurt(DamageSource source, float amount) { return !"drown".equals(source.getMsgId()) && super.hurt(source, amount); }
    @Override public SoundEvent getAmbientSound() { return SoundEvents.STRAY_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.STRAY_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.STRAY_DEATH; }
    @Override protected void playStepSound(BlockPos pos, BlockState state) { playSound(SoundEvents.STRAY_STEP, 0.15F, 1); }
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
        super.addAdditionalSaveData(tag); tag.putString("Texture", texture()); tag.putBoolean("GruntExperiencePending", experiencePending);
        if (experienceAttacker != null) tag.putUUID("GruntExperienceAttacker", experienceAttacker);
    }
    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag); if (tag.contains("Texture")) setTexture(tag.getString("Texture"));
        experiencePending = tag.getBoolean("GruntExperiencePending"); experienceAttacker = tag.hasUUID("GruntExperienceAttacker") ? tag.getUUID("GruntExperienceAttacker") : null;
    }
    @Override public void registerControllers(AnimationData controllers) {
        var procedure = new ClipController<>(this, "procedure", 4, state -> PlayState.STOP)
                .triggerableAnim("walk", new AnimationBuilder().playOnce("walk")).triggerableAnim("idle", new AnimationBuilder().playOnce("idle")).triggerableAnim("hurt", new AnimationBuilder().playOnce("hurt"));
        controllers.addAnimationController(new ClipController<>(this, "movement", 4, state -> {
            if (procedure.isPlayingTriggeredAnimation()) return PlayState.STOP;
            if (state.isMoving() || state.getLimbSwingAmount() <= -0.15F || state.getLimbSwingAmount() >= 0.15F) return ClipController.play(state, new AnimationBuilder().loop("walk"));
            return isDeadOrDying() ? ClipController.play(state, new AnimationBuilder().playOnce("hurt")) : ClipController.play(state, new AnimationBuilder().loop("idle"));
        }));
        controllers.addAnimationController(procedure);
    }
    @Override public AnimationFactory getFactory() { return animations; }
}
