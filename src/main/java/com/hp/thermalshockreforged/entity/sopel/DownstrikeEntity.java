package com.hp.thermalshockreforged.entity.sopel;

import com.hp.thermalshockreforged.content.ModDamageTypes;
import com.hp.thermalshockreforged.entity.projectile.ProjectileContent;
import net.minecraft.core.registries.*;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import static com.hp.thermalshockreforged.entity.sopel.SopelEntityContent.*;

public final class DownstrikeEntity extends Monster {
    private int age;
    private double base = 3;
    public DownstrikeEntity(EntityType<? extends DownstrikeEntity> type, Level level) {
        super(type, level);
        setNoGravity(true);
        setInvisible(true);
        setPersistenceRequired();
        xpReward = 0;
    }
    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, .3).add(Attributes.MAX_HEALTH, 1)
                .add(Attributes.ARMOR, 90).add(Attributes.ATTACK_DAMAGE, 3).add(Attributes.FOLLOW_RANGE, 16)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.FLYING_SPEED, .3);
    }
    void setDamageBase(double damage) { base = Double.isFinite(damage) ? Math.max(0, damage) : 3; }
    @Override public boolean isPushable() { return false; }
    @Override protected void pushEntities() { }
    @Override public boolean hurtServer(ServerLevel hurtLevel, DamageSource source, float amount) {
        return source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY) && super.hurtServer(hurtLevel, source, amount);
    }
    @Override public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel server) || isRemoved()) return;
        boolean big = getType() == BIG.get();
        if (age == 0) {
            server.sendParticles((big ? BIG_STRIKE : getType() == RED.get() ? RED_STRIKE : BLUE_STRIKE).get(), getX(), getY(), getZ(), 0, 0, 0, 0, 1);
            server.playSound(null, blockPosition(), BuiltInRegistries.SOUND_EVENT.getValue(id("downstrike")), SoundSource.HOSTILE, 1, big ? -1 : 1);
        }
        if (++age < (big ? 33 : 20)) return;
        var damage = new DamageSource(server.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(ModDamageTypes.THERM_IFRAME_BYPASS));
        for (var target : server.getEntities(this, new AABB(position(), position()).inflate(1.5))) {
            if (target instanceof HighDirectorSopelEntity || target instanceof ItemEntity || target instanceof DownstrikeEntity) continue;
            target.hurt(damage, (float)(base * 4));
        }
        if (big) {
            for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) {
                if (x == 0 && z == 0) continue;
                var bullet = ProjectileContent.BLOOD_BULLET.get().create(server, net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
                if (bullet == null) continue;
                bullet.setBaseDamage(base * 10);
                bullet.setSkillKnockback(0);
                bullet.setSilent(true);
                bullet.setPos(getX() + x, getY() + .5, getZ() + z);
                bullet.shoot(x, .2, z, .4F, 0);
                server.addFreshEntity(bullet);
            }
            server.playSound(null, blockPosition(), BuiltInRegistries.SOUND_EVENT.getValue(id("supernova_blast")), SoundSource.HOSTILE, 1, 1);
        }
        discard();
    }
    @Override public void addAdditionalSaveData(ValueOutput tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("DownstrikeAge", age);
        tag.putDouble("DamageBase", base);
    }
    @Override public void readAdditionalSaveData(ValueInput tag) {
        super.readAdditionalSaveData(tag);
        age = Math.clamp(tag.getIntOr("DownstrikeAge", 0), 0, 33);
        if (tag.read("DamageBase", com.mojang.serialization.Codec.PASSTHROUGH).isPresent()) setDamageBase(tag.getDoubleOr("DamageBase", 0.0));
    }
}
