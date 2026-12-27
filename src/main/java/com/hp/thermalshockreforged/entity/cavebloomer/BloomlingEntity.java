package com.hp.thermalshockreforged.entity.cavebloomer;
import com.hp.thermalshockreforged.backport.AttackGoal;

import com.hp.thermalshockreforged.animation.GeoEntity;
import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.util.GeckoLibUtil;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.entity.summon.SummonLedger;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.*;

public final class BloomlingEntity extends Monster implements GeoEntity {
    private static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(BloomlingEntity.class, EntityDataSerializers.STRING);
    private static final java.util.UUID MOVEMENT_LOCK = java.util.UUID.nameUUIDFromBytes(new ResourceLocation(ThermalShockReforged.MOD_ID, "bloomling_movement_lock").toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
    private final AnimationFactory animations = GeckoLibUtil.createFactory(this);
    private UUID summonOwner;
    private long summonExpiresAt = -1;
    private boolean initialized, deathCommitted, experiencePending;
    private UUID experienceAttacker, attackTarget;
    private int cooldown, movementLock, burstKind, burstRemaining;
    private UUID burstTask;
    private int burstRetry;
    private Vec3 soundOrigin = Vec3.ZERO;
    private double targetEyeHeight, burstDamage;

    public BloomlingEntity(EntityType<? extends BloomlingEntity> type, Level level) {
        super(type, level); xpReward = dandy() ? 0 : 10;
        setTexture(modelStem()); refreshDimensions();
    }
    public boolean dandy() { return getType() == CavebloomerContent.DANDY.get(); }
    public String modelStem() { return dandy() ? "dandybloomer" : "budding_bloomer"; }
    public static AttributeSupplier.Builder createAttributes(boolean dandy) {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, dandy ? 10 : 20).add(Attributes.ARMOR, dandy ? 0 : 4)
                .add(Attributes.ATTACK_DAMAGE, 6).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.FOLLOW_RANGE, 16)
                .add(Attributes.ATTACK_KNOCKBACK, 0.6).add(net.minecraftforge.common.ForgeMod.STEP_HEIGHT_ADDITION.get(), (1) - 0.6F);
    }
    @Override protected void defineSynchedData() { super.defineSynchedData(); entityData.define(TEXTURE, "budding_bloomer"); }
    public String texture() { return entityData.get(TEXTURE); }
    public void setTexture(String texture) { entityData.set(TEXTURE, texture); }
    public void setAnimation(String animation) {
        if (!"empty".equals(animation) && !"undefined".equals(animation)) triggerAnim("procedure", animation);
    }
    @Override public EntityDimensions getDimensions(Pose pose) { return super.getDimensions(pose).scale(dandy() ? 0.8F : 1); }
    @Override protected void registerGoals() {
        super.registerGoals();
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, false, false));
        goalSelector.addGoal(2, new AttackGoal(this, 1.2, false) {
            @Override protected boolean canPerformAttack(LivingEntity target) {
                return isTimeToAttack() && distanceToSqr(target) <= getBbWidth() * getBbWidth() + target.getBbWidth();
            }
        });
        goalSelector.addGoal(3, new PanicGoal(this, 1.5));
        goalSelector.addGoal(4, new RandomStrollGoal(this, 1));
        targetSelector.addGoal(5, new HurtByTargetGoal(this));
        goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        goalSelector.addGoal(7, new FloatGoal(this));
    }
    @Override public boolean removeWhenFarAway(double distance) { return false; }
    @Override public boolean canChangeDimensions() { return burstKind == 0 && super.canChangeDimensions(); }
    @Override protected SoundEvent getAmbientSound() { return SoundEvents.SPIDER_STEP; }
    private SoundEvent sound(String name) { return Registry.SOUND_EVENT.get(new ResourceLocation(ThermalShockReforged.MOD_ID, name)); }
    @Override protected void playStepSound(BlockPos pos, BlockState state) { playSound(sound("budbloomer_ambient"), 0.15F, 1); }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return sound("budbloomer_hurt"); }
    @Override protected SoundEvent getDeathSound() { return sound(dandy() ? "budbloomer_hurt" : "budbloomer_death"); }
    @Override public boolean hurt(DamageSource source, float amount) { return !"fall".equals(source.getMsgId()) && super.hurt(source, amount); }
    @Override public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType reason, SpawnGroupData data, net.minecraft.nbt.CompoundTag spawnTag) {
        var result = super.finalizeSpawn(world, difficulty, reason, data, spawnTag);
        if (!initialized && world instanceof ServerLevel server) {
            initialized = true;
            server.sendParticles(CavebloomerContent.MAGNETIC_BOOM.get(), getX(), getEyeY(), getZ(), 1, 0.001, 0.001, 0.001, 0);
            server.playSound(null, blockPosition(), SoundEvents.SHULKER_TELEPORT, SoundSource.HOSTILE, 1, 1);
        }
        return result;
    }
    @Override public boolean doHurtTarget(Entity target) {
        if (!dandy()) return super.doHurtTarget(target);
        beginVolley(target); return false;
    }
    public void beginVolley(Entity target) {
        if (!(getLevel() instanceof ServerLevel server) || !dandy() || !isAlive() || target == this || !target.isAlive() || target.getLevel() != getLevel() || cooldown > 0 || burstKind != 0) return;
        if (expireIfDue(server)) return;
        if (summonOwner != null && summonExpiresAt < SummonLedger.clock(server) + 20) {
            summonExpiresAt = SummonLedger.clock(server) + 20;
            SummonLedger.get(server).replace(summonOwner, getUUID(), getUUID(), summonExpiresAt);
        }
        cooldown = 120; movementLock = 75; updateMovementLock(); setAnimation("volley");
        armBurst(1, 20, target.position(), target.getEyeHeight(), target.getUUID(), 1);
        server.playSound(null, new BlockPos(soundOrigin), SoundEvents.CREEPER_PRIMED, SoundSource.HOSTILE, 1, 3);
    }
    private void armBurst(int kind, int remaining, Vec3 sound, double eyeHeight, UUID target, double multiplier) {
        burstKind = kind; burstRemaining = remaining;
        soundOrigin = sound; targetEyeHeight = eyeHeight; attackTarget = target;
        double value = getAttributeValue(Attributes.ATTACK_DAMAGE) * multiplier;
        burstDamage = Double.isFinite(value) ? net.minecraft.util.Mth.clamp(value, 0, Float.MAX_VALUE) : 0;
        submitBurst();
    }
    private void submitBurst() {
        if (!(getLevel() instanceof ServerLevel server) || burstKind == 0 || burstTask != null || burstRetry > 0 || isRemoved()) return;
        var task = BloomlingBurstEntity.submit(server, this, burstKind, burstRemaining, soundOrigin, attackTarget, targetEyeHeight, burstDamage, summonOwner == null ? -1 : summonExpiresAt);
        if (task != null) { burstTask = task.getUUID(); burstRemaining = 0; }
        else { burstRetry = 20; ThermalShockReforged.LOGGER.debug("Bloomling burst insertion failed: caster={}, kind={}", getUUID(), burstKind); }
    }
    void completeBurst(UUID task) { if (task.equals(burstTask)) { burstKind = 0; burstTask = null; burstRemaining = 0; } }
    @Override public void onAddedToWorld() { super.onAddedToWorld(); submitBurst(); }
    @Override public void die(DamageSource source) {
        super.die(source);
        if (!dead || deathCommitted || !(getLevel() instanceof ServerLevel)) return;
        deathCommitted = true;
        if (!dandy() && source.getEntity() != null) armBurst(2, 40, position(), 0, null, 10.0 / 6.0);
    }
    public void bindSummon(UUID owner, long expiresAt) { summonOwner = owner; summonExpiresAt = expiresAt; }
    public boolean expireIfDue(ServerLevel server) {
        if (summonOwner == null || summonExpiresAt < 0 || SummonLedger.clock(server) < summonExpiresAt) return false;
        discard(); return true;
    }
    @Override public void remove(RemovalReason reason) {
        if (burstTask != null && getLevel() instanceof ServerLevel server && server.getEntity(burstTask) instanceof BloomlingBurstEntity task) {
            task.captureCaster(this);
            if (reason.shouldDestroy() && reason != RemovalReason.KILLED) task.cancel();
        }
        if (reason.shouldDestroy() && summonOwner != null && getLevel() instanceof ServerLevel server) SummonLedger.get(server).release(summonOwner, getUUID());
        super.remove(reason);
    }
    @Override public void tick() {
        if (getLevel() instanceof ServerLevel server) {
            if (expireIfDue(server)) return;
            if (cooldown > 0) cooldown--;
            if (movementLock > 0 && --movementLock == 0) updateMovementLock();
            if (burstRetry > 0) burstRetry--;
            submitBurst();
        }
        if (!isRemoved()) super.tick();
    }
    private void updateMovementLock() {
        var attribute = getAttribute(Attributes.MOVEMENT_SPEED);
        if (movementLock > 0 && (attribute.getModifier(MOVEMENT_LOCK) == null)) attribute.addTransientModifier(new AttributeModifier(MOVEMENT_LOCK, "thermal_shock_reforged:movement_lock", -1, AttributeModifier.Operation.MULTIPLY_TOTAL));
        else if (movementLock == 0) attribute.removeModifier(MOVEMENT_LOCK);
    }
    @Override protected void dropExperience() { var attacker = getKillCredit(); experiencePending = true; experienceAttacker = attacker == null ? null : attacker.getUUID(); }
    @Override protected void tickDeath() {
        if (++deathTime >= (dandy() ? 20 : 40) && !isRemoved()) {
            remove(RemovalReason.KILLED);
            if (experiencePending && getLevel() instanceof ServerLevel server) {
                experiencePending = false;
                super.dropExperience();
            }
        }
    }
    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag); if (summonOwner != null) tag.putUUID("BloomSummonOwner", summonOwner); tag.putLong("BloomSummonExpiresAt", summonExpiresAt); tag.putString("Texture", texture()); tag.putBoolean("BloomInitialized", initialized);
        tag.putBoolean("BloomDeathCommitted", deathCommitted); tag.putBoolean("BloomExperiencePending", experiencePending);
        if (experienceAttacker != null) tag.putUUID("BloomExperienceAttacker", experienceAttacker);
        if (attackTarget != null) tag.putUUID("BloomAttackTarget", attackTarget);
        tag.putInt("BloomCooldown", cooldown); tag.putInt("BloomMovementLock", movementLock);
        tag.putInt("BloomBurstKind", burstKind); tag.putInt("BloomBurstRemaining", burstRemaining); tag.putBoolean("BloomBurstUsesEndTicks", true); tag.putInt("BloomBurstRetry", burstRetry);
        if (burstTask != null) tag.putUUID("BloomBurstTask", burstTask);
        tag.putDouble("BloomSoundX", soundOrigin.x); tag.putDouble("BloomSoundY", soundOrigin.y); tag.putDouble("BloomSoundZ", soundOrigin.z);
        tag.putDouble("BloomTargetEyeHeight", targetEyeHeight); tag.putDouble("BloomBurstDamage", burstDamage);
    }
    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag); summonOwner = tag.hasUUID("BloomSummonOwner") ? tag.getUUID("BloomSummonOwner") : null; summonExpiresAt = tag.contains("BloomSummonExpiresAt") ? tag.getLong("BloomSummonExpiresAt") : -1; if (tag.contains("Texture")) setTexture(tag.getString("Texture"));
        initialized = tag.getBoolean("BloomInitialized"); deathCommitted = tag.getBoolean("BloomDeathCommitted"); experiencePending = tag.getBoolean("BloomExperiencePending");
        experienceAttacker = tag.hasUUID("BloomExperienceAttacker") ? tag.getUUID("BloomExperienceAttacker") : null;
        attackTarget = tag.hasUUID("BloomAttackTarget") ? tag.getUUID("BloomAttackTarget") : null;
        cooldown = net.minecraft.util.Mth.clamp(tag.getInt("BloomCooldown"), 0, 120); movementLock = net.minecraft.util.Mth.clamp(tag.getInt("BloomMovementLock"), 0, 75);
        burstKind = tag.getInt("BloomBurstKind"); burstTask = tag.hasUUID("BloomBurstTask") ? tag.getUUID("BloomBurstTask") : null;
        burstRemaining = net.minecraft.util.Mth.clamp(tag.getInt("BloomBurstRemaining"), 0, dandy() ? 20 : 40);
        if (burstTask == null && burstKind != 0) burstRemaining = Math.max(1, burstRemaining);
        burstRetry = net.minecraft.util.Mth.clamp(tag.getInt("BloomBurstRetry"), 0, 20);
        if (burstKind != (dandy() ? 1 : 2)) burstKind = 0;
        double x = tag.getDouble("BloomSoundX"), y = tag.getDouble("BloomSoundY"), z = tag.getDouble("BloomSoundZ");
        if (Double.isFinite(x) && Double.isFinite(y) && Double.isFinite(z)) soundOrigin = new Vec3(x, y, z); else { soundOrigin = position(); burstKind = 0; }
        double value = tag.getDouble("BloomTargetEyeHeight"); targetEyeHeight = Double.isFinite(value) ? net.minecraft.util.Mth.clamp(value, 0, 100) : 0;
        value = tag.getDouble("BloomBurstDamage"); burstDamage = Double.isFinite(value) ? net.minecraft.util.Mth.clamp(value, 0, Float.MAX_VALUE) : 0;
        updateMovementLock();
    }
    @Override public void registerControllers(AnimationData controllers) {
        var procedure = new ClipController<>(this, "procedure", 4, state -> PlayState.STOP);
        for (String clip : new String[]{"Idle", "walk", "volley"}) procedure.triggerableAnim(clip, new AnimationBuilder().playOnce(clip));
        controllers.addAnimationController(new ClipController<>(this, "movement", 4, state -> {
            if (procedure.isPlayingTriggeredAnimation()) return PlayState.STOP;
            if (state.isMoving() || Math.abs(state.getLimbSwingAmount()) >= 0.15F) return ClipController.play(state, new AnimationBuilder().loop("walk"));
            if (!dandy() && isDeadOrDying()) return ClipController.play(state, new AnimationBuilder().playOnce("volley"));
            return ClipController.play(state, new AnimationBuilder().loop("Idle"));
        }));
        controllers.addAnimationController(procedure);
    }
    @Override public AnimationFactory getFactory() { return animations; }
}
