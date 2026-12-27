package com.hp.thermalshockreforged.entity.bio;

import com.hp.thermalshockreforged.content.status.StatusContent;
import com.hp.thermalshockreforged.entity.base.AnimatedMonsterEntity;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.*;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.state.BlockState;

public final class MistakeEntity extends AnimatedMonsterEntity {
    public MistakeEntity(EntityType<? extends MistakeEntity> type, Level level) { super(type, level, "mistake", 10); }

    @Override protected void registerGoals() {
        goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.5, false));
        targetSelector.addGoal(2, new HurtByTargetGoal(this));
        goalSelector.addGoal(3, new RandomStrollGoal(this, .8));
        goalSelector.addGoal(4, new RandomLookAroundGoal(this));
        goalSelector.addGoal(5, new LeapAtTargetGoal(this, .7F));
        targetSelector.addGoal(6, new NearestAttackableTargetGoal<>(this, Player.class, false, false));
    }
    @Override public boolean isWithinMeleeAttackRange(LivingEntity target) {
        return target != null && target.isAlive() && distanceToSqr(target) <= getBbWidth() * getBbWidth() + target.getBbWidth();
    }
    @Override protected List<String> procedureAnimations() { return List.of("attack"); }
    private boolean attackInProgress;

    public void updateAttackAnimation(boolean swinging, boolean hasClip) {
        if (swinging && !attackInProgress && hasClip) triggerProcedure("attack");
        attackInProgress = swinging;
    }

    @Override public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason, SpawnGroupData group, net.minecraft.nbt.CompoundTag spawnTag) {
        var result = super.finalizeSpawn(level, difficulty, reason, group, spawnTag);
        addEffect(new MobEffectInstance(StatusContent.INFECTED.get(), 40));
        return result;
    }
    @Override protected SoundEvent getAmbientSound() { return SoundEvents.SPIDER_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.SPIDER_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.SPIDER_DEATH; }
    @Override protected void playStepSound(BlockPos pos, BlockState state) { playSound(SoundEvents.SPIDER_STEP, .15F, 1); }
}
