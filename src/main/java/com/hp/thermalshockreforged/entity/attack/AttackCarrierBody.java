package com.hp.thermalshockreforged.entity.attack;

import net.minecraft.core.BlockPos;
import net.minecraft.world.damagesource.DamageSource;

import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public abstract class AttackCarrierBody extends PathfinderMob {
    protected AttackCarrierBody(EntityType<? extends AttackCarrierBody> type, Level level) {
        super(type, level); xpReward = 0; setNoGravity(true); moveControl = new FlyingMoveControl(this, 10, true);
    }
    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.FLYING_SPEED, 0.3)
                .add(Attributes.MAX_HEALTH, 1).add(Attributes.ARMOR, 90).add(Attributes.ATTACK_DAMAGE, 3)
                .add(Attributes.FOLLOW_RANGE, 16).add(Attributes.KNOCKBACK_RESISTANCE, 1).add(net.minecraftforge.common.ForgeMod.STEP_HEIGHT_ADDITION.get(), (0.6) - 0.6F);
    }
    @Override protected PathNavigation createNavigation(Level level) { return new FlyingPathNavigation(this, level); }
    @Override public boolean hurt(DamageSource source, float amount) {
        Entity direct = source.getDirectEntity();
        if ("inFire".equals(source.getMsgId()) || direct instanceof AbstractArrow || direct instanceof Player
                || direct instanceof ThrownPotion || direct instanceof AreaEffectCloud || "fall".equals(source.getMsgId())
                || "cactus".equals(source.getMsgId()) || "drown".equals(source.getMsgId()) || "lightningBolt".equals(source.getMsgId())
                || "explosion".equals(source.getMsgId()) || "explosion.player".equals(source.getMsgId()) || "trident".equals(source.getMsgId())
                || "anvil".equals(source.getMsgId()) || "dragonBreath".equals(source.getMsgId()) || "wither".equals(source.getMsgId())
                || "witherSkull".equals(source.getMsgId())) return false;
        return super.hurt(source, amount);
    }
    @Override public boolean ignoreExplosion() { return true; }
    @Override public boolean isPushable() { return false; }
    @Override protected void doPush(Entity entity) { }
    @Override protected void pushEntities() { }
    @Override public boolean causeFallDamage(float distance, float multiplier, DamageSource source) { return false; }
    @Override protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) { }
    @Override public void setNoGravity(boolean ignored) { super.setNoGravity(true); }
    @Override public void aiStep() { super.aiStep(); setNoGravity(true); }
}
