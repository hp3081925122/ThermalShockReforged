package com.hp.thermalshockreforged.content.npc.huntress;

import com.hp.thermalshockreforged.animation.GeoEntity;
import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.util.GeckoLibUtil;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.entity.huntress.HuntressTaskEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.Vec3;

public final class HuntressEntity extends PathfinderMob implements GeoEntity {
    private static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(HuntressEntity.class, EntityDataSerializers.STRING);
    private final AnimationFactory animations = GeckoLibUtil.createFactory(this);
    private boolean initializationPending;
    private boolean initialized;
    private boolean animationPending;
    private Vec3 initializationOrigin = Vec3.ZERO;
    private int retry;
    public HuntressEntity(EntityType<? extends HuntressEntity> type, Level level) { super(type, level); xpReward = 0; setCustomName(Component.translatable("entity.thermal_shock_reforged.huntress.display_name").withStyle(ChatFormatting.GREEN)); setCustomNameVisible(true); setPersistenceRequired(); }
    public static AttributeSupplier.Builder createAttributes() { return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 300).add(Attributes.ARMOR, 8).add(Attributes.MOVEMENT_SPEED, 0).add(Attributes.ATTACK_DAMAGE, 0).add(Attributes.FOLLOW_RANGE, 16).add(Attributes.KNOCKBACK_RESISTANCE, 1).add(net.minecraftforge.common.ForgeMod.STEP_HEIGHT_ADDITION.get(), (0) - 0.6F); }
    public String texture() { return entityData.get(TEXTURE); }
    public void setTexture(String texture) { entityData.set(TEXTURE, texture); }
    @Override protected void defineSynchedData() { super.defineSynchedData(); entityData.define(TEXTURE, "huntress"); }
    @Override protected void registerGoals() { goalSelector.addGoal(1, new LookAtPlayerGoal(this, Player.class, 6)); goalSelector.addGoal(2, new RandomLookAroundGoal(this)); }
    @Override public boolean removeWhenFarAway(double distance) { return false; }
    @Override public boolean isInvulnerableTo(DamageSource source) {
        if (source.isBypassInvul()) return false;
        return !(source.getEntity() instanceof net.minecraft.world.entity.player.Player player && player.isCreative());
    }
    @Override protected InteractionResult mobInteract(Player player, InteractionHand hand) { super.mobInteract(player, hand); if (player instanceof ServerPlayer server) HuntressMenus.open(server, this, HuntressPage.MAIN); return InteractionResult.sidedSuccess(getLevel().isClientSide); }
    @Override public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType reason, SpawnGroupData group, net.minecraft.nbt.CompoundTag spawnTag) { var result = super.finalizeSpawn(world, difficulty, reason, group, spawnTag); if (!initialized) { initialized = true; setNoGravity(true); initializationOrigin = position(); initializationPending = true; animationPending = true; } return result; }
    private void submitInitialization() {
        if (!initializationPending || retry > 0 || !(getLevel() instanceof ServerLevel server)) return;
        initializationPending = false;
        if (!HuntressTaskEntity.submitInitialization(server, this, initializationOrigin)) { initializationPending = true; retry = 20; ThermalShockReforged.LOGGER.debug("Huntress initialization insertion failed: npc={}", getUUID()); }
    }
    @Override public void onAddedToWorld() { super.onAddedToWorld(); submitInitialization(); }
    @Override public void tick() { super.tick(); if (!getLevel().isClientSide) { if (retry > 0) retry--; submitInitialization(); if (animationPending) { animationPending = false; triggerAnim("procedure", "npcspawn"); } } }
    @Override public void aiStep() { super.aiStep(); updateSwingTime(); }
    @Override protected void tickDeath() { if (++deathTime >= 20 && !isRemoved()) remove(RemovalReason.KILLED); }
    @Override public void addAdditionalSaveData(CompoundTag tag) { super.addAdditionalSaveData(tag); tag.putString("Texture", texture()); tag.putBoolean("HuntressInitialized", initialized); tag.putBoolean("HuntressInitializationPending", initializationPending); tag.putBoolean("HuntressAnimationPending", animationPending); tag.putInt("HuntressInitializationRetry", retry); tag.putDouble("HuntressInitialX", initializationOrigin.x); tag.putDouble("HuntressInitialY", initializationOrigin.y); tag.putDouble("HuntressInitialZ", initializationOrigin.z); }
    @Override public void readAdditionalSaveData(CompoundTag tag) { super.readAdditionalSaveData(tag); if (tag.contains("Texture")) setTexture(tag.getString("Texture")); initialized = !tag.contains("HuntressInitialized") || tag.getBoolean("HuntressInitialized"); initializationPending = tag.getBoolean("HuntressInitializationPending"); animationPending = tag.getBoolean("HuntressAnimationPending"); retry = net.minecraft.util.Mth.clamp(tag.getInt("HuntressInitializationRetry"), 0, 20); initializationOrigin = new Vec3(tag.getDouble("HuntressInitialX"), tag.getDouble("HuntressInitialY"), tag.getDouble("HuntressInitialZ")); if (!Double.isFinite(initializationOrigin.lengthSqr())) { initializationPending = false; initializationOrigin = position(); } setPersistenceRequired(); }
    @Override public void registerControllers(AnimationData controllers) { var procedure = new ClipController<>(this, "procedure", 0, state -> PlayState.STOP).triggerableAnim("npcspawn", new AnimationBuilder().playOnce("npcspawn")); controllers.addAnimationController(new ClipController<>(this, "movement", 0, state -> procedure.isPlayingTriggeredAnimation() ? PlayState.STOP : ClipController.play(state, new AnimationBuilder().loop("idle3")))); controllers.addAnimationController(procedure); }
    @Override public AnimationFactory getFactory() { return animations; }
}
