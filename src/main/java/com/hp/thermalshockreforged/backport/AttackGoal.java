package com.hp.thermalshockreforged.backport;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;

public class AttackGoal extends MeleeAttackGoal {
    public AttackGoal(PathfinderMob mob, double speed, boolean followUnseen) {
        super(mob, speed, followUnseen);
    }

    protected boolean canPerformAttack(LivingEntity target) {
        return isTimeToAttack() && mob.distanceToSqr(target) <= getAttackReachSqr(target) && mob.getSensing().hasLineOfSight(target);
    }

    @Override protected void checkAndPerformAttack(LivingEntity target, double distance) {
        if (!canPerformAttack(target)) return;
        resetAttackCooldown();
        mob.swing(InteractionHand.MAIN_HAND);
        mob.doHurtTarget(target);
    }
}
