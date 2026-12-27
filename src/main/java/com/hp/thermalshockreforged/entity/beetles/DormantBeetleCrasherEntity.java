package com.hp.thermalshockreforged.entity.beetles;

import com.hp.thermalshockreforged.animation.GeoEntity;
import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.util.GeckoLibUtil;

import com.hp.thermalshockreforged.ThermalShockReforged;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;

public final class DormantBeetleCrasherEntity extends PathfinderMob implements GeoEntity {
    private static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(DormantBeetleCrasherEntity.class, EntityDataSerializers.STRING);
    private final AnimationFactory animations = GeckoLibUtil.createFactory(this);
    private boolean converted;
    private int retryDelay;
    private boolean experiencePending;
    private UUID experienceAttacker;
    public DormantBeetleCrasherEntity(EntityType<? extends DormantBeetleCrasherEntity> type, Level level) { super(type, level); xpReward = 2; setPersistenceRequired(); }
    public static AttributeSupplier.Builder createAttributes() { return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 2).add(Attributes.ARMOR, 0).add(Attributes.ATTACK_DAMAGE, 0).add(Attributes.MOVEMENT_SPEED, 0).add(Attributes.FOLLOW_RANGE, 16).add(net.minecraftforge.common.ForgeMod.STEP_HEIGHT_ADDITION.get(), (.6) - 0.6F); }
    @Override protected void defineSynchedData() { super.defineSynchedData(); entityData.define(TEXTURE, "texturespringy"); }
    public String texture() { return entityData.get(TEXTURE); }
    @Override public void baseTick() {
        super.baseTick();
        if (!(getLevel() instanceof ServerLevel server) || !isAlive() || converted) return;
        if (retryDelay > 0) { retryDelay--; return; }
        var nearby = server.getEntitiesOfClass(Player.class, AABB.ofSize(position(), 18, 18, 18), player -> true);
        if (nearby.isEmpty()) return;
        if (random.nextDouble() < .05) server.levelEvent(2001, blockPosition(), Block.getId(server.getBlockState(new BlockPos(getX(), getY() - 1, getZ()))));
        AABB trigger = AABB.ofSize(position(), 10, 10, 10);
        Player closest = null;
        double distance = Double.MAX_VALUE;
        for (var player : nearby) if (player.getBoundingBox().intersects(trigger) && player.distanceToSqr(this) < distance) { closest = player; distance = player.distanceToSqr(this); }
        if (!(closest instanceof ServerPlayer player) || player.gameMode.getGameModeForPlayer() != GameType.SURVIVAL) return;
        var replacement = BeetleContent.CRASHER.get().create(server, null, null, null, blockPosition(), MobSpawnType.MOB_SUMMONED, false, false);
        if (replacement == null || replacement.isRemoved() || !server.addFreshEntity(replacement)) { retryDelay = 20; ThermalShockReforged.LOGGER.debug("Dormant beetle conversion rejected: source={}, position={}", getUUID(), blockPosition()); return; }
        converted = true;
        replacement.setDeltaMovement(0, .3, 0);
        replacement.hasImpulse = true;
        server.playSound(null, blockPosition(), SoundEvents.WITHER_BREAK_BLOCK, SoundSource.NEUTRAL, .5F, 0);
        server.sendParticles(ParticleTypes.POOF, getX(), getY(), getZ(), 30, .8, 1, .8, .2);
        ThermalShockReforged.LOGGER.debug("Dormant beetle converted: source={}, replacement={}, position={}", getUUID(), replacement.getUUID(), blockPosition());
        discard();
    }
    @Override public boolean hurt(DamageSource source, float amount) { return !("inFire".equals(source.getMsgId()) || source.getDirectEntity() instanceof AbstractArrow || source.getDirectEntity() instanceof Player || source.getDirectEntity() instanceof ThrownPotion || source.getDirectEntity() instanceof AreaEffectCloud || "fall".equals(source.getMsgId()) || "cactus".equals(source.getMsgId()) || "drown".equals(source.getMsgId()) || "lightningBolt".equals(source.getMsgId()) || "explosion".equals(source.getMsgId()) || "trident".equals(source.getMsgId()) || "anvil".equals(source.getMsgId()) || "dragonBreath".equals(source.getMsgId()) || "wither".equals(source.getMsgId()) || "witherSkull".equals(source.getMsgId())) && super.hurt(source, amount); }
    @Override public boolean isPushable() { return false; }
    @Override protected void doPush(Entity entity) { }
    @Override protected void pushEntities() { }
    @Override public boolean removeWhenFarAway(double distance) { return false; }
    @Override public void aiStep() { super.aiStep(); updateSwingTime(); }
    @Override protected void dropExperience() { var attacker = getKillCredit(); experiencePending = true; experienceAttacker = attacker == null ? null : attacker.getUUID(); }
    @Override protected void tickDeath() { if (++deathTime >= 40 && !isRemoved()) { remove(RemovalReason.KILLED); if (experiencePending && getLevel() instanceof ServerLevel server) { experiencePending = false; super.dropExperience(); } } }
    @Override public void addAdditionalSaveData(CompoundTag tag) { super.addAdditionalSaveData(tag); tag.putString("Texture", texture()); tag.putBoolean("BeetleConverted", converted); tag.putInt("BeetleRetryDelay", retryDelay); tag.putBoolean("BeetleExperiencePending", experiencePending); if (experienceAttacker != null) tag.putUUID("BeetleExperienceAttacker", experienceAttacker); }
    @Override public void readAdditionalSaveData(CompoundTag tag) { super.readAdditionalSaveData(tag); if (tag.contains("Texture")) entityData.set(TEXTURE, tag.getString("Texture")); converted = tag.getBoolean("BeetleConverted"); retryDelay = net.minecraft.util.Mth.clamp(tag.getInt("BeetleRetryDelay"), 0, 20); experiencePending = tag.getBoolean("BeetleExperiencePending"); experienceAttacker = tag.hasUUID("BeetleExperienceAttacker") ? tag.getUUID("BeetleExperienceAttacker") : null; setPersistenceRequired(); }
    @Override public void registerControllers(AnimationData controllers) { controllers.addAnimationController(new ClipController<>(this, "movement", 4, state -> ClipController.play(state, new AnimationBuilder().loop("idle")))); }
    @Override public AnimationFactory getFactory() { return animations; }
}
