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

public final class TorpedoEntity extends Monster implements GeoEntity {
    private static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(TorpedoEntity.class, EntityDataSerializers.STRING);
    private final AnimationFactory animations = GeckoLibUtil.createFactory(this);

    public TorpedoEntity(EntityType<? extends TorpedoEntity> type, Level level) {
        super(type, level);
        xpReward = 8;
        setPathfindingMalus(BlockPathTypes.WATER, 0);
        moveControl = new FaunaSwimMoveControl(this);
    }

    public static AttributeSupplier.Builder createAttributes() { return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 1.9).add(Attributes.MAX_HEALTH, 10).add(Attributes.ARMOR, 2).add(Attributes.ATTACK_DAMAGE, 1).add(Attributes.FOLLOW_RANGE, 32).add(net.minecraftforge.common.ForgeMod.STEP_HEIGHT_ADDITION.get(), (0.6) - 0.6F).add(ForgeMod.SWIM_SPEED.get(), 1.9); }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(TEXTURE, "torpedo");
    }

    public String texture() { return entityData.get(TEXTURE); }

    public void setTexture(String texture) { entityData.set(TEXTURE, texture); }

    public void setAnimation(String animation) { triggerAnim("movement", animation); }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new FaunaMeleeGoal(this, 1.44));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false, false));
        goalSelector.addGoal(3, new PanicGoal(this, 1.2));
        goalSelector.addGoal(4, new RandomSwimmingGoal(this, 1, 40));
    }

    @Override
    protected PathNavigation createNavigation(Level level) { return new WaterBoundPathNavigation(this, level); }

    @Override
    public boolean checkSpawnObstruction(LevelReader level) { return level.isUnobstructed(this); }

    @Override
    public boolean isPushedByFluid() { return false; }

    @Override
    public boolean hurt(DamageSource source, float amount) { return !"drown".equals(source.getMsgId()) && super.hurt(source, amount); }

    @Override
    public SoundEvent getAmbientSound() { return SoundEvents.ELDER_GUARDIAN_AMBIENT; }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) { playSound(SoundEvents.ELDER_GUARDIAN_FLOP, 0.15F, 1); }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.ELDER_GUARDIAN_HURT_LAND; }

    @Override
    protected SoundEvent getDeathSound() { return SoundEvents.ELDER_GUARDIAN_DEATH_LAND; }

    @Override
    public boolean doHurtTarget(Entity target) { return false; }

    @Override
    public void playerTouch(Player player) {
        super.playerTouch(player);
        if (!getLevel().isClientSide && !isRemoved()) {
            discard();
            FaunaExplosions.explode(this, 2);
        }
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
        controllers.addAnimationController(new ClipController<>(this, "movement", 4, state -> {
            return ClipController.play(state, new AnimationBuilder().loop(isInWaterOrBubble() ? "swim" : "idle"));
        })
                .triggerableAnim("swim", new AnimationBuilder().playOnce("swim"))
                .triggerableAnim("idle", new AnimationBuilder().playOnce("idle"))
                .triggerableAnim("explode", new AnimationBuilder().playOnce("explode")));
    }

    @Override
    public AnimationFactory getFactory() { return animations; }
}
