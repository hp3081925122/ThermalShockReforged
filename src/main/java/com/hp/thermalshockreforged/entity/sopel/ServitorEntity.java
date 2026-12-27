package com.hp.thermalshockreforged.entity.sopel;

import com.hp.thermalshockreforged.content.status.aura.AuraContent;
import com.hp.thermalshockreforged.entity.base.AnimatedMonsterEntity;
import com.hp.thermalshockreforged.entity.ice.IceContent;
import com.hp.thermalshockreforged.entity.projectile.ProjectileContent;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import com.hp.thermalshockreforged.backport.AttackGoal;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.ai.navigation.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import static com.hp.thermalshockreforged.entity.sopel.SopelEntityContent.*;

public final class ServitorEntity extends AnimatedMonsterEntity {
    private boolean initialized, configured;
    private int cooldown, volley, drift;
    private UUID victim;
    private BlockPos origin = BlockPos.ZERO;
    public ServitorEntity(EntityType<? extends ServitorEntity> type, Level level) {
        super(type, level, "servitor_no_glow", 0);
        moveControl = new FlyingMoveControl(this, 10, true);
        setNoGravity(true);
        if (type == SUMMONED.get()) setPersistenceRequired();
    }
    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 10).add(Attributes.ATTACK_DAMAGE, 14)
                .add(Attributes.MOVEMENT_SPEED, 0).add(Attributes.FLYING_SPEED, 0).add(Attributes.FOLLOW_RANGE, 32)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1).add(net.minecraftforge.common.ForgeMod.STEP_HEIGHT_ADDITION.get(), (0) - 0.6F);
    }
    @Override public void onAddedToWorld() {
        super.onAddedToWorld();
        if (getLevel().isClientSide) return;
        if (!initialized) {
            initialized = true;
            teleportTo(getX(), getY() + 1, getZ());
            if (getType() == SUMMONED.get()) addEffect(new MobEffectInstance(AuraContent.DAMAGING_AURA.get(), 280, 0, false, false));
        }
        if (!configured && SopelConfig.SPEC.isLoaded()) {
            float previous = getHealth();
            boolean full = previous >= getMaxHealth();
            getAttribute(Attributes.MAX_HEALTH).setBaseValue(SopelConfig.SERVITOR_HEALTH.get());
            getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(SopelConfig.SERVITOR_DAMAGE.get());
            setHealth(full ? getMaxHealth() : Math.min(getMaxHealth(), previous));
            configured = true;
        }
    }
    @Override protected PathNavigation createNavigation(Level level) { return new FlyingPathNavigation(this, level); }
    @Override protected void registerGoals() {
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, false, false));
        goalSelector.addGoal(2, new AttackGoal(this, 1.2, false) {
            @Override protected boolean canPerformAttack(LivingEntity target) { return isTimeToAttack() && isWithinMeleeAttackRange(target); }
        });
        targetSelector.addGoal(3, new HurtByTargetGoal(this));
    }
    @Override public boolean isWithinMeleeAttackRange(LivingEntity target) { return distanceToSqr(target) <= 1024; }
    @Override public boolean doHurtTarget(Entity target) {
        if (target instanceof LivingEntity living) startVolley(living);
        return false;
    }
    private void aimAt(Vec3 point) {
        Vec3 d = point.subtract(getEyePosition());
        setYRot((float)Math.toDegrees(Math.atan2(-d.x, d.z)));
        setXRot((float)-Math.toDegrees(Math.atan2(d.y, d.horizontalDistance())));
        setYHeadRot(getYRot());
        setYBodyRot(getYRot());
    }
    void startVolley(LivingEntity target) {
        if (getLevel().isClientSide || !isAlive() || cooldown != 0 || !target.isAlive()) return;
        cooldown = SopelConfig.SERVITOR_COOLDOWN.get();
        volley = 49;
        victim = target.getUUID();
        origin = target.blockPosition();
        aimAt(target.getEyePosition());
        for (String name : List.of("supernova_charge", "servitor_windup")) {
            getLevel().playSound(null, blockPosition(), Registry.SOUND_EVENT.get(id(name)), SoundSource.HOSTILE, 1, 1);
        }
        triggerProcedure("attack");
    }
    @Override public void tick() {
        super.tick();
        if (!(getLevel() instanceof ServerLevel server) || !isAlive()) return;
        if (getType() == SUMMONED.get() && !hasEffect(AuraContent.DAMAGING_AURA.get())) {
            server.sendParticles(SERVITOR_DESPAWN.get(), getX(), getY(), getZ(), 1, 0, 0, 0, 0);
            for (var boss : server.getEntitiesOfClass(HighDirectorSopelEntity.class, new AABB(position(), position()).inflate(20), HighDirectorSopelEntity::active)) {
                server.sendParticles(ProjectileContent.GREEN_PARTICLE.get(), boss.getX(), boss.getY(), boss.getZ(), 10, 1, 2, 1, 0);
                boss.addEffect(new MobEffectInstance(MobEffects.HEAL, 2, 3, true, true));
            }
            discard();
            return;
        }
        if (!hasEffect(MobEffects.MOVEMENT_SLOWDOWN)) {
            if (drift++ == 0) setDeltaMovement(random.nextDouble() * 2 - 1, random.nextDouble() * .4 - .2, random.nextDouble() * 2 - 1);
            else {
                addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 2, true, false));
                drift = 0;
            }
        }
        if (cooldown > 0) cooldown--;
        if (volley > 0 && --volley <= 29 && volley % 2 == 1 && victim != null && server.getEntity(victim) instanceof LivingEntity target && target.isAlive()) {
            aimAt(target.getEyePosition());
            var bullet = IceContent.ICE_BULLET.get().create(server);
            if (bullet == null) return;
            bullet.configureServitor(this);
            bullet.setPos(getX(), getEyeY(), getZ());
            var look = getLookAngle();
            bullet.shoot(look.x, look.y, look.z, 1, 2);
            server.addFreshEntity(bullet);
            server.playSound(null, origin, Registry.SOUND_EVENT.get(id("servitor_shoots")), SoundSource.HOSTILE, .7F, 1);
        }
    }
    static boolean protectedFrom(DamageSource source) {
        Entity direct = source.getDirectEntity();
        return direct instanceof AbstractArrow || direct instanceof ThrownPotion || direct instanceof AreaEffectCloud
                || "inFire".equals(source.getMsgId()) || "fall".equals(source.getMsgId()) || "cactus".equals(source.getMsgId())
                || "drown".equals(source.getMsgId()) || "lightningBolt".equals(source.getMsgId()) || "explosion".equals(source.getMsgId())
                || "trident".equals(source.getMsgId()) || "anvil".equals(source.getMsgId()) || "dragonBreath".equals(source.getMsgId())
                || "wither".equals(source.getMsgId()) || "witherSkull".equals(source.getMsgId());
    }
    @Override public boolean hurt(DamageSource source, float amount) { return !protectedFrom(source) && super.hurt(source, amount); }
    @Override public void setNoGravity(boolean ignored) { super.setNoGravity(true); }
    @Override protected List<String> procedureAnimations() { return List.of("attack"); }
    @Override protected String movementAnimation(boolean moving) { return "idle"; }
    @Override protected int animationTransitionTicks() { return 0; }
    @Override protected int deathDuration() { return 2; }
    @Override protected void tickDeath() {
        if (deathTime == 0 && getLevel() instanceof ServerLevel server) server.sendParticles(SERVITOR_DEATH.get(), getX(), getY(), getZ(), 1, 0, 0, 0, 0);
        super.tickDeath();
    }
    @Override protected SoundEvent getAmbientSound() { return Registry.SOUND_EVENT.get(id("protoi_cry")); }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return Registry.SOUND_EVENT.get(id("surge_pylon_pulses")); }
    @Override protected SoundEvent getDeathSound() { return Registry.SOUND_EVENT.get(id("surge_pylon_breaks")); }
    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("ServitorInitialized", initialized);
        tag.putBoolean("AttributesConfigured", configured);
        tag.putInt("ServitorCooldown", cooldown);
        tag.putInt("ServitorVolley", volley);
        if (victim != null) tag.putUUID("ServitorTarget", victim);
        tag.putLong("ServitorOrigin", origin.asLong());
    }
    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        initialized = tag.getBoolean("ServitorInitialized");
        configured = tag.getBoolean("AttributesConfigured");
        cooldown = net.minecraft.util.Mth.clamp(tag.getInt("ServitorCooldown"), 0, 72000);
        volley = net.minecraft.util.Mth.clamp(tag.getInt("ServitorVolley"), 0, 49);
        victim = tag.hasUUID("ServitorTarget") ? tag.getUUID("ServitorTarget") : null;
        origin = BlockPos.of(tag.getLong("ServitorOrigin"));
    }
    @Override protected float getStandingEyeHeight(net.minecraft.world.entity.Pose pose, net.minecraft.world.entity.EntityDimensions size) { return 1; }
}
