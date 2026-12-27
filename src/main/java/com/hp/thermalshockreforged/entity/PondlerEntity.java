package com.hp.thermalshockreforged.entity;

import com.hp.thermalshockreforged.animation.GeoEntity;
import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.util.GeckoLibUtil;

import net.minecraft.core.BlockPos;

import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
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

public final class PondlerEntity extends PathfinderMob implements GeoEntity {
    private static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(PondlerEntity.class, EntityDataSerializers.STRING);
    private static final AnimationBuilder WATER_IDLE = new AnimationBuilder().loop("idle");
    private static final AnimationBuilder LAND_IDLE = new AnimationBuilder().loop("landidle");
    private final AnimationFactory animations = GeckoLibUtil.createFactory(this);
    private int jumpCooldown;

    public PondlerEntity(EntityType<? extends PondlerEntity> type, Level level) {
        super(type, level);
        xpReward = 2;
        setPathfindingMalus(BlockPathTypes.WATER, 0);
        moveControl = new PassiveSwimMoveControl(this);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 1).add(Attributes.MAX_HEALTH, 2).add(Attributes.ARMOR, 0).add(Attributes.ATTACK_DAMAGE, 0).add(Attributes.FOLLOW_RANGE, 16).add(net.minecraftforge.common.ForgeMod.STEP_HEIGHT_ADDITION.get(), (0.6) - 0.6F).add(ForgeMod.SWIM_SPEED.get(), 1);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(TEXTURE, "green_pondler");
    }

    public String texture() {
        return entityData.get(TEXTURE);
    }

    public void setTexture(String texture) {
        entityData.set(TEXTURE, "orange_pondler".equals(texture) ? "orange_pondler" : "green_pondler");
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
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason, SpawnGroupData group, net.minecraft.nbt.CompoundTag spawnTag) {
        SpawnGroupData result = super.finalizeSpawn(level, difficulty, reason, group, spawnTag);
        setTexture(random.nextDouble() < 0.5 ? "orange_pondler" : "green_pondler");
        return result;
    }

    @Override
    public void baseTick() {
        super.baseTick();
        if (getLevel().isClientSide || !isAlive()) return;
        if (jumpCooldown > 0) jumpCooldown--;
        if (jumpCooldown > 0 || getLevel().getBlockState(blockPosition().below()).canOcclude()) return;
        if (getLevel().getBlockState(blockPosition()).is(Blocks.AIR)) {
            var look = getLookAngle();
            setDeltaMovement(look.x * 0.2, 1, look.z * 0.2);
            jumpCooldown = (int) Math.round(80 + random.nextDouble() * 220);
            setAnimation("jump");
        } else {
            setDeltaMovement(0, 0.5, 0);
        }
        hasImpulse = true;
    }

    @Override
    protected float getDamageAfterMagicAbsorb(DamageSource source, float damage) {
        if (!getLevel().getBlockState(blockPosition()).is(Blocks.AIR) && !source.isBypassMagic() && !source.equals(net.minecraft.world.damagesource.DamageSource.OUT_OF_WORLD)) {
            if (Float.isFinite(damage) && damage > 0) {
                if (damage < 3.4028235E37F && source.getEntity() instanceof net.minecraft.server.level.ServerPlayer player) {
                    player.awardStat(net.minecraft.stats.Stats.DAMAGE_DEALT_RESISTED, Math.round(damage * 10));
                }
            }
            return 0;
        }
        return super.getDamageAfterMagicAbsorb(source, damage);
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
        if (!getLevel().getBlockState(blockPosition()).is(Blocks.AIR)) {
            var look = getLookAngle();
            setDeltaMovement(look.x, 0, look.z);
            hasImpulse = true;
        }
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
        tag.putInt("PondlerJumpCooldown", jumpCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Texture")) setTexture(tag.getString("Texture"));
        jumpCooldown = Math.max(0, Math.min(300, tag.getInt("PondlerJumpCooldown")));
    }

    @Override
    public void registerControllers(AnimationData controllers) {
        var procedure = new ClipController<>(this, "procedure", 4, state -> PlayState.STOP)
                .triggerableAnim("jump", new AnimationBuilder().playOnce("jump"))
                .triggerableAnim("landidle", new AnimationBuilder().playOnce("landidle"))
                .triggerableAnim("idle", new AnimationBuilder().playOnce("idle"));
        controllers.addAnimationController(new ClipController<>(this, "movement", 4, state -> procedure.isPlayingTriggeredAnimation()
                ? PlayState.STOP : ClipController.play(state, isInWaterOrBubble() ? WATER_IDLE : LAND_IDLE)));
        controllers.addAnimationController(procedure);
    }

    @Override
    public AnimationFactory getFactory() {
        return animations;
    }
}
