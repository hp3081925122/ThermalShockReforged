package com.hp.thermalshockreforged.entity.spore;
import com.hp.thermalshockreforged.backport.AttackGoal;

import com.hp.thermalshockreforged.animation.GeoEntity;
import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.util.GeckoLibUtil;

import com.hp.thermalshockreforged.content.status.StatusContent;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.navigation.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.sounds.*;

public final class BlightedSporeEntity extends Monster implements GeoEntity {
    private static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(BlightedSporeEntity.class, EntityDataSerializers.STRING);
    private final AnimationFactory animations = GeckoLibUtil.createFactory(this);
    public BlightedSporeEntity(EntityType<? extends BlightedSporeEntity> type, Level level) {
        super(type, level);
        xpReward = 1;
        moveControl = new FlyingMoveControl(this, 10, true);
    }
    public static AttributeSupplier.Builder createAttributes() { return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.5).add(Attributes.MAX_HEALTH, 1).add(Attributes.ARMOR, 0).add(Attributes.ATTACK_DAMAGE, 1).add(Attributes.FOLLOW_RANGE, 16).add(net.minecraftforge.common.ForgeMod.STEP_HEIGHT_ADDITION.get(), (0.6) - 0.6F).add(Attributes.FLYING_SPEED, 0.5); }
    @Override
    protected void defineSynchedData() { super.defineSynchedData(); entityData.define(TEXTURE, "blighted_spore"); }
    public String texture() { return entityData.get(TEXTURE); }
    public void setTexture(String value) { entityData.set(TEXTURE, value); }
    public void setAnimation(String value) { triggerAnim("procedure", value); }
    @Override
    protected PathNavigation createNavigation(Level level) { return new FlyingPathNavigation(this, level); }
    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new AttackGoal(this, 1.2, false) { @Override protected boolean canPerformAttack(LivingEntity target) { return isTimeToAttack() && isWithinMeleeAttackRange(target); } });
        goalSelector.addGoal(2, new RandomStrollGoal(this, 0.8, 20) { @Override protected Vec3 getPosition() { return position().add((random.nextFloat() * 2 - 1) * 16, (random.nextFloat() * 2 - 1) * 16, (random.nextFloat() * 2 - 1) * 16); } });
        goalSelector.addGoal(3, new RandomLookAroundGoal(this));
    }
    @Override
    public boolean isWithinMeleeAttackRange(LivingEntity target) { return distanceToSqr(target) <= getBbWidth() * getBbWidth() + target.getBbWidth(); }
    @Override
    public void baseTick() {
        super.baseTick();
        if (getLevel().isClientSide || !isAlive()) return;
        Player nearest = getLevel().getNearestPlayer(getX(), getY(), getZ(), 5, true);
        if (nearest == null) return;
        lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.FEET, nearest.position());
        yBodyRot = getYRot(); yHeadRot = getYRot();
        setDeltaMovement(getLookAngle());
    }
    @Override
    public void playerTouch(Player player) {
        super.playerTouch(player);
        if (getLevel().isClientSide || !isAlive() || player.isCreative() || player.isSpectator()) return;
        player.addEffect(new MobEffectInstance(StatusContent.INFECTED.get(), 360, 0));
        if (random.nextDouble() < 0.3) getLevel().playSound(null, blockPosition(), SoundEvents.SLIME_HURT, SoundSource.NEUTRAL, 1, 5);
    }
    @Override
    public SoundEvent getAmbientSound() { return SoundEvents.CONDUIT_AMBIENT; }
    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.SCULK_CATALYST_BREAK; }
    @Override
    protected SoundEvent getDeathSound() { return SoundEvents.SCULK_CATALYST_BREAK; }
    @Override
    public boolean hurt(DamageSource source, float amount) { return !"inFire".equals(source.getMsgId()) && !"fall".equals(source.getMsgId()) && super.hurt(source, amount); }
    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) { return false; }
    @Override
    protected void checkFallDamage(double distance, boolean ground, net.minecraft.world.level.block.state.BlockState state, net.minecraft.core.BlockPos pos) { }
    @Override
    public void setNoGravity(boolean ignored) { super.setNoGravity(true); }
    @Override
    public void aiStep() { super.aiStep(); setNoGravity(true); }
    @Override
    public void addAdditionalSaveData(CompoundTag tag) { super.addAdditionalSaveData(tag); tag.putString("Texture", texture()); }
    @Override
    public void readAdditionalSaveData(CompoundTag tag) { super.readAdditionalSaveData(tag); if (tag.contains("Texture")) setTexture(tag.getString("Texture")); }
    @Override
    public void registerControllers(AnimationData controllers) {
        var procedure = new ClipController<>(this, "procedure", 4, state -> PlayState.STOP)
                .triggerableAnim("idle", new AnimationBuilder().playOnce("idle"))
                .triggerableAnim("heartattack", new AnimationBuilder().playOnce("heartattack"))
                .triggerableAnim("heartattackloop", new AnimationBuilder().playOnce("heartattackloop"));
        controllers.addAnimationController(new ClipController<>(this, "movement", 4, state -> {
            if (procedure.isPlayingTriggeredAnimation()) return PlayState.STOP;
            if ((state.isMoving() || Math.abs(state.getLimbSwingAmount()) >= 0.15F) && isOnGround()) return ClipController.play(state, new AnimationBuilder().loop("idle"));
            return ClipController.play(state, isDeadOrDying() ? new AnimationBuilder().playOnce("heartattackloop") : new AnimationBuilder().loop("idle"));
        }));
        controllers.addAnimationController(procedure);
    }
    @Override
    public AnimationFactory getFactory() { return animations; }
}
