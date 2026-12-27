package com.hp.thermalshockreforged.entity.weaponcore;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.entity.ambient.AmbientContent;
import com.hp.thermalshockreforged.world.timing.*;
import java.util.Comparator;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public final class SupernovaBlastEntity extends Entity implements ServerEndTickTask {
    @Override public net.minecraft.network.protocol.Packet<?> getAddEntityPacket() {
        return net.minecraftforge.network.NetworkHooks.getEntitySpawningPacket(this);
    }

    private UUID sourceId;
    private int remaining;
    private boolean armed;
    public SupernovaBlastEntity(EntityType<? extends SupernovaBlastEntity> type, Level level) { super(type, level); noPhysics = true; }
    public void arm(PrismaticSupernovaEntity source) { sourceId = source.getUUID(); remaining = 40; armed = true; setPos(source.position()); }
    @Override protected void defineSynchedData() { }
    @Override public void onAddedToWorld() { super.onAddedToWorld(); if (armed && getLevel() instanceof ServerLevel server) ServerEndTickTasks.schedule(server, getUUID()); }
    @Override public void tick() { super.tick(); if (getLevel() instanceof ServerLevel server) { if (armed) ServerEndTickTasks.schedule(server, getUUID()); else discard(); } }
    @Override public void endTick(ServerLevel level) {
        if (!armed || isRemoved()) return;
        var source = sourceId == null ? null : level.getEntity(sourceId);
        if (source instanceof PrismaticSupernovaEntity) setPos(source.position());
        if (--remaining > 0) { ServerEndTickTasks.schedule(level, getUUID()); return; }
        armed = false;
        var origin = position();
        discard();
        level.playSound(null, new BlockPos(origin), SoundEvents.DRAGON_FIREBALL_EXPLODE, SoundSource.NEUTRAL, 1, 3);
        level.playSound(null, new BlockPos(origin), Registry.SOUND_EVENT.get(new ResourceLocation(ThermalShockReforged.MOD_ID, "supernova_blast")), SoundSource.NEUTRAL, .7F, 1);
        if (source instanceof PrismaticSupernovaEntity) source.discard();
        level.sendParticles(AmbientContent.PRISMATIC_BOOM.get(), origin.x, origin.y, origin.z, 1, .001, .001, .001, 0);
        var damage = com.hp.thermalshockreforged.content.ModDamageTypes.source("explosion");
        var targets = level.getEntitiesOfClass(LivingEntity.class, new AABB(origin, origin).inflate(4), entity -> !(entity instanceof Player || entity instanceof PrismaticSupernovaEntity));
        targets.sort(Comparator.comparingDouble(entity -> entity.distanceToSqr(origin)));
        for (var target : targets) target.hurt(damage, 9);
    }
    @Override protected void addAdditionalSaveData(CompoundTag tag) { if (sourceId != null) tag.putUUID("Source", sourceId); tag.putInt("Remaining", remaining); tag.putBoolean("Armed", armed); }
    @Override protected void readAdditionalSaveData(CompoundTag tag) { sourceId = tag.hasUUID("Source") ? tag.getUUID("Source") : null; remaining = net.minecraft.util.Mth.clamp(tag.getInt("Remaining"), 0, 40); armed = tag.getBoolean("Armed") && sourceId != null; }
}
