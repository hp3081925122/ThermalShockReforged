package com.hp.thermalshockreforged.entity.fauna;

import com.hp.thermalshockreforged.animation.GeoEntity;
import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.util.GeckoLibUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;

import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.ai.navigation.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraftforge.common.ForgeMod;

public final class FlareEntity extends Monster implements GeoEntity {
    private static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(FlareEntity.class, EntityDataSerializers.STRING);
    private final AnimationFactory animations = GeckoLibUtil.createFactory(this);

    public FlareEntity(EntityType<? extends FlareEntity> type, Level level) {
        super(type, level);
        xpReward = 3;

    }

    public static AttributeSupplier.Builder createAttributes() { return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.25).add(Attributes.MAX_HEALTH, 12).add(Attributes.ARMOR, 2).add(Attributes.ATTACK_DAMAGE, 3).add(Attributes.FOLLOW_RANGE, 32).add(net.minecraftforge.common.ForgeMod.STEP_HEIGHT_ADDITION.get(), (0.6) - 0.6F).add(Attributes.ATTACK_KNOCKBACK, 0.1); }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(TEXTURE, "flare25");
    }

    public String texture() { return entityData.get(TEXTURE); }

    public void setTexture(String texture) { entityData.set(TEXTURE, texture); }

    public void setAnimation(String animation) { triggerAnim("movement", animation); }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new FaunaMeleeGoal(this, -1));
        goalSelector.addGoal(2, new RandomStrollGoal(this, 0.8));
        targetSelector.addGoal(3, new HurtByTargetGoal(this));
        goalSelector.addGoal(4, new RandomLookAroundGoal(this));
        targetSelector.addGoal(5, new NearestAttackableTargetGoal<>(this, Player.class, false, false));
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.WOLF_HURT; }

    @Override
    protected SoundEvent getDeathSound() { return SoundEvents.WOLF_DEATH; }

    @Override
    public boolean hurt(DamageSource source, float amount) { return !"inFire".equals(source.getMsgId()) && super.hurt(source, amount); }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("Texture", texture());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Texture")) setTexture(tag.getString("Texture"));
    }

    @Override
    public void registerControllers(AnimationData controllers) {
        controllers.addAnimationController(new ClipController<>(this, "movement", 4, state -> {
            return ClipController.play(state, new AnimationBuilder().loop(state.isMoving() || Math.abs(state.getLimbSwingAmount()) >= 0.15F ? "walk" : isShiftKeyDown() ? "stunned" : "idle"));
        })
                .triggerableAnim("walk", new AnimationBuilder().playOnce("walk"))
                .triggerableAnim("idle", new AnimationBuilder().playOnce("idle"))
                .triggerableAnim("stunned", new AnimationBuilder().playOnce("stunned")));
    }

    @Override
    public AnimationFactory getFactory() { return animations; }
}
