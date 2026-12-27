package com.hp.thermalshockreforged.entity.hunters;
import com.hp.thermalshockreforged.backport.AttackGoal;

import com.hp.thermalshockreforged.animation.GeoEntity;
import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.util.GeckoLibUtil;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.world.timing.ServerEndTickTask;
import com.hp.thermalshockreforged.world.timing.ServerEndTickTasks;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.resources.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class FrostilyteEntity extends Monster implements GeoEntity, ServerEndTickTask {
    private static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(FrostilyteEntity.class, EntityDataSerializers.STRING);
    private static final java.util.UUID MOVEMENT_LOCK = java.util.UUID.nameUUIDFromBytes(new ResourceLocation(ThermalShockReforged.MOD_ID, "frostilyte_movement_lock").toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
    private static final String DAMAGE = new ResourceLocation(ThermalShockReforged.MOD_ID, "errant_damage").getPath();
    private final AnimationFactory animations = GeckoLibUtil.createFactory(this);
    private int cooldown;
    private int movementLock;
    private int attackRemaining = -1;
    private long startedAt = Long.MIN_VALUE;
    private UUID pendingTarget;
    private Vec3 attackOrigin = Vec3.ZERO;
    private String combatDimension = "";

    public FrostilyteEntity(EntityType<? extends FrostilyteEntity> type, Level level) {
        super(type, level);
        xpReward = 8;
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.2).add(Attributes.MAX_HEALTH, 15).add(Attributes.ARMOR, 1.2)
                .add(Attributes.ATTACK_DAMAGE, 4).add(Attributes.FOLLOW_RANGE, 8).add(net.minecraftforge.common.ForgeMod.STEP_HEIGHT_ADDITION.get(), (0.6) - 0.6F);
    }

    @Override
    protected void defineSynchedData() { super.defineSynchedData(); entityData.define(TEXTURE, "frostilyte_a"); }
    public String texture() { return entityData.get(TEXTURE); }
    public void setTexture(String value) { entityData.set(TEXTURE, value); }
    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new AttackGoal(this, 1.2, true) {
            @Override protected boolean canPerformAttack(LivingEntity target) { return isTimeToAttack() && distanceToSqr(target) <= 2.25 && getSensing().hasLineOfSight(target); }
        });
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true, true));
        goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 12));
        targetSelector.addGoal(4, new HurtByTargetGoal(this).setAlertOthers());
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0));
        goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        goalSelector.addGoal(7, new OpenDoorGoal(this, true));
    }

    void startAttack(LivingEntity target) {
        if (!(getLevel() instanceof ServerLevel server) || !isAlive() || target == this || cooldown > 0) return;
        combatDimension = getLevel().dimension().location().toString();
        pendingTarget = target.getUUID();
        attackOrigin = target.position();
        attackRemaining = 11;
        cooldown = 12;
        movementLock = 20;
        startedAt = getLevel().getGameTime();
        syncMovementLock();
        triggerAnim("procedure", "attack");
        getLevel().playSound(null, new BlockPos(attackOrigin), SoundEvents.STRAY_AMBIENT, SoundSource.HOSTILE, 1, 3);
        ServerEndTickTasks.schedule(server, getUUID());
    }

    private void syncMovementLock() {
        var attribute = getAttribute(Attributes.MOVEMENT_SPEED);
        if (movementLock > 0 && (attribute.getModifier(MOVEMENT_LOCK) == null)) attribute.addTransientModifier(new AttributeModifier(MOVEMENT_LOCK, "thermal_shock_reforged:movement_lock", -1, AttributeModifier.Operation.MULTIPLY_TOTAL));
        if (movementLock <= 0) attribute.removeModifier(MOVEMENT_LOCK);
    }

    private void clearCombat() { cooldown = 0; movementLock = 0; attackRemaining = -1; pendingTarget = null; syncMovementLock(); }

    @Override
    public void onAddedToWorld() {
        super.onAddedToWorld();
        if (attackRemaining >= 0 && getLevel() instanceof ServerLevel server) ServerEndTickTasks.schedule(server, getUUID());
    }

    @Override
    public void tick() {
        if (!getLevel().isClientSide) {
            String dimension = getLevel().dimension().location().toString();
            if (!combatDimension.isEmpty() && !combatDimension.equals(dimension) || !isAlive()) clearCombat();
            combatDimension = dimension;
            syncMovementLock();
        }
        super.tick();
        if (!(getLevel() instanceof ServerLevel server)) return;
        if (!isAlive()) { clearCombat(); return; }
        if (attackRemaining >= 0) ServerEndTickTasks.schedule(server, getUUID());
        if (getLevel().getGameTime() == startedAt) return;
        if (cooldown > 0) cooldown--;
        if (movementLock > 0) { movementLock--; syncMovementLock(); }
    }

    @Override
    public void endTick(ServerLevel server) {
        if (attackRemaining < 0 || isRemoved()) return;
        if (!isAlive() || !combatDimension.equals(server.dimension().location().toString())) { clearCombat(); return; }
        if (--attackRemaining > 0) { ServerEndTickTasks.schedule(server, getUUID()); return; }
        UUID targetId = pendingTarget;
        attackRemaining = -1;
        pendingTarget = null;
        ThermalShockReforged.LOGGER.debug("Frostilyte strike at server end tick: entity={}, target={}, origin={}", getUUID(), targetId, attackOrigin);
        server.playSound(null, new BlockPos(attackOrigin), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1, 2);
        if (targetId == null || !(server.getEntity(targetId) instanceof LivingEntity target) || !target.isAlive() || target == this || distanceTo(target) > 1.5F) return;
        double damage = getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.5 - target.getArmorValue() * 0.6;
        if (!Double.isFinite(damage)) return;
        target.hurt(com.hp.thermalshockreforged.content.ModDamageTypes.source(DAMAGE), (float)Math.max(0, damage));
    }

    @Override
    public boolean hurt(DamageSource source, float amount) { return !"drown".equals(source.getMsgId()) && super.hurt(source, amount); }
    @Override
    public void die(DamageSource source) { super.die(source); if (dead) clearCombat(); }
    @Override
    public boolean removeWhenFarAway(double distance) { return false; }
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason, SpawnGroupData group, net.minecraft.nbt.CompoundTag spawnTag) {
        SpawnGroupData result = super.finalizeSpawn(level, difficulty, reason, group, spawnTag);
        setTexture("frostilyte_" + (char)('a' + random.nextInt(3)));
        return result;
    }
    @Override protected SoundEvent getAmbientSound() { return SoundEvents.STRAY_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.STRAY_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.STRAY_DEATH; }
    @Override protected void playStepSound(BlockPos pos, BlockState state) { playSound(SoundEvents.STRAY_STEP, 0.15F, 1); }
    @Override public void aiStep() { super.aiStep(); updateSwingTime(); }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("Texture", texture());
        tag.putInt("AttackCooldown", cooldown);
        tag.putInt("MovementLock", movementLock);
        tag.putInt("AttackRemaining", attackRemaining);
        tag.putString("CombatDimension", combatDimension);
        if (pendingTarget != null) tag.putUUID("PendingTarget", pendingTarget);
        tag.putDouble("AttackX", attackOrigin.x); tag.putDouble("AttackY", attackOrigin.y); tag.putDouble("AttackZ", attackOrigin.z);
    }
    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Texture")) setTexture(tag.getString("Texture"));
        cooldown = Math.max(0, Math.min(12, tag.getInt("AttackCooldown")));
        movementLock = Math.max(0, Math.min(20, tag.getInt("MovementLock")));
        pendingTarget = tag.hasUUID("PendingTarget") ? tag.getUUID("PendingTarget") : null;
        attackRemaining = pendingTarget != null && tag.contains("AttackRemaining") ? Math.max(-1, Math.min(11, tag.getInt("AttackRemaining"))) : -1;
        attackOrigin = new Vec3(tag.getDouble("AttackX"), tag.getDouble("AttackY"), tag.getDouble("AttackZ"));
        if (!Double.isFinite(attackOrigin.x) || !Double.isFinite(attackOrigin.y) || !Double.isFinite(attackOrigin.z)) { pendingTarget = null; attackRemaining = -1; }
        combatDimension = tag.getString("CombatDimension");
        startedAt = Long.MIN_VALUE;
        if (!getLevel().isClientSide) syncMovementLock();
    }
    @Override
    public void registerControllers(AnimationData controllers) {
        var procedure = new ClipController<>(this, "procedure", 4, state -> PlayState.STOP).triggerableAnim("attack", new AnimationBuilder().playOnce("attack"));
        controllers.addAnimationController(new ClipController<>(this, "movement", 4, state -> procedure.isPlayingTriggeredAnimation() ? PlayState.STOP
                : ClipController.play(state, new AnimationBuilder().loop(state.isMoving() || Math.abs(state.getLimbSwingAmount()) >= 0.15F ? "walk" : "idle"))));
        controllers.addAnimationController(procedure);
    }
    @Override public AnimationFactory getFactory() { return animations; }
}
