package com.hp.thermalshockreforged.entity.monolith;

import com.hp.thermalshockreforged.entity.base.AnimatedMonsterEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.level.Level;

public abstract class MonolithBaseEntity extends AnimatedMonsterEntity {
    private boolean attributesApplied;
    private boolean loadedFromSave;
    protected int conversionRetry;
    protected boolean converting;
    protected boolean converted;
    protected MonolithBaseEntity(EntityType<? extends MonolithBaseEntity> type, Level level, String texture) { super(type, level, texture, 30); setPersistenceRequired(); refreshDimensions(); }
    protected final boolean dormant() { return this instanceof DormantMonolithEntity; }
    public static AttributeSupplier.Builder createAttributes(boolean dormant) { return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 160).add(Attributes.ARMOR, 16).add(Attributes.ATTACK_DAMAGE, dormant ? 12 : 14).add(Attributes.MOVEMENT_SPEED, dormant ? 0 : .3).add(Attributes.FOLLOW_RANGE, 128).add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.ATTACK_KNOCKBACK, .6).add(net.minecraftforge.common.ForgeMod.STEP_HEIGHT_ADDITION.get(), (2) - 0.6F); }
    @Override public EntityDimensions getDimensions(Pose pose) { return super.getDimensions(pose).scale(1.7F); }
    @Override public boolean removeWhenFarAway(double distance) { return false; }
    @Override public boolean hurt(DamageSource source, float amount) { return !("inFire".equals(source.getMsgId()) || "fall".equals(source.getMsgId()) || "cactus".equals(source.getMsgId()) || "drown".equals(source.getMsgId())) && super.hurt(source, amount); }
    private void applyConfiguredAttributes() {
        if (getLevel().isClientSide || attributesApplied || !MonolithConfig.SPEC.isLoaded()) return;
        int index = dormant() ? 1 : 0;
        float previous = getHealth();
        boolean wasFull = previous >= getMaxHealth() - 1.0E-3F;
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(MonolithConfig.HEALTH[index].get());
        getAttribute(Attributes.ARMOR).setBaseValue(MonolithConfig.ARMOR[index].get());
        getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(MonolithConfig.DAMAGE[index].get());
        getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(MonolithConfig.SPEED[index].get());
        getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(MonolithConfig.RESISTANCE[index].get());
        getAttribute(Attributes.ATTACK_KNOCKBACK).setBaseValue(MonolithConfig.KNOCKBACK[index].get());
        setHealth(!loadedFromSave || wasFull ? getMaxHealth() : Math.min(previous, getMaxHealth()));
        attributesApplied = true;
    }
    @Override public void onAddedToWorld() { super.onAddedToWorld(); applyConfiguredAttributes(); }
    @Override public void tick() { if (!getLevel().isClientSide) { applyConfiguredAttributes(); if (conversionRetry > 0) conversionRetry--; } super.tick(); }
    @Override public void addAdditionalSaveData(CompoundTag tag) { super.addAdditionalSaveData(tag); tag.putBoolean("AttributesConfigured", attributesApplied); tag.putInt("MonolithConversionRetry", conversionRetry); tag.putBoolean("MonolithConverted", converted); }
    @Override public void readAdditionalSaveData(CompoundTag tag) { loadedFromSave = true; super.readAdditionalSaveData(tag); attributesApplied = tag.getBoolean("AttributesConfigured"); conversionRetry = net.minecraft.util.Mth.clamp(tag.getInt("MonolithConversionRetry"), 0, 20); converted = tag.getBoolean("MonolithConverted"); applyConfiguredAttributes(); setPersistenceRequired(); }
}
