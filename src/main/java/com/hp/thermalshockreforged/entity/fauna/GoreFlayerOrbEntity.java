package com.hp.thermalshockreforged.entity.fauna;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.world.timing.ServerEndTickTask;
import com.hp.thermalshockreforged.world.timing.ServerEndTickTasks;
import net.minecraft.server.level.ServerLevel;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class GoreFlayerOrbEntity extends AbstractArrow implements ItemSupplier, ServerEndTickTask {
    private int remainingTicks = 40;
    private boolean lifetimeStarted;

    public GoreFlayerOrbEntity(EntityType<? extends GoreFlayerOrbEntity> type, Level level) { super(type, level); }

    public GoreFlayerOrbEntity(LivingEntity owner, Level level) {
        super(FaunaEntities.GORE_FLAYER_ORB.get(), owner, level);
    }

    @Override
    public ItemStack getItem() { return new ItemStack(FaunaEntities.item("gore_projectile")); }

    @Override
    protected ItemStack getPickupItem() { return new ItemStack(FaunaEntities.item("gore_projectile")); }

    @Override
    protected void doPostHurtEffects(LivingEntity entity) {
        impactKnockback(entity); super.doPostHurtEffects(entity);
        entity.setArrowCount(entity.getArrowCount() - 1);
    }

    private void impactKnockback(LivingEntity entity) {
        var direction = getDeltaMovement().multiply(1, 0, 1).normalize();
        if (direction.lengthSqr() > 0) entity.knockback(0.6, -direction.x, -direction.z);
    }

    @Override
    public void tick() {
        super.tick();
        setNoGravity(true);
        if (getLevel().isClientSide) getLevel().addParticle(FaunaEntities.WHITE_ORB.get(), getX(), getY(), getZ(), 0, 0, 0);
        if (inGround) discard();
        if (!isRemoved() && getLevel() instanceof ServerLevel server) {
            if (!lifetimeStarted) {
                lifetimeStarted = true;
                ThermalShockReforged.LOGGER.debug("Gore Flayer orb lifetime armed: projectile={}, remainingEndTicks={}", getUUID(), remainingTicks);
            }
            ServerEndTickTasks.schedule(server, getUUID());
        }
    }

    @Override
    public void onAddedToWorld() { super.onAddedToWorld(); if (lifetimeStarted && getLevel() instanceof ServerLevel server) ServerEndTickTasks.schedule(server, getUUID()); }

    @Override
    public void endTick(ServerLevel server) {
        if (isRemoved() || !lifetimeStarted) return;
        if (--remainingTicks <= 0) discard();
        else ServerEndTickTasks.schedule(server, getUUID());
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("RemainingTicks", remainingTicks);
        tag.putBoolean("GoreOrbLifetimeStarted", lifetimeStarted);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        remainingTicks = tag.contains("RemainingTicks") ? net.minecraft.util.Mth.clamp(tag.getInt("RemainingTicks"), 1, 40) : 40;
        lifetimeStarted = tag.contains("GoreOrbLifetimeStarted") ? tag.getBoolean("GoreOrbLifetimeStarted") : tag.contains("RemainingTicks");
    }

    public static GoreFlayerOrbEntity shoot(Level level, LivingEntity owner, float pullingPower) {
        var orb = new GoreFlayerOrbEntity(owner, level);
        var view = owner.getViewVector(1);
        orb.shoot(view.x, view.y, view.z, pullingPower * 0.2F, 0);
        orb.setSilent(true);
        orb.setCritArrow(false);
        orb.setBaseDamage(owner.getAttributeValue(Attributes.ATTACK_DAMAGE) * 5);
        level.addFreshEntity(orb);
        return orb;
    }

    public static GoreFlayerOrbEntity shoot(LivingEntity owner, LivingEntity target) {
        var orb = new GoreFlayerOrbEntity(owner, owner.getLevel());
        double dx = target.getX() - owner.getX();
        double dz = target.getZ() - owner.getZ();
        double dy = target.getY() + target.getEyeHeight() - 1.1;
        orb.shoot(dx, dy - orb.getY() + Math.hypot(dx, dz) * 0.2, dz, 0.2F, 12);
        orb.setSilent(true);
        orb.setCritArrow(false);
        orb.setBaseDamage(owner.getAttributeValue(Attributes.ATTACK_DAMAGE) * 5);
        owner.getLevel().addFreshEntity(orb);
        return orb;
    }
}
