package com.hp.thermalshockreforged.content.remainingcombat;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.entity.cavebloomer.CavebloomerContent;
import com.hp.thermalshockreforged.entity.sanctum.SanctumContent;
import com.hp.thermalshockreforged.world.timing.*;
import java.util.Comparator;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;

public final class CombatItemTaskEntity extends Entity implements ServerEndTickTask {
    @Override public net.minecraft.network.protocol.Packet<?> getAddEntityPacket() {
        return net.minecraftforge.network.NetworkHooks.getEntitySpawningPacket(this);
    }

    public static final int ICE = 0, FLOWER = 1, NET = 2, JUDGE = 3;
    public static final TagKey<EntityType<?>> PROJECTILES = TagKey.create(Registry.ENTITY_TYPE_REGISTRY, new ResourceLocation(ThermalShockReforged.MOD_ID, "therm_projectile"));
    private int kind, elapsed;
    private boolean armed;
    private Vec3 anchor = Vec3.ZERO;
    private String dimension = "";
    public CombatItemTaskEntity(EntityType<? extends CombatItemTaskEntity> type, Level level) { super(type, level); noPhysics = true; setNoGravity(true); }
    public static boolean submit(ServerLevel level, Vec3 anchor, int kind) {
        var task = RemainingCombatContent.TASK.get().create(level);
        if (task == null) return false;
        task.anchor = anchor; task.dimension = level.dimension().location().toString();
        task.setPos(anchor); task.kind = kind; task.armed = true;
        return level.addFreshEntity(task);
    }
    public static void sound(ServerLevel level, Vec3 anchor, String name, float volume, float pitch) {
        var id = name.contains(":") ? new ResourceLocation(name) : new ResourceLocation(ThermalShockReforged.MOD_ID, name);
        level.playSound(null, new net.minecraft.core.BlockPos(anchor), Registry.SOUND_EVENT.get(id), SoundSource.NEUTRAL, volume, pitch);
    }
    @Override protected void defineSynchedData() { }
    @Override public boolean canChangeDimensions() { return false; }
    @Override public void onAddedToWorld() { super.onAddedToWorld(); if (armed && getLevel() instanceof ServerLevel server) ServerEndTickTasks.schedule(server, getUUID()); }
    @Override public void tick() {
        super.tick();
        if (getLevel() instanceof ServerLevel server) {
            if (!armed || !dimension.equals(server.dimension().location().toString())) { discard(); return; }
            setPos(anchor); ServerEndTickTasks.schedule(server, getUUID());
        }
    }
    @Override public void endTick(ServerLevel level) {
        if (!armed || isRemoved() || !dimension.equals(level.dimension().location().toString())) return;
        int stage = ++elapsed;
        boolean terminal = stage >= (kind == JUDGE ? 30 : 20);
        if (terminal) { armed = false; discard(); }
        setPos(anchor);
        if (kind == NET) {
            if (stage == 10) sound(level, position(), "minecraft:item.crossbow.loading_start", 1.5F, -4);
            if (stage == 20) sound(level, position(), "minecraft:block.stone_button.click_off", 1.5F, 2);
        } else if (kind == JUDGE) {
            if (stage == 20) { sound(level, position(), "minecraft:block.piston.extend", .7F, 3); sound(level, position(), "minecraft:block.lever.click", .7F, 5); }
            if (stage == 21) sound(level, position(), "minecraft:block.lever.click", .8F, 6);
            if (stage == 28) sound(level, position(), "minecraft:block.stone_button.click_on", 1, 2);
            if (stage == 30) sound(level, position(), "minecraft:block.piston.contract", 1, 2);
        } else if (stage == 20) burst(level);
        if (!terminal) ServerEndTickTasks.schedule(level, getUUID());
        else ThermalShockReforged.LOGGER.debug("Combat item task completed: kind={}, stage={}, position={}, dimension={}", kind, stage, anchor, dimension);
    }
    private void burst(ServerLevel level) {
        sound(level, position(), "flarecoreexplode", 1, 1);
        if (kind == FLOWER) sound(level, position(), "minecraft:block.rooted_dirt.break", 1, 1);
        var weak = TagKey.create(Registry.ENTITY_TYPE_REGISTRY, new ResourceLocation(ThermalShockReforged.MOD_ID, kind == ICE ? "cryo_weak" : "cloro_weak"));
        var targets = level.getEntitiesOfClass(Entity.class, new AABB(position(), position()).inflate(3), target -> target.getType().is(weak) || target.getType().is(PROJECTILES));
        targets.sort(Comparator.comparingDouble(target -> target.distanceToSqr(position())));
        for (Entity target : targets) {
            if (target.getType().is(PROJECTILES)) {
                target.discard();
                continue;
            }
            if (kind == ICE) {
                target.setTicksFrozen(600);
                if (target instanceof LivingEntity living) {
                    RemainingCombatState.applyCryoCooldown(living);
                    living.addEffect(new MobEffectInstance(RemainingCombatContent.CRYO_VISUAL.get(), 120, 0));
                    living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 9));
                }
            } else {
                double x = target.getX(), y = target.getY() - target.getEyeHeight(), z = target.getZ();
                if (target instanceof ServerPlayer player) {
                    player.connection.teleport(x, y, z, target.getYRot(), target.getXRot());
                    ThermalShockReforged.LOGGER.debug("Flower bomb player teleport completed: player={}, targetY={}", player.getUUID(), y);
                } else target.teleportTo(x, y, z);
            }
        }
        level.sendParticles(kind == ICE ? SanctumContent.TURQ_EXPLODE.get() : CavebloomerContent.MAGNETIC_BOOM.get(), getX(), getY(), getZ(), 1, .001, .001, .001, 0);
    }
    @Override protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("CombatItemKind", kind); tag.putInt("CombatItemElapsed", elapsed); tag.putBoolean("CombatItemArmed", armed);
        tag.putDouble("CombatItemX", anchor.x); tag.putDouble("CombatItemY", anchor.y); tag.putDouble("CombatItemZ", anchor.z); tag.putString("CombatItemDimension", dimension);
    }
    @Override protected void readAdditionalSaveData(CompoundTag tag) {
        kind = tag.getInt("CombatItemKind"); elapsed = tag.getInt("CombatItemElapsed");
        anchor = new Vec3(tag.getDouble("CombatItemX"), tag.getDouble("CombatItemY"), tag.getDouble("CombatItemZ")); dimension = tag.getString("CombatItemDimension");
        armed = tag.getBoolean("CombatItemArmed") && kind >= ICE && kind <= JUDGE && elapsed >= 0 && elapsed < (kind == JUDGE ? 30 : 20)
                && tag.contains("CombatItemX") && tag.contains("CombatItemY") && tag.contains("CombatItemZ")
                && Double.isFinite(anchor.x) && Double.isFinite(anchor.y) && Double.isFinite(anchor.z) && ResourceLocation.tryParse(dimension) != null;
    }
}
