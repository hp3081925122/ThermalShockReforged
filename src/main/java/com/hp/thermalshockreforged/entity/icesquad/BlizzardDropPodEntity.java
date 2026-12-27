package com.hp.thermalshockreforged.entity.icesquad;

import com.hp.thermalshockreforged.animation.GeoEntity;
import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.util.GeckoLibUtil;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.world.timing.ServerEndTickTask;
import com.hp.thermalshockreforged.world.timing.ServerEndTickTasks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.Vec3;
import java.util.UUID;

public final class BlizzardDropPodEntity extends Monster implements GeoEntity, ServerEndTickTask {
    private static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(BlizzardDropPodEntity.class, EntityDataSerializers.STRING);
    private final AnimationFactory animations = GeckoLibUtil.createFactory(this);
    private boolean initialized;
    private boolean smokeSent;
    private boolean handedOff;
    private int deploymentAge;
    private Vec3 anchor = Vec3.ZERO;
    private String dimension = "";
    private boolean attributesApplied;
    private boolean loadedFromSave;
    private boolean experiencePending;
    private UUID experienceAttacker;
    public BlizzardDropPodEntity(EntityType<? extends BlizzardDropPodEntity> type, Level level) { super(type, level); xpReward = 0; setPersistenceRequired(); applyConfiguredAttributes(); }
    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0).add(Attributes.MAX_HEALTH, BastionCombatConfig.POD_HEALTH.getDefault()).add(Attributes.ARMOR, BastionCombatConfig.POD_ARMOR.getDefault())
                .add(Attributes.ATTACK_DAMAGE, 0).add(Attributes.FOLLOW_RANGE, 16).add(Attributes.KNOCKBACK_RESISTANCE, 1).add(net.minecraftforge.common.ForgeMod.STEP_HEIGHT_ADDITION.get(), (0) - 0.6F);
    }
    void applyConfiguredAttributes() {
        if (getLevel().isClientSide || attributesApplied || !BastionCombatConfig.SPEC.isLoaded()) return;
        float health = getHealth(); boolean wasFull = health >= getMaxHealth() - 1.0E-3F;
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(BastionCombatConfig.POD_HEALTH.get()); getAttribute(Attributes.ARMOR).setBaseValue(BastionCombatConfig.POD_ARMOR.get());
        setHealth(!loadedFromSave || wasFull ? getMaxHealth() : Math.min(health, getMaxHealth())); attributesApplied = true;
    }
    @Override protected void defineSynchedData() { super.defineSynchedData(); entityData.define(TEXTURE, "blizzarddroppod"); }
    public String texture() { return entityData.get(TEXTURE); }
    public void setTexture(String texture) { entityData.set(TEXTURE, texture); }
    public void setAnimation(String animation) { if (!"empty".equals(animation) && !"undefined".equals(animation)) triggerAnim("procedure", animation); }
    @Override public boolean removeWhenFarAway(double distance) { return false; }
    @Override public boolean hurt(DamageSource source, float amount) {
        return !"inFire".equals(source.getMsgId()) && !(source.getDirectEntity() instanceof AbstractArrow) && !(source.getDirectEntity() instanceof Player)
                && !(source.getDirectEntity() instanceof ThrownPotion) && !(source.getDirectEntity() instanceof AreaEffectCloud)
                && !"fall".equals(source.getMsgId()) && !"cactus".equals(source.getMsgId()) && !"drown".equals(source.getMsgId()) && !"lightningBolt".equals(source.getMsgId())
                && !"explosion".equals(source.getMsgId()) && !"trident".equals(source.getMsgId()) && !"anvil".equals(source.getMsgId())
                && !"dragonBreath".equals(source.getMsgId()) && !"wither".equals(source.getMsgId()) && !"witherSkull".equals(source.getMsgId()) && super.hurt(source, amount);
    }
    @Override public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason, SpawnGroupData group, net.minecraft.nbt.CompoundTag spawnTag) {
        var result = super.finalizeSpawn(level, difficulty, reason, group, spawnTag);
        if (!level.isClientSide() && !initialized && !handedOff) {
            initialized = true; anchor = position(); dimension = getLevel().dimension().location().toString(); deploymentAge = 0;
        }
        return result;
    }
    @Override public void onAddedToWorld() { super.onAddedToWorld(); if (initialized && !handedOff && isAlive() && getLevel() instanceof ServerLevel server) ServerEndTickTasks.schedule(server, getUUID()); }
    @Override public void tick() {
        if (!getLevel().isClientSide) applyConfiguredAttributes();
        super.tick();
        if (!(getLevel() instanceof ServerLevel server)) return;
        if (handedOff) { discard(); return; }
        if (!initialized) return;
        if (!isAlive() || !dimension.equals(server.dimension().location().toString())) { initialized = false; return; }
        ServerEndTickTasks.schedule(server, getUUID());
    }
    @Override public void endTick(ServerLevel server) {
        if (!initialized || handedOff || isRemoved()) return;
        if (!isAlive() || !dimension.equals(server.dimension().location().toString())) { initialized = false; return; }
        int age = ++deploymentAge;
        if (age >= 15 && !smokeSent) {
            smokeSent = true;
            server.sendParticles(IceSquadContent.FOG_CLOUD.get(), anchor.x + 0.5, anchor.y, anchor.z + 0.5, 25, 2, 2, 2, 0);
            server.playSound(null, new BlockPos(anchor), SoundEvents.ANVIL_PLACE, SoundSource.HOSTILE, 2, -4);
        }
        if (age >= 25) {
            handedOff = true;
            server.playSound(null, new BlockPos(anchor), SoundEvents.DRAGON_FIREBALL_EXPLODE, SoundSource.HOSTILE, 1, 2);
            server.playSound(null, new BlockPos(anchor), Registry.SOUND_EVENT.get(new ResourceLocation(ThermalShockReforged.MOD_ID, "magnetcrossbowfire")), SoundSource.HOSTILE, 1, -3);
            if (!DeploymentTaskEntity.submit(server, anchor, getUUID(), false)) ThermalShockReforged.LOGGER.debug("Blizzard final deployment rejected: pod={}, anchor={}", getUUID(), anchor);
            discard();
        } else ServerEndTickTasks.schedule(server, getUUID());
    }
    @Override protected void dropExperience() { var attacker = getKillCredit(); experiencePending = true; experienceAttacker = attacker == null ? null : attacker.getUUID(); }
    @Override protected void tickDeath() {
        if (++deathTime >= 20 && !isRemoved()) {
            remove(RemovalReason.KILLED);
            if (experiencePending && getLevel() instanceof ServerLevel server) { experiencePending = false; super.dropExperience(); }
        }
    }
    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag); tag.putBoolean("AttributesConfigured", attributesApplied); tag.putString("Texture", texture()); tag.putBoolean("PodInitialized", initialized); tag.putBoolean("PodSmokeSent", smokeSent); tag.putBoolean("PodHandedOff", handedOff); tag.putInt("PodAge", deploymentAge);
        tag.putDouble("PodAnchorX", anchor.x); tag.putDouble("PodAnchorY", anchor.y); tag.putDouble("PodAnchorZ", anchor.z); tag.putString("PodDimension", dimension);
        tag.putBoolean("PodExperiencePending", experiencePending); if (experienceAttacker != null) tag.putUUID("PodExperienceAttacker", experienceAttacker);
    }
    @Override public void readAdditionalSaveData(CompoundTag tag) {
        loadedFromSave = true; super.readAdditionalSaveData(tag); attributesApplied = tag.getBoolean("AttributesConfigured"); applyConfiguredAttributes(); setPersistenceRequired(); if (tag.contains("Texture")) setTexture(tag.getString("Texture"));
        initialized = tag.getBoolean("PodInitialized"); smokeSent = tag.getBoolean("PodSmokeSent"); handedOff = tag.getBoolean("PodHandedOff"); deploymentAge = net.minecraft.util.Mth.clamp(tag.getInt("PodAge"), 0, 25);
        anchor = new Vec3(tag.getDouble("PodAnchorX"), tag.getDouble("PodAnchorY"), tag.getDouble("PodAnchorZ")); dimension = tag.getString("PodDimension");
        if (!Double.isFinite(anchor.x) || !Double.isFinite(anchor.y) || !Double.isFinite(anchor.z)) initialized = false;
        experiencePending = tag.getBoolean("PodExperiencePending"); experienceAttacker = tag.hasUUID("PodExperienceAttacker") ? tag.getUUID("PodExperienceAttacker") : null;
    }
    @Override public void registerControllers(AnimationData controllers) {
        var procedure = new ClipController<>(this, "procedure", 4, state -> PlayState.STOP).triggerableAnim("spawn", new AnimationBuilder().playOnce("spawn")).triggerableAnim("idle", new AnimationBuilder().playOnce("idle"));
        controllers.addAnimationController(new ClipController<>(this, "movement", 4, state -> procedure.isPlayingTriggeredAnimation() ? PlayState.STOP : ClipController.play(state, new AnimationBuilder().loop("spawn")))); controllers.addAnimationController(procedure);
    }
    @Override public AnimationFactory getFactory() { return animations; }
}
