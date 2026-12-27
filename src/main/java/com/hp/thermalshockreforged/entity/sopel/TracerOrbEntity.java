package com.hp.thermalshockreforged.entity.sopel;

import com.hp.thermalshockreforged.content.status.StatusContent;
import com.hp.thermalshockreforged.entity.cavebloomer.CavebloomerContent;
import java.util.Comparator;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.navigation.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import static com.hp.thermalshockreforged.entity.sopel.SopelEntityContent.*;

public final class TracerOrbEntity extends Monster {
    private int lifetime = 100;
    private double base = 3;
    public TracerOrbEntity(EntityType<? extends TracerOrbEntity> type, Level level) {
        super(type, level);
        xpReward = 0;
        moveControl = new FlyingMoveControl(this, 10, true);
        setCustomName(Component.translatable("message.thermal_shock_reforged.sopel." + (type == SPEEDY.get() ? "fast" : "hit")));
        setCustomNameVisible(true);
        setNoGravity(true);
    }
    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, .3).add(Attributes.MAX_HEALTH, 1)
                .add(Attributes.ARMOR, 0).add(Attributes.ATTACK_DAMAGE, 0).add(Attributes.FOLLOW_RANGE, 64)
                .add(Attributes.FLYING_SPEED, .3).add(net.minecraftforge.common.ForgeMod.STEP_HEIGHT_ADDITION.get(), (0) - 0.6F);
    }
    void setDamageBase(double damage) { base = Double.isFinite(damage) ? Math.max(0, damage) : 3; }
    @Override protected PathNavigation createNavigation(Level level) { return new FlyingPathNavigation(this, level); }
    @Override public boolean isPushable() { return false; }
    @Override protected void pushEntities() { }
    @Override public void setNoGravity(boolean ignored) { super.setNoGravity(true); }
    @Override public boolean hurt(DamageSource source, float amount) {
        if (getLevel() instanceof ServerLevel server && !isRemoved()) {
            server.sendParticles(BALL_BUST.get(), getX(), getEyeY(), getZ(), 1, 0, 0, 0, 0);
            server.playSound(null, blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.NEUTRAL, 1, 1);
            discard();
        }
        return false;
    }
    @Override public void tick() {
        super.tick();
        if (!(getLevel() instanceof ServerLevel server) || isRemoved()) return;
        var target = server.getEntitiesOfClass(Player.class, AABB.ofSize(position(), 32, 32, 32), p -> p.isAlive() && !p.isSpectator())
                .stream().min(Comparator.comparingDouble(p -> distanceToSqr(p))).orElse(null);
        if (target == null || --lifetime <= 0) { discard(); return; }
        var direction = target.position().subtract(position()).normalize();
        setYRot((float)Math.toDegrees(Math.atan2(-direction.x, direction.z)));
        setXRot((float)-Math.toDegrees(Math.atan2(direction.y, direction.horizontalDistance())));
        setYHeadRot(getYRot());
        setYBodyRot(getYRot());
        setDeltaMovement(direction.add(0, getEyeHeight(), 0).scale(getType() == SPEEDY.get() ? .75 : .35));
        for (var player : server.getEntitiesOfClass(Player.class, new AABB(position(), position()).inflate(.5))) {
            var source = com.hp.thermalshockreforged.content.ModDamageTypes.source("explosion");
            player.hurt(source, (float)(base * (player.hasEffect(StatusContent.PARRYING.get()) ? 15 : 20) / 3));
            server.sendParticles(CavebloomerContent.NUKE_CLOUD.get(), getX(), getY(), getZ(), 0, 0, 0, 0, 0);
            server.playSound(null, blockPosition(), Registry.SOUND_EVENT.get(id("cavebloomer_detonates")), SoundSource.HOSTILE, 1, 3);
            discard();
        }
    }
    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("OrbLifetime", lifetime);
        tag.putDouble("DamageBase", base);
    }
    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("OrbLifetime")) lifetime = net.minecraft.util.Mth.clamp(tag.getInt("OrbLifetime"), 0, 100);
        if (tag.contains("DamageBase")) setDamageBase(tag.getDouble("DamageBase"));
    }
}
