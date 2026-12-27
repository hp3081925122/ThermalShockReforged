package com.hp.thermalshockreforged.entity.infestation;

import com.hp.thermalshockreforged.animation.GeoEntity;
import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.util.GeckoLibUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.sounds.*;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class InfestophageSeedEntity extends PathfinderMob implements GeoEntity {
    private static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(InfestophageSeedEntity.class, EntityDataSerializers.STRING);
    private final AnimationFactory animations = GeckoLibUtil.createFactory(this);

    private boolean experiencePending;
    private java.util.UUID experienceSource;

    public InfestophageSeedEntity(EntityType<? extends InfestophageSeedEntity> type, Level level) {
        super(type, level);
        xpReward = 2;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0).add(Attributes.MAX_HEALTH, 2).add(Attributes.ARMOR, 0).add(Attributes.ATTACK_DAMAGE, 0).add(Attributes.FOLLOW_RANGE, 16).add(net.minecraftforge.common.ForgeMod.STEP_HEIGHT_ADDITION.get(), (0.6) - 0.6F);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(TEXTURE, "texturespringy");
    }

    public String texture() { return entityData.get(TEXTURE); }

    public void setTexture(String texture) { entityData.set(TEXTURE, texture); }

    public void setAnimation(String animation) { triggerAnim("procedure", animation); }

    @Override
    protected void registerGoals() {

    }

    @Override
    public SoundEvent getAmbientSound() { return SoundEvents.DRIPSTONE_BLOCK_STEP; }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) { playSound(SoundEvents.SLIME_JUMP, 0.15F, 1); }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.SLIME_HURT; }

    @Override
    protected SoundEvent getDeathSound() { return SoundEvents.SLIME_DEATH; }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        var direct = source.getDirectEntity();
        if (direct instanceof net.minecraft.world.entity.projectile.AbstractArrow || direct instanceof Player
                || direct instanceof net.minecraft.world.entity.projectile.ThrownPotion || direct instanceof AreaEffectCloud) return false;
        if ("inFire".equals(source.getMsgId()) || "fall".equals(source.getMsgId()) || "cactus".equals(source.getMsgId())
                || "drown".equals(source.getMsgId()) || "lightningBolt".equals(source.getMsgId()) || "explosion".equals(source.getMsgId())
                || "trident".equals(source.getMsgId()) || "anvil".equals(source.getMsgId()) || "dragonBreath".equals(source.getMsgId())
                || "wither".equals(source.getMsgId()) || "witherSkull".equals(source.getMsgId())) return false;
        return super.hurt(source, amount);
    }

    @Override
    public boolean isPushable() { return false; }

    @Override
    protected void doPush(Entity entity) { }

    @Override
    protected void pushEntities() { }

    @Override
    public void baseTick() {
        super.baseTick();
        if (!(getLevel() instanceof net.minecraft.server.level.ServerLevel server) || isRemoved()) return;
        var outer = net.minecraft.world.phys.AABB.ofSize(position(), 18, 18, 18);
        var inner = net.minecraft.world.phys.AABB.ofSize(position(), 10, 10, 10);
        var players = server.getEntitiesOfClass(Player.class, outer, entity -> true);
        if (!players.isEmpty() && random.nextDouble() < 0.05) {
            server.levelEvent(2001, blockPosition(), net.minecraft.world.level.block.Block.getId(server.getBlockState(blockPosition().below())));
        }
        Player nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        for (var player : players) {
            if (!player.getBoundingBox().intersects(inner)) continue;
            double distance = distanceToSqr(player);
            if (distance < nearestDistance) {
                nearest = player;
                nearestDistance = distance;
            }
        }
        if (!(nearest instanceof net.minecraft.server.level.ServerPlayer player)
                || player.gameMode.getGameModeForPlayer() != net.minecraft.world.level.GameType.SURVIVAL) return;
        discard();
        var spawned = InfestationEntities.INFESTOPHAGE.get().spawn(server, null, null, null, blockPosition(), MobSpawnType.MOB_SUMMONED, false, false);
        if (spawned != null) spawned.setDeltaMovement(0, 0.3, 0);
        server.playSound(null, blockPosition(), SoundEvents.WITHER_BREAK_BLOCK, SoundSource.NEUTRAL, 0.5F, 0);
        server.sendParticles(net.minecraft.core.particles.ParticleTypes.POOF, getX(), getY(), getZ(), 30, 0.8, 1, 0.8, 0.2);
    }

    @Override
    protected void dropExperience() { var source = getKillCredit();
        experiencePending = true;
        experienceSource = source == null ? null : source.getUUID();
    }

    @Override
    protected void tickDeath() {
        deathTime++;
        if (deathTime >= 40 && getLevel() instanceof net.minecraft.server.level.ServerLevel server && !isRemoved()) {
            if (experiencePending) {
                experiencePending = false;
                super.dropExperience();
            }
            server.broadcastEntityEvent(this, (byte) 60);
            remove(RemovalReason.KILLED);
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        updateSwingTime();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("Texture", texture());
        tag.putBoolean("ExperiencePending", experiencePending);
        if (experienceSource != null) tag.putUUID("ExperienceSource", experienceSource);
        tag.putInt("SeedDeathTime", deathTime);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Texture")) setTexture(tag.getString("Texture"));
        experiencePending = tag.getBoolean("ExperiencePending");
        experienceSource = tag.hasUUID("ExperienceSource") ? tag.getUUID("ExperienceSource") : null;
        deathTime = Math.max(0, Math.min(40, tag.getInt("SeedDeathTime")));
    }

    @Override
    public void registerControllers(AnimationData controllers) {
        var procedure = new ClipController<>(this, "procedure", 4, state -> PlayState.STOP)
                .triggerableAnim("idle", new AnimationBuilder().playOnce("idle"))
                .triggerableAnim("walk", new AnimationBuilder().playOnce("walk"));
        controllers.addAnimationController(new ClipController<>(this, "movement", 4, state -> procedure.isPlayingTriggeredAnimation()
                ? PlayState.STOP : ClipController.play(state, new AnimationBuilder().loop("idle"))));
        controllers.addAnimationController(procedure);
    }

    @Override
    public AnimationFactory getFactory() { return animations; }
}
