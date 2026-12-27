package com.hp.thermalshockreforged.entity.sanctum;

import com.hp.thermalshockreforged.animation.GeoEntity;
import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.util.GeckoLibUtil;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.atlas.AtlasContent;
import com.hp.thermalshockreforged.entity.attack.BossDeathEffectEntity;
import com.hp.thermalshockreforged.entity.mangler.ManglerContent;
import com.hp.thermalshockreforged.world.sanctum.PylonBuildingLock;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.navigation.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.*;

public final class GuardianPylonEntity extends Monster implements GeoEntity {
    private static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(GuardianPylonEntity.class, EntityDataSerializers.STRING);
    private final AnimationFactory animations = GeckoLibUtil.createFactory(this);
    private boolean activated;
    private boolean deathVisualStarted;
    private boolean experiencePending;
    private UUID experienceAttacker;
    public GuardianPylonEntity(EntityType<? extends GuardianPylonEntity> type, Level level) {
        super(type, level); xpReward = 0; setPersistenceRequired(); setNoGravity(true); moveControl = new FlyingMoveControl(this, 10, true);
    }
    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0).add(Attributes.MAX_HEALTH, 330).add(Attributes.ARMOR, 0)
                .add(Attributes.ATTACK_DAMAGE, 0).add(Attributes.FOLLOW_RANGE, 16).add(Attributes.FLYING_SPEED, 0).add(net.minecraftforge.common.ForgeMod.STEP_HEIGHT_ADDITION.get(), (0) - 0.6F);
    }
    @Override protected void defineSynchedData() { super.defineSynchedData(); entityData.define(TEXTURE, "surge_pylon"); }
    public String texture() { return entityData.get(TEXTURE); }
    public void setTexture(String texture) { entityData.set(TEXTURE, texture); }
    @Override protected PathNavigation createNavigation(Level level) { return new FlyingPathNavigation(this, level); }
    @Override public boolean removeWhenFarAway(double distance) { return false; }
    @Override public boolean causeFallDamage(float distance, float multiplier, DamageSource source) { return false; }
    @Override protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) { }
    @Override public void setNoGravity(boolean ignored) { super.setNoGravity(true); }
    @Override public void aiStep() { super.aiStep(); setNoGravity(true); }
    @Override public void baseTick() {
        super.baseTick();
        makeStuckInBlock(Blocks.AIR.defaultBlockState(), new Vec3(.25, .05, .25));
        if (getLevel() instanceof ServerLevel server) {
            Vec3 center = position().add(0, 22, 0);
            for (Player player : server.getEntitiesOfClass(Player.class, new AABB(center, center).inflate(40), entity -> true)) PylonBuildingLock.refresh(player);
        }
    }
    @Override public boolean hurt(DamageSource source, float amount) {
        if (!activated && !source.isBypassInvul()) return false;
        return !"inFire".equals(source.getMsgId()) && !"drown".equals(source.getMsgId()) && super.hurt(source, amount);
    }
    @Override public InteractionResult mobInteract(Player player, InteractionHand hand) {
        var parent = super.mobInteract(player, hand);
        if (parent.consumesAction() || !isAlive() || isRemoved()) return parent;
        if (player.getItemInHand(hand).is(AtlasContent.VIRUSTONE.get())) {
            if (getLevel() instanceof ServerLevel server) {
                if (!activated) {
                    if (!PylonActivationEntity.submit(server, position())) {
                        ThermalShockReforged.LOGGER.warn("Guardian pylon activation could not be scheduled: pylon={}, player={}", getUUID(), player.getUUID());
                        return InteractionResult.SUCCESS;
                    }
                    activated = true;
                    ThermalShockReforged.LOGGER.debug("Guardian pylon activation committed: pylon={}, player={}, position={}, dimension={}", getUUID(), player.getUUID(), position(), server.dimension().location());
                }
                server.playSound(null, blockPosition(), SoundEvents.ENDER_DRAGON_DEATH, SoundSource.AMBIENT, 1, 3);
                hurt(net.minecraft.world.damagesource.DamageSource.GENERIC, getMaxHealth());
            }
            return InteractionResult.sidedSuccess(getLevel().isClientSide);
        }
        return parent;
    }
    @Override public void die(DamageSource source) {
        super.die(source);
        if (dead && !deathVisualStarted && getLevel() instanceof ServerLevel server) {
            deathVisualStarted = true;
            BossDeathEffectEntity.submit(server, ManglerContent.HERALD_DEATH_EFFECT.get(), position(), getEyeHeight());
        }
    }
    @Override protected void dropExperience() { var attacker = getKillCredit(); experiencePending = true; experienceAttacker = attacker == null ? null : attacker.getUUID(); }
    @Override protected void tickDeath() {
        if (++deathTime >= 60 && !isRemoved()) {
            remove(RemovalReason.KILLED);
            if (getLevel() instanceof ServerLevel server) {
                if (experiencePending) { experiencePending = false; super.dropExperience(); }
                server.sendParticles(ParticleTypes.END_ROD, getX(), getY(), getZ(), 5, 1.5, 1.5, 1.5, .5);
                if (random.nextDouble() < .4) server.playSound(null, blockPosition(), SoundEvents.CONDUIT_AMBIENT_SHORT, SoundSource.NEUTRAL, 1, 1);
            }
        }
    }
    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag); tag.putString("Texture", texture()); tag.putBoolean("PylonActivated", activated); tag.putBoolean("PylonDeathVisualStarted", deathVisualStarted);
        tag.putBoolean("PylonExperiencePending", experiencePending); if (experienceAttacker != null) tag.putUUID("PylonExperienceAttacker", experienceAttacker);
    }
    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag); if (tag.contains("Texture")) setTexture(tag.getString("Texture"));
        if (!tag.contains("NeoForgeData", 10) && tag.contains("ForgeData", 10)) getPersistentData().merge(tag.getCompound("ForgeData"));
        activated = tag.getBoolean("PylonActivated"); deathVisualStarted = tag.getBoolean("PylonDeathVisualStarted"); experiencePending = tag.getBoolean("PylonExperiencePending");
        experienceAttacker = tag.hasUUID("PylonExperienceAttacker") ? tag.getUUID("PylonExperienceAttacker") : null;
    }
    @Override public void registerControllers(AnimationData controllers) {
        var procedure = new ClipController<>(this, "procedure", 4, state -> PlayState.STOP).triggerableAnim("0", new AnimationBuilder().playOnce("0"));
        controllers.addAnimationController(new ClipController<>(this, "movement", 4, state -> procedure.isPlayingTriggeredAnimation() ? PlayState.STOP : ClipController.play(state, new AnimationBuilder().loop("0"))));
        controllers.addAnimationController(procedure);
    }
    @Override public AnimationFactory getFactory() { return animations; }
}
