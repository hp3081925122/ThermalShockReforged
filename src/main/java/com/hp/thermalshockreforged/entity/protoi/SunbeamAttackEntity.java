package com.hp.thermalshockreforged.entity.protoi;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.config.CombatConfig;
import com.hp.thermalshockreforged.world.timing.ServerEndTickTask;
import com.hp.thermalshockreforged.world.timing.ServerEndTickTasks;
import java.util.UUID;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class SunbeamAttackEntity extends Entity implements ServerEndTickTask {
    @Override public net.minecraft.network.protocol.Packet<?> getAddEntityPacket() {
        return net.minecraftforge.network.NetworkHooks.getEntitySpawningPacket(this);
    }

    private UUID caster;
    private UUID target;
    private Vec3 targetEyes = Vec3.ZERO;
    private Vec3 muzzle = Vec3.ZERO;
    private BlockPos soundOrigin = BlockPos.ZERO;
    private String dimension = "";
    private double damage = 20;
    private double knockback = 1;
    private int remaining = 28;
    private boolean consumed;
    public SunbeamAttackEntity(EntityType<? extends SunbeamAttackEntity> type, Level level) { super(type, level); noPhysics = true; setNoGravity(true); }
    public static UUID submit(ServerLevel level, ProtoiSunbeamEntity owner, LivingEntity victim) {
        var task = ProtoiContent.SUNBEAM_ATTACK.get().create(level);
        if (task == null) return null;
        task.caster = owner.getUUID(); task.target = victim.getUUID(); task.targetEyes = victim.getEyePosition();
        task.soundOrigin = victim.blockPosition(); task.dimension = level.dimension().location().toString(); task.capture(owner);
        return level.addFreshEntity(task) ? task.getUUID() : null;
    }
    void capture(ProtoiSunbeamEntity owner) {
        if (!owner.getUUID().equals(caster) || owner.getLevel() != getLevel()) return;
        muzzle = owner.getEyePosition(); setPos(owner.position());
        double value = owner.getAttributeValue(Attributes.ATTACK_DAMAGE) * CombatConfig.SUNBEAM_MULTIPLIER.get();
        damage = Double.isFinite(value) ? net.minecraft.util.Mth.clamp(value, 0, Float.MAX_VALUE) : 0;
        knockback = CombatConfig.SUNBEAM_KNOCKBACK.get();
    }
    private void sampleTarget(ServerLevel level) { Entity victim = target == null ? null : level.getEntity(target); if (victim != null) targetEyes = victim.getEyePosition(); }
    @Override protected void defineSynchedData() { }
    @Override public boolean canChangeDimensions() { return false; }
    @Override public void onAddedToWorld() { super.onAddedToWorld(); if (caster != null && !consumed && getLevel() instanceof ServerLevel server) ServerEndTickTasks.schedule(server, getUUID()); }
    @Override public void tick() {
        super.tick();
        if (getLevel() instanceof ServerLevel server) {
            if (caster == null || consumed || !dimension.equals(server.dimension().location().toString())) { discard(); return; }
            sampleTarget(server);
            if (server.getEntity(caster) instanceof ProtoiSunbeamEntity owner) capture(owner);
            ServerEndTickTasks.schedule(server, getUUID());
        }
    }
    @Override public void endTick(ServerLevel level) {
        if (isRemoved() || consumed || caster == null || !dimension.equals(level.dimension().location().toString())) return;
        if (--remaining > 0) { ServerEndTickTasks.schedule(level, getUUID()); return; }
        consumed = true; sampleTarget(level);
        ProtoiSunbeamEntity owner = level.getEntity(caster) instanceof ProtoiSunbeamEntity sunbeam ? sunbeam : null;
        Vec3 look;
        if (owner != null) {
            owner.lookAt(EntityAnchorArgument.Anchor.EYES, targetEyes); capture(owner); look = owner.getLookAngle();
        } else {
            Vec3 delta = targetEyes.subtract(muzzle);
            double horizontal = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
            setXRot(Mth.wrapDegrees((float)(-(Mth.atan2(delta.y, horizontal) * 180.0F / (float)Math.PI))));
            setYRot(Mth.wrapDegrees((float)(Mth.atan2(delta.z, delta.x) * 180.0F / (float)Math.PI) - 90.0F));
            look = calculateViewVector(getXRot(), getYRot());
        }
        var bullet = ProtoiContent.SUNBEAM_BULLET.get().create(level);
        if (bullet != null) {
            if (owner != null) bullet.setOwner(owner);
            bullet.setPos(muzzle); bullet.configure(damage, knockback, (byte)5);
            bullet.shoot(look.x, look.y, look.z, 5, 0);
            if (!level.addFreshEntity(bullet)) ThermalShockReforged.LOGGER.debug("Sunbeam projectile spawn was rejected: caster={}, task={}", caster, getUUID());
        }
        level.playSound(null, soundOrigin, Registry.SOUND_EVENT.get(new ResourceLocation(ThermalShockReforged.MOD_ID, "cavebloomer_detonates")), SoundSource.HOSTILE, .7F, 3);
        if (owner != null) owner.finishAttack(getUUID());
        discard();
    }
    @Override protected void addAdditionalSaveData(CompoundTag tag) {
        if (caster != null) tag.putUUID("Caster", caster);
        if (target != null) tag.putUUID("Target", target);
        tag.putDouble("EyesX", targetEyes.x); tag.putDouble("EyesY", targetEyes.y); tag.putDouble("EyesZ", targetEyes.z);
        tag.putDouble("MuzzleX", muzzle.x); tag.putDouble("MuzzleY", muzzle.y); tag.putDouble("MuzzleZ", muzzle.z);
        tag.putLong("SoundOrigin", soundOrigin.asLong()); tag.putString("Dimension", dimension);
        tag.putDouble("Damage", damage); tag.putDouble("Knockback", knockback); tag.putInt("Remaining", remaining); tag.putBoolean("Consumed", consumed);
    }
    @Override protected void readAdditionalSaveData(CompoundTag tag) {
        caster = tag.hasUUID("Caster") ? tag.getUUID("Caster") : null; target = tag.hasUUID("Target") ? tag.getUUID("Target") : null;
        targetEyes = new Vec3(tag.getDouble("EyesX"), tag.getDouble("EyesY"), tag.getDouble("EyesZ"));
        muzzle = new Vec3(tag.getDouble("MuzzleX"), tag.getDouble("MuzzleY"), tag.getDouble("MuzzleZ"));
        soundOrigin = BlockPos.of(tag.getLong("SoundOrigin")); dimension = tag.getString("Dimension");
        double value = tag.getDouble("Damage"); damage = Double.isFinite(value) ? net.minecraft.util.Mth.clamp(value, 0, Float.MAX_VALUE) : 0;
        value = tag.getDouble("Knockback"); knockback = Double.isFinite(value) ? net.minecraft.util.Mth.clamp(value, 0, 2) : 0;
        remaining = net.minecraft.util.Mth.clamp(tag.getInt("Remaining"), 1, 28); consumed = tag.getBoolean("Consumed") || !finite(targetEyes) || !finite(muzzle);
    }
    private static boolean finite(Vec3 value) { return Double.isFinite(value.x) && Double.isFinite(value.y) && Double.isFinite(value.z); }
}
