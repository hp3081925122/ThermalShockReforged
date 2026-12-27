package com.hp.thermalshockreforged.entity.giantlaser;

import com.hp.thermalshockreforged.animation.GeoEntity;
import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.util.GeckoLibUtil;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.level.Level;

public final class GiantLaserTestEntity extends PathfinderMob implements GeoEntity {
    private static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(GiantLaserTestEntity.class, EntityDataSerializers.STRING);
    private final AnimationFactory animations = GeckoLibUtil.createFactory(this);
    public GiantLaserTestEntity(EntityType<? extends GiantLaserTestEntity> type, Level level) { super(type, level); xpReward = 0; setPersistenceRequired(); refreshDimensions(); }
    public static AttributeSupplier.Builder createAttributes() { return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 999).add(Attributes.ARMOR, 0).add(Attributes.ATTACK_DAMAGE, 0).add(Attributes.MOVEMENT_SPEED, 0).add(Attributes.FOLLOW_RANGE, 16).add(net.minecraftforge.common.ForgeMod.STEP_HEIGHT_ADDITION.get(), (0) - 0.6F); }
    @Override protected void defineSynchedData() { super.defineSynchedData(); entityData.define(TEXTURE, "giantlaserblack"); }
    public String texture() { return entityData.get(TEXTURE); }
    public void setTexture(String texture) { entityData.set(TEXTURE, texture); }
    @Override public EntityDimensions getDimensions(Pose pose) { return super.getDimensions(pose).scale(3); }
    @Override public boolean removeWhenFarAway(double distance) { return false; }
    @Override public boolean isPushable() { return false; }
    @Override protected void doPush(Entity entity) { }
    @Override protected void pushEntities() { }
    @Override public void aiStep() { super.aiStep(); updateSwingTime(); }
    @Override public boolean hurt(DamageSource source, float amount) {

        if (source.getDirectEntity() instanceof AbstractArrow || source.getDirectEntity() instanceof Player || source.getDirectEntity() instanceof ThrownPotion || source.getDirectEntity() instanceof AreaEffectCloud) return false;
        if ("inFire".equals(source.getMsgId()) || "fall".equals(source.getMsgId()) || "cactus".equals(source.getMsgId()) || "drown".equals(source.getMsgId()) || "lightningBolt".equals(source.getMsgId()) || "explosion".equals(source.getMsgId()) || "trident".equals(source.getMsgId()) || "anvil".equals(source.getMsgId()) || "dragonBreath".equals(source.getMsgId()) || "wither".equals(source.getMsgId()) || "witherSkull".equals(source.getMsgId())) return false;
        return super.hurt(source, amount);
    }
    @Override protected void tickDeath() { if (++deathTime >= 20 && !isRemoved()) remove(RemovalReason.KILLED); }
    @Override public void addAdditionalSaveData(CompoundTag tag) { super.addAdditionalSaveData(tag); tag.putString("Texture", texture()); }
    @Override public void readAdditionalSaveData(CompoundTag tag) { super.readAdditionalSaveData(tag); if (tag.contains("Texture")) setTexture(tag.getString("Texture")); }
    @Override public void registerControllers(AnimationData controllers) { controllers.addAnimationController(new ClipController<>(this, "movement", 4, state -> ClipController.play(state, new AnimationBuilder().loop("idle")))); }
    @Override public AnimationFactory getFactory() { return animations; }
}
