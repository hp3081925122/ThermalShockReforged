package com.hp.thermalshockreforged.entity.growth;

import com.hp.thermalshockreforged.animation.GeoEntity;
import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.util.GeckoLibUtil;

import com.hp.thermalshockreforged.content.growth.GrowthContent;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.*;

public final class GelshooterEntity extends PathfinderMob implements RangedAttackMob,GeoEntity {
    private static final byte SHOOT_EVENT=120;
    private static final EntityDataAccessor<Boolean> SHOOT=SynchedEntityData.defineId(GelshooterEntity.class,EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<String> ANIMATION=SynchedEntityData.defineId(GelshooterEntity.class,EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> TEXTURE=SynchedEntityData.defineId(GelshooterEntity.class,EntityDataSerializers.STRING);
    private final AnimationFactory animations=GeckoLibUtil.createFactory(this);
    public String animationprocedure="empty";
    private String previousAnimation="empty";
    private boolean swinging;
    private boolean shootAnimationRequested;
    private long lastSwing;
    public GelshooterEntity(EntityType<? extends GelshooterEntity> type,Level level) { super(type,level); xpReward=0; setPersistenceRequired(); }
    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED,0).add(Attributes.MAX_HEALTH,10).add(Attributes.ARMOR,0).add(Attributes.ATTACK_DAMAGE,3)
                .add(Attributes.FOLLOW_RANGE,64).add(Attributes.KNOCKBACK_RESISTANCE,1).add(net.minecraftforge.common.ForgeMod.STEP_HEIGHT_ADDITION.get(), (.6) - 0.6F);
    }
    @Override protected void defineSynchedData() { super.defineSynchedData(); entityData.define(SHOOT,false); entityData.define(ANIMATION,"undefined"); entityData.define(TEXTURE,"gelshooter"); }
    public String texture() { return entityData.get(TEXTURE); }
    public void setTexture(String texture) { entityData.set(TEXTURE,texture); }
    public String getSyncedAnimation() { return entityData.get(ANIMATION); }
    public void setAnimation(String animation) { entityData.set(ANIMATION,animation); }
    @Override protected void registerGoals() {
        super.registerGoals();
        targetSelector.addGoal(1,new NearestAttackableTargetGoal<>(this,Monster.class,false,true));
        goalSelector.addGoal(2,new RandomLookAroundGoal(this));
        goalSelector.addGoal(1,new RangedAttackGoal(this,1.25,40,10) {
            @Override public boolean canContinueToUse() { return canUse(); }
            @Override public void tick() { entityData.set(SHOOT,false); super.tick(); }
            @Override public void stop() { super.stop(); entityData.set(SHOOT,false); }
        });
    }
    @Override public void performRangedAttack(LivingEntity target,float distanceFactor) {
        if(!(getLevel() instanceof ServerLevel server))return;
        entityData.set(SHOOT,true);
        server.broadcastEntityEvent(this,SHOOT_EVENT);
        GelshooterBulletEntity.shoot(this,target);
    }
    @Override public void handleEntityEvent(byte event) {
        if(event==SHOOT_EVENT)shootAnimationRequested=true;
        else super.handleEntityEvent(event);
    }
    @Override public boolean removeWhenFarAway(double distance) { return false; }
    @Override public boolean hurt(DamageSource source,float amount) { return !"fall".equals(source.getMsgId())&&super.hurt(source,amount); }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.GENERIC_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.GENERIC_DEATH; }
    @Override public SpawnGroupData finalizeSpawn(ServerLevelAccessor level,DifficultyInstance difficulty,MobSpawnType reason,SpawnGroupData group, net.minecraft.nbt.CompoundTag spawnTag) {
        var result=super.finalizeSpawn(level,difficulty,reason,group, spawnTag);
        if (level instanceof ServerLevel server) server.sendParticles(ParticleTypes.POOF,getX(),getY(),getZ(),5,.1,.1,.1,.1);
        return result;
    }
    @Override public void addAdditionalSaveData(CompoundTag tag) { super.addAdditionalSaveData(tag); tag.putString("Texture",texture()); }
    @Override public void readAdditionalSaveData(CompoundTag tag) { super.readAdditionalSaveData(tag); setPersistenceRequired(); if(tag.contains("Texture"))setTexture(tag.getString("Texture")); }
    @Override public void aiStep() { super.aiStep(); updateSwingTime(); }
    @Override public void registerControllers(AnimationData controllers) {
        controllers.addAnimationController(new ClipController<>(this,"movement",4,state->animationprocedure.equals("empty")?ClipController.play(state, new AnimationBuilder().loop("0")):PlayState.STOP));
        controllers.addAnimationController(new ClipController<>(this,"attacking",4,state->{
            if(getAttackAnim(state.getPartialTick())>0&&!swinging) { swinging=true; lastSwing=getLevel().getGameTime(); }
            if(swinging&&lastSwing+7<=getLevel().getGameTime())swinging=false;
            if((shootAnimationRequested||swinging||entityData.get(SHOOT))&&state.getController().getAnimationState()==software.bernie.geckolib3.core.AnimationState.Stopped) {
                shootAnimationRequested=false;
                state.getController().markNeedsReload();
                return ClipController.play(state, new AnimationBuilder().playOnce("shoot"));
            }
            return PlayState.CONTINUE;
        }));
        controllers.addAnimationController(new ClipController<>(this,"procedure",4,state->{
            if((!animationprocedure.equals("empty")&&state.getController().getAnimationState()==software.bernie.geckolib3.core.AnimationState.Stopped)||(!animationprocedure.equals(previousAnimation)&&!animationprocedure.equals("empty"))) {
                if(!animationprocedure.equals(previousAnimation))state.getController().markNeedsReload();
                state.getController().setAnimation(new AnimationBuilder().playOnce(animationprocedure));
                if(state.getController().getAnimationState()==software.bernie.geckolib3.core.AnimationState.Stopped) { animationprocedure="empty"; state.getController().markNeedsReload(); }
            } else if(animationprocedure.equals("empty")) { previousAnimation="empty"; return PlayState.STOP; }
            previousAnimation=animationprocedure;
            return PlayState.CONTINUE;
        }));
    }
    @Override public AnimationFactory getFactory() { return animations; }
}
