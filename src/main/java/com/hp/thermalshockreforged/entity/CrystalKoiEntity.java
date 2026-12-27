package com.hp.thermalshockreforged.entity;

import com.hp.thermalshockreforged.animation.GeoEntity;
import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.util.GeckoLibUtil;

import com.hp.thermalshockreforged.content.MaterialContent;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraftforge.common.ForgeMod;

public final class CrystalKoiEntity extends PathfinderMob implements GeoEntity {
    private static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(CrystalKoiEntity.class, EntityDataSerializers.STRING);
    private static final AnimationBuilder SWIM = new AnimationBuilder().loop("swim");
    private static final AnimationBuilder IDLE = new AnimationBuilder().loop("idle");
    private final AnimationFactory animations = GeckoLibUtil.createFactory(this);

    public CrystalKoiEntity(EntityType<? extends CrystalKoiEntity> type, Level level) {
        super(type, level);
        xpReward = 1;
        setPathfindingMalus(BlockPathTypes.WATER, 0);
        moveControl = new PassiveSwimMoveControl(this);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 1).add(Attributes.MAX_HEALTH, 4).add(Attributes.ARMOR, 4).add(Attributes.ATTACK_DAMAGE, 0).add(Attributes.FOLLOW_RANGE, 16).add(net.minecraftforge.common.ForgeMod.STEP_HEIGHT_ADDITION.get(), (0.6) - 0.6F).add(ForgeMod.SWIM_SPEED.get(), 1);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(TEXTURE, "crystalkoi");
    }

    public String texture() {
        return entityData.get(TEXTURE);
    }

    public void setTexture(String texture) {
        entityData.set(TEXTURE, texture);
    }

    public void setAnimation(String animation) {
        triggerAnim("procedure", animation);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new WaterBoundPathNavigation(this, level);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new PanicGoal(this, 1.2));
        goalSelector.addGoal(2, new RandomSwimmingGoal(this, 1, 40));
    }

    @Override
    public SoundEvent getAmbientSound() {
        return SoundEvents.COD_AMBIENT;
    }

    @Override
    protected void playStepSound(BlockPos position, BlockState state) {
        playSound(SoundEvents.COD_FLOP, 0.15F, 1);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.COD_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.COD_DEATH;
    }

    @Override
    public boolean hurt(DamageSource source, float damage) {
        return !"drown".equals(source.getMsgId()) && super.hurt(source, damage);
    }

    @Override
    public boolean checkSpawnObstruction(LevelReader level) {
        return level.isUnobstructed(this);
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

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
        controllers.addAnimationController(new ClipController<>(this, "movement", 4, state -> ClipController.play(state, isInWaterOrBubble() ? SWIM : IDLE)));
        controllers.addAnimationController(new ClipController<>(this, "procedure", 4, state -> PlayState.STOP)
                .triggerableAnim("swim", new AnimationBuilder().playOnce("swim"))
                .triggerableAnim("idle", new AnimationBuilder().playOnce("idle")));
    }

    @Override
    public AnimationFactory getFactory() {
        return animations;
    }
}
