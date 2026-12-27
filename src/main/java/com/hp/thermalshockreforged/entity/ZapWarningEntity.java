package com.hp.thermalshockreforged.entity;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.config.CombatConfig;
import com.hp.thermalshockreforged.entity.attack.AttackCarrierBody;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;

public final class ZapWarningEntity extends AttackCarrierBody {
    private UUID caster;
    private double damage = 10;
    private int remainingTicks = 20;
    private UUID detonationTask;
    private int submissionRetry;
    private boolean ignoreCaster;
    private boolean damageConfigured;
    private boolean initialized;
    private boolean emitted;
    private boolean committed;
    private Vec3 origin = Vec3.ZERO;
    private String originDimension = "";

    public ZapWarningEntity(EntityType<? extends ZapWarningEntity> type, Level level) {
        super(type, level);
    }
    public void arm(LivingEntity owner, double damageMultiplier) {
        if (caster != null || committed) return;
        configureDamage(owner.getUUID(), owner.getAttributeValue(Attributes.ATTACK_DAMAGE) * damageMultiplier);
        initialize();
    }
    private void configureDamage(UUID owner, double value) {
        caster = owner;
        damage = Double.isFinite(value) ? net.minecraft.util.Mth.clamp(value, 0, Float.MAX_VALUE) : 0;
        damageConfigured = true;
        if (detonationTask != null && getLevel() instanceof ServerLevel server && server.getEntity(detonationTask) instanceof ZapDetonationEntity task) task.configure(caster, damage, ignoreCaster);
    }
    public static ZapWarningEntity spawn(ServerLevel level, BlockPos pos, UUID owner, double damage, boolean ignoreCaster) {
        var zap = ModEntities.ZAP.get().create(level);
        if (zap == null) return null;
        zap.configureDamage(owner, damage); zap.ignoreCaster = ignoreCaster;
        zap.moveTo(pos.getX() + .5, pos.getY(), pos.getZ() + .5, net.minecraft.util.Mth.wrapDegrees(level.random.nextFloat() * 360), 0);
        zap.yHeadRot = zap.getYRot(); zap.yBodyRot = zap.getYRot();
        com.hp.thermalshockreforged.backport.SpawnHooks.initialize(zap, level, level.getCurrentDifficultyAt(pos), MobSpawnType.MOB_SUMMONED, null);
        if (!zap.initialized || zap.isRemoved()) { zap.discard(); return null; }
        if (!level.addFreshEntity(zap)) { zap.discard(); return null; }
        return zap;
    }
    private void initialize() {
        if (initialized || !(getLevel() instanceof ServerLevel server)) return;
        initialized = true;
        origin = position(); originDimension = server.dimension().location().toString();
        if (!emitted) {
            emitted = true;
            server.sendParticles(ModEntities.ZAP_PARTICLE.get(), origin.x, origin.y, origin.z, 0, 0, 0, 0, 1);
        }
    }
    @Override public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason, SpawnGroupData data, net.minecraft.nbt.CompoundTag spawnTag) {
        SpawnGroupData result = super.finalizeSpawn(level, difficulty, reason, data, spawnTag);
        if (!initialized && !damageConfigured) damage = 10;
        initialize();
        return result;
    }
    @Override public void tick() {
        super.tick();
        if (!(getLevel() instanceof ServerLevel server)) return;
        if (committed) { discard(); return; }
        initialize();
        if (!originDimension.equals(server.dimension().location().toString())) { committed = true; discard(); return; }
        if (submissionRetry > 0) submissionRetry--;
        submitDetonation();
    }
    private void submitDetonation() {
        if (!(getLevel() instanceof ServerLevel server) || !initialized || committed || isRemoved() || detonationTask != null || submissionRetry > 0) return;
        var task = ZapDetonationEntity.submit(server, this, origin, caster, damage, ignoreCaster, remainingTicks);
        if (task != null) {
            detonationTask = task.getUUID(); remainingTicks = 0;
            ThermalShockReforged.LOGGER.debug("Zap detonation committed: warning={}, task={}", getUUID(), detonationTask);
        } else {
            submissionRetry = 20;
            ThermalShockReforged.LOGGER.debug("Zap detonation insertion failed: warning={}", getUUID());
        }
    }
    void completeDetonation(UUID task) { if (task.equals(detonationTask)) { committed = true; detonationTask = null; remainingTicks = 0; } }
    @Override public void onAddedToWorld() {
        super.onAddedToWorld();
        if (detonationTask != null && getLevel() instanceof ServerLevel server && server.getEntity(detonationTask) == null) {
            committed = true;
            detonationTask = null;
            remainingTicks = 0;
            ThermalShockReforged.LOGGER.debug("Zap warning recovered without detonation task: warning={}", getUUID());
        }
        submitDetonation();
    }
    @Override public void remove(RemovalReason reason) {
        if ((reason.shouldDestroy() && reason != RemovalReason.KILLED || reason == RemovalReason.CHANGED_DIMENSION) && detonationTask != null && getLevel() instanceof ServerLevel server && server.getEntity(detonationTask) instanceof ZapDetonationEntity task) task.cancel();
        super.remove(reason);
    }
    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (caster != null) tag.putUUID("Caster", caster);
        tag.putBoolean("ZapIgnoreCaster", ignoreCaster); tag.putBoolean("ZapDamageConfigured", damageConfigured); tag.putDouble("ZapDamage", damage); tag.putInt("RemainingTicks", remainingTicks);
        tag.putBoolean("WarningInitialized", initialized); tag.putBoolean("WarningEmitted", emitted); tag.putBoolean("WarningCommitted", committed);
        if (detonationTask != null) tag.putUUID("ZapDetonationTask", detonationTask); tag.putInt("ZapSubmissionRetry", submissionRetry);
        tag.putDouble("WarningOriginX", origin.x); tag.putDouble("WarningOriginY", origin.y); tag.putDouble("WarningOriginZ", origin.z);
        tag.putString("WarningDimension", originDimension);
    }
    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        ignoreCaster = tag.getBoolean("ZapIgnoreCaster");
        caster = tag.hasUUID("Caster") ? tag.getUUID("Caster") : null;
        double value = tag.contains("ZapDamage") ? tag.getDouble("ZapDamage")
                : CombatConfig.FORECAST_DAMAGE.getDefault() * (tag.contains("Multiplier") ? tag.getDouble("Multiplier") : 1);
        damage = Double.isFinite(value) ? net.minecraft.util.Mth.clamp(value, 0, Float.MAX_VALUE) : 0;
        damageConfigured = tag.getBoolean("ZapDamageConfigured") || tag.contains("ZapDamage");
        remainingTicks = tag.contains("RemainingTicks") ? net.minecraft.util.Mth.clamp(tag.getInt("RemainingTicks"), 0, 20) : 20;
        detonationTask = tag.hasUUID("ZapDetonationTask") ? tag.getUUID("ZapDetonationTask") : null;
        if (detonationTask == null) remainingTicks = Math.max(1, remainingTicks);
        submissionRetry = net.minecraft.util.Mth.clamp(tag.getInt("ZapSubmissionRetry"), 0, 20);
        initialized = tag.getBoolean("WarningInitialized"); emitted = tag.getBoolean("WarningEmitted"); committed = tag.getBoolean("WarningCommitted");
        origin = new Vec3(tag.getDouble("WarningOriginX"), tag.getDouble("WarningOriginY"), tag.getDouble("WarningOriginZ"));
        if (!Double.isFinite(origin.x) || !Double.isFinite(origin.y) || !Double.isFinite(origin.z)) { committed = true; }
        originDimension = tag.getString("WarningDimension");
        if (!initialized && !tag.contains("WarningInitialized") && tag.contains("RemainingTicks")) {
            initialized = true; emitted = true; origin = position(); originDimension = getLevel().dimension().location().toString();
        }
    }
}
