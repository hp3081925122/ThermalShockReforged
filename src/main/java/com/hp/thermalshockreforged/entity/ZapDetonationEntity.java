package com.hp.thermalshockreforged.entity;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.world.timing.ServerEndTickTask;
import com.hp.thermalshockreforged.world.timing.ServerEndTickTasks;
import java.util.Comparator;
import java.util.UUID;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public final class ZapDetonationEntity extends Entity implements ServerEndTickTask {
    @Override public net.minecraft.network.protocol.Packet<?> getAddEntityPacket() {
        return net.minecraftforge.network.NetworkHooks.getEntitySpawningPacket(this);
    }

    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<EntityType<ZapDetonationEntity>> TYPE = TYPES.register("zap_detonation", () -> EntityType.Builder.<ZapDetonationEntity>of(ZapDetonationEntity::new, MobCategory.MISC)
            .sized(.1F, .1F).clientTrackingRange(4).updateInterval(20).build(ThermalShockReforged.MOD_ID + ":zap_detonation"));
    private static final ResourceLocation SOUND = new ResourceLocation(ThermalShockReforged.MOD_ID, "sparkexplode");
    private UUID source;
    private UUID caster;
    private double damage;
    private boolean ignoreCaster;
    private boolean armed;
    private int remaining;
    private String dimension = "";

    public ZapDetonationEntity(EntityType<? extends ZapDetonationEntity> type, Level level) { super(type, level); noPhysics = true; setNoGravity(true); }
    public static void register(IEventBus bus) { TYPES.register(bus); }
    static ZapDetonationEntity submit(ServerLevel server, ZapWarningEntity source, Vec3 origin, UUID caster, double damage, boolean ignoreCaster, int remaining) {
        var task = TYPE.get().create(server);
        if (task == null) return null;
        task.source = source.getUUID(); task.setPos(origin); task.dimension = server.dimension().location().toString();
        task.configure(caster, damage, ignoreCaster); task.remaining = net.minecraft.util.Mth.clamp(remaining, 1, 20); task.armed = true;
        if (server.addFreshEntity(task)) return task;
        task.discard(); return null;
    }
    void configure(UUID caster, double damage, boolean ignoreCaster) {
        this.caster = caster; this.damage = Double.isFinite(damage) ? net.minecraft.util.Mth.clamp(damage, 0, Float.MAX_VALUE) : 0; this.ignoreCaster = ignoreCaster;
    }
    void cancel() { armed = false; discard(); }
    @Override protected void defineSynchedData() { }
    @Override public boolean canChangeDimensions() { return false; }
    @Override public void onAddedToWorld() { super.onAddedToWorld(); if (armed && getLevel() instanceof ServerLevel server) ServerEndTickTasks.schedule(server, getUUID()); }
    @Override public void tick() {
        super.tick();
        if (getLevel() instanceof ServerLevel server) {
            if (!armed || !dimension.equals(server.dimension().location().toString())) cancel();
            else ServerEndTickTasks.schedule(server, getUUID());
        }
    }
    @Override public void endTick(ServerLevel server) {
        if (isRemoved() || !armed) return;
        if (!dimension.equals(server.dimension().location().toString())) { cancel(); return; }
        if (--remaining > 0) { ServerEndTickTasks.schedule(server, getUUID()); return; }
        armed = false;
        ZapWarningEntity warning = source != null && server.getEntity(source) instanceof ZapWarningEntity value ? value : null;
        if (warning != null) warning.completeDetonation(getUUID());
        server.playSound(null, blockPosition(), Registry.SOUND_EVENT.get(SOUND), SoundSource.NEUTRAL, 1, 2);
        var targets = server.getEntitiesOfClass(Entity.class, new AABB(position(), position()).inflate(1.5), entity -> !(entity instanceof ItemEntity)
                && !(entity instanceof ZapDetonationEntity) && (!ignoreCaster || caster == null || !caster.equals(entity.getUUID())));
        targets.sort(Comparator.comparingDouble(entity -> entity.distanceToSqr(position())));
        var damageSource = net.minecraft.world.damagesource.DamageSource.LIGHTNING_BOLT;
        for (Entity target : targets) target.hurt(damageSource, (float) damage);
        ThermalShockReforged.LOGGER.debug("Zap detonation completed: task={}, warning={}, targets={}", getUUID(), source, targets.size());
        if (warning != null && !warning.isRemoved()) warning.discard();
        discard();
    }
    @Override public void remove(RemovalReason reason) {
        if (reason.shouldDestroy() && getLevel() instanceof ServerLevel server && source != null && server.getEntity(source) instanceof ZapWarningEntity warning) {
            armed = false; warning.completeDetonation(getUUID());
        }
        super.remove(reason);
    }
    @Override protected void addAdditionalSaveData(CompoundTag tag) {
        if (source != null) tag.putUUID("Warning", source); if (caster != null) tag.putUUID("Caster", caster);
        tag.putDouble("Damage", damage); tag.putBoolean("IgnoreCaster", ignoreCaster); tag.putBoolean("Armed", armed);
        tag.putInt("RemainingEndTicks", remaining); tag.putString("Dimension", dimension);
    }
    @Override protected void readAdditionalSaveData(CompoundTag tag) {
        source = tag.hasUUID("Warning") ? tag.getUUID("Warning") : null;
        configure(tag.hasUUID("Caster") ? tag.getUUID("Caster") : null, tag.getDouble("Damage"), tag.getBoolean("IgnoreCaster"));
        remaining = net.minecraft.util.Mth.clamp(tag.getInt("RemainingEndTicks"), 0, 20); dimension = tag.getString("Dimension");
        armed = tag.getBoolean("Armed") && source != null && remaining > 0;
        noPhysics = true; setNoGravity(true);
    }
}
