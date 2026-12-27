package com.hp.thermalshockreforged.entity.bio;

import com.hp.thermalshockreforged.content.status.StatusContent;
import net.minecraft.world.effect.MobEffectInstance;

import com.hp.thermalshockreforged.content.bio.BioContent;
import com.hp.thermalshockreforged.entity.base.AnimatedPathfinderEntity;
import com.hp.thermalshockreforged.entity.cavebloomer.CavebloomerContent;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.Registry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class HavenlingEntity extends AnimatedPathfinderEntity {
    private final boolean dormant;

    public HavenlingEntity(EntityType<? extends HavenlingEntity> type, Level level, boolean dormant) {
        super(type, level, dormant ? "dormant_havenling" : "havenling", 0);
        this.dormant = dormant;
        setPersistenceRequired();
        if (!dormant) {
            goalSelector.addGoal(1, new RandomStrollGoal(this, 1));
            goalSelector.addGoal(2, new RandomLookAroundGoal(this));
        }
        goalSelector.addGoal(dormant ? 1 : 3, new FloatGoal(this));
    }

    @Override protected String movementAnimation(boolean moving) { return dormant ? "sleep" : super.movementAnimation(moving); }
    @Override public boolean removeWhenFarAway(double distance) { return false; }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return getDeathSound(); }
    @Override protected SoundEvent getDeathSound() {
        return dormant ? SoundEvents.ANCIENT_DEBRIS_BREAK : Registry.SOUND_EVENT.get(BioContent.id("gamma_hurt"));
    }
    @Override public boolean hurt(DamageSource source, float amount) {
        if (source.getDirectEntity() instanceof ThrownPotion || source.getDirectEntity() instanceof AreaEffectCloud
                || "fall".equals(source.getMsgId()) || "cactus".equals(source.getMsgId()) || "drown".equals(source.getMsgId()) || "lightningBolt".equals(source.getMsgId())) return false;
        return super.hurt(source, amount);
    }

    @Override public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!isAlive() || isRemoved()) return InteractionResult.PASS;
        if (getLevel() instanceof ServerLevel server) {
            var replacement = (dormant ? BioMobs.HAVENLING : BioMobs.DORMANT_HAVENLING).get().spawn(server, null, null, null, blockPosition(), MobSpawnType.MOB_SUMMONED, false, false);
            if (replacement == null) return InteractionResult.FAIL;
            replacement.setYRot(getYRot());
            replacement.setYBodyRot(getYRot());
            replacement.setYHeadRot(getYRot());
            replacement.setXRot(getXRot());
            replacement.setDeltaMovement(Vec3.ZERO);
            server.playSound(null, blockPosition(), dormant ? SoundEvents.FIRECHARGE_USE : SoundEvents.FIRE_EXTINGUISH, SoundSource.NEUTRAL, 1, 1);
            if (!dormant) server.sendParticles(ParticleTypes.SMOKE, getX(), getY() + 1.5, getZ(), 1, 0, 0, 0, 0);
            else if (Registry.PARTICLE_TYPE.get(BioContent.id("cloro_flame")) instanceof SimpleParticleType flame)
                server.sendParticles(flame, getX(), getY() + 1.5, getZ(), 1, 0, 0, 0, 0);
            discard();
        }
        return InteractionResult.sidedSuccess(getLevel().isClientSide);
    }

    @Override public void tick() {
        super.tick();
        if (dormant || !isAlive() || !(getLevel() instanceof ServerLevel server)) return;
        if (random.nextFloat() < .1F) server.sendParticles(ParticleTypes.END_ROD, getX(), getY(), getZ(), 1, 1, 1, 1, .2);
        if (hasEffect(StatusContent.COOLDOWN.get()) || random.nextFloat() >= .01F) return;
        var pixie = BioMobs.SUMMONED_PIXIE.get().spawn(server, null, null, null, blockPosition(), MobSpawnType.MOB_SUMMONED, false, false);
        if (pixie != null) pixie.setYRot(random.nextFloat() * 360);
        server.sendParticles(CavebloomerContent.MAGNETIC_BOOM.get(), getX(), getY(), getZ(), 1, 0, 0, 0, 0);
        addEffect(new MobEffectInstance(StatusContent.COOLDOWN.get(), 120, 0, false, false));
    }
}
