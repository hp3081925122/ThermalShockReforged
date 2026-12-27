package com.hp.thermalshockreforged.world.thermite;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public final class ThermiteDetonationEntity extends Entity implements com.hp.thermalshockreforged.world.timing.ServerEndTickTask {
    @Override public net.minecraft.network.protocol.Packet<?> getAddEntityPacket() {
        return net.minecraftforge.network.NetworkHooks.getEntitySpawningPacket(this);
    }

    private BlockPos anchor = BlockPos.ZERO;
    private String dimension = "";
    private int remaining = 3;
    private boolean armed;
    private boolean consumed;
    public ThermiteDetonationEntity(EntityType<? extends ThermiteDetonationEntity> type, Level level) { super(type, level); noPhysics = true; setNoGravity(true); }
    public static boolean submit(ServerLevel level, BlockPos pos) {
        var task = ThermiteContent.DETONATION.get().create(level);
        if (task == null) return false;
        task.anchor = pos.immutable(); task.dimension = level.dimension().location().toString(); task.armed = true;
        task.setPos(pos.getX(), pos.getY(), pos.getZ());
        return level.addFreshEntity(task);
    }
    @Override protected void defineSynchedData() { }
    @Override public boolean canChangeDimensions() { return false; }
    @Override public void onAddedToWorld() { super.onAddedToWorld(); if (armed && !consumed && getLevel() instanceof ServerLevel server) com.hp.thermalshockreforged.world.timing.ServerEndTickTasks.schedule(server, getUUID()); }
    @Override public void tick() {
        super.tick();
        if (getLevel() instanceof ServerLevel server) {
            if (!armed || consumed || !dimension.equals(server.dimension().location().toString())) { discard(); return; }
            setPos(anchor.getX(), anchor.getY(), anchor.getZ());
            com.hp.thermalshockreforged.world.timing.ServerEndTickTasks.schedule(server, getUUID());
        }
    }
    @Override public void endTick(ServerLevel level) {
        if (isRemoved() || !armed || consumed || !dimension.equals(level.dimension().location().toString())) { discard(); return; }
        if (--remaining > 0) { com.hp.thermalshockreforged.world.timing.ServerEndTickTasks.schedule(level, getUUID()); return; }
        consumed = true; discard();
        ThermalShockReforged.LOGGER.debug("Thermite detonation committed: position={}, dimension={}", anchor, dimension);
        level.explode(null, anchor.getX(), anchor.getY(), anchor.getZ(), 1, net.minecraft.world.level.Explosion.BlockInteraction.DESTROY);
    }
    @Override protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putLong("ThermiteAnchor", anchor.asLong()); tag.putString("ThermiteDimension", dimension);
        tag.putInt("ThermiteRemaining", remaining); tag.putBoolean("ThermiteArmed", armed); tag.putBoolean("ThermiteConsumed", consumed);
    }
    @Override protected void readAdditionalSaveData(CompoundTag tag) {
        anchor = BlockPos.of(tag.getLong("ThermiteAnchor")); dimension = tag.getString("ThermiteDimension");
        remaining = net.minecraft.util.Mth.clamp(tag.getInt("ThermiteRemaining"), 1, 3); armed = tag.getBoolean("ThermiteArmed") && tag.contains("ThermiteAnchor"); consumed = tag.getBoolean("ThermiteConsumed");
        noPhysics = true; setNoGravity(true);
    }
}
