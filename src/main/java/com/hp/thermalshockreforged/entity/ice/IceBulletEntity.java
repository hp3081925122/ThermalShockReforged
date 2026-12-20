package com.hp.thermalshockreforged.entity.ice;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;

import com.hp.thermalshockreforged.content.MaterialContent;
import com.hp.thermalshockreforged.entity.fauna.FaunaEntities;
import com.hp.thermalshockreforged.world.timing.ServerEndTickTask;
import com.hp.thermalshockreforged.world.timing.ServerEndTickTasks;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class IceBulletEntity extends AbstractArrow implements ItemSupplier, ServerEndTickTask {
    private UUID caster;
    private int lifetime;
    private double impactKnockback;
    public IceBulletEntity(EntityType<? extends IceBulletEntity> type, Level level) { super(type, level); pickup = Pickup.DISALLOWED; }
    @Override protected ItemStack getPickupItem() { return ItemStack.EMPTY; }
    @Override public void setOwner(Entity owner) { super.setOwner(owner); pickup = Pickup.DISALLOWED; }
    @Override public ItemStack getItem() { return new ItemStack(MaterialContent.items().get("ice_projectile").get()); }
    @Override protected ItemStack getDefaultPickupItem() { return new ItemStack(MaterialContent.items().get("ice_projectile").get()); }
    public void configure(IceCreatureEntity source, boolean owned, double multiplier, double knockback) {
        caster = source.getUUID();
        if (owned) setOwner(source);
        double damage = source.getAttributeValue(Attributes.ATTACK_DAMAGE) * multiplier;
        setBaseDamage(Double.isFinite(damage) ? Math.max(0, damage) : 0);
        impactKnockback = Double.isFinite(knockback) ? Math.max(0, Math.min(2, knockback)) : 0;
        setSilent(true); setCritArrow(false);
    }
    public void configureServitor(LivingEntity source) {
        configureUnowned(source.getUUID(), source.getAttributeValue(Attributes.ATTACK_DAMAGE));
        setOwner(source);
        impactKnockback = .6;
        ((com.hp.thermalshockreforged.mixin.ArrowPiercingAccess)(Object)this).thermalShockReforged$setPierceLevel((byte)5);
    }
    public void configureUnowned(UUID source, double damage) {
        caster = source;
        setOwner((net.minecraft.world.entity.Entity) null);
        setBaseDamage(Double.isFinite(damage) ? Math.clamp(damage, 0, Float.MAX_VALUE) : 0);
        impactKnockback = 0;
        pickup = Pickup.DISALLOWED;
        setSilent(true); setCritArrow(false);
    }
    @Override protected boolean canHitEntity(Entity entity) { return (caster == null || !caster.equals(entity.getUUID())) && super.canHitEntity(entity); }
    @Override protected void doPostHurtEffects(LivingEntity entity) { super.doPostHurtEffects(entity); entity.setArrowCount(Math.max(0, entity.getArrowCount() - 1)); }
    @Override protected void doKnockback(LivingEntity target, DamageSource source) {
        double resistance = Math.clamp(1 - target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE), 0, 1);
        var impulse = getDeltaMovement().multiply(1, 0, 1).normalize().scale(impactKnockback * resistance);
        if (impulse.lengthSqr() > 0) { target.push(impulse.x, 0.1 * resistance, impulse.z); target.hurtMarked = true; }
    }
    @Override public void tick() {
        if (!level().isClientSide() && lifetime >= 40) { discard(); return; }
        super.tick();
        setNoGravity(true);
        level().addParticle(FaunaEntities.WHITE_ORB.get(), getX(), getY(), getZ(), 0, 0, 0);
        if (isInGround()) discard();
        if (!isRemoved() && level() instanceof ServerLevel server) ServerEndTickTasks.schedule(server, getUUID());
    }
    @Override public void endTick(ServerLevel level) { if (!isRemoved() && ++lifetime >= 40) discard(); }
    @Override public void addAdditionalSaveData(net.minecraft.world.level.storage.ValueOutput output) { super.addAdditionalSaveData(output); output.putInt("IceLifetime", lifetime); output.putDouble("IceKnockback", impactKnockback); if (caster != null) output.putString("IceCaster", caster.toString()); }
    @Override public void readAdditionalSaveData(net.minecraft.world.level.storage.ValueInput input) { super.readAdditionalSaveData(input); pickup = Pickup.DISALLOWED; lifetime = Math.max(0, Math.min(40, input.getIntOr("IceLifetime", 0))); double kb = input.getDoubleOr("IceKnockback", 0.0); impactKnockback = Double.isFinite(kb) ? Math.max(0, Math.min(2, kb)) : 0; caster = input.getString("IceCaster").map(java.util.UUID::fromString).orElse(null); if (!Double.isFinite(input.getDoubleOr("damage", 2.0)) || input.getDoubleOr("damage", 2.0) < 0) setBaseDamage(0); }
}
