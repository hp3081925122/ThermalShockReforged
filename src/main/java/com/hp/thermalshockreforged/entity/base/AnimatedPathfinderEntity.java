package com.hp.thermalshockreforged.entity.base;

import com.hp.thermalshockreforged.animation.GeoEntity;
import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.util.GeckoLibUtil;

import java.util.List;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;

public abstract class AnimatedPathfinderEntity extends PathfinderMob implements GeoEntity {
    private static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(AnimatedPathfinderEntity.class, EntityDataSerializers.STRING);
    private final AnimationFactory animations = GeckoLibUtil.createFactory(this);
    private boolean experiencePending;
    private UUID experienceAttacker;

    protected AnimatedPathfinderEntity(EntityType<? extends AnimatedPathfinderEntity> type, Level level, String texture, int experience) {
        super(type, level);
        entityData.set(TEXTURE, texture);
        xpReward = experience;
    }

    public String texture() { return entityData.get(TEXTURE); }
    public void setTexture(String texture) { entityData.set(TEXTURE, texture); }
    protected List<String> procedureAnimations() { return List.of("idle", "walk"); }
    protected String movementAnimation(boolean moving) { return moving ? "walk" : "idle"; }
    protected int animationTransitionTicks() { return 4; }
    protected int deathDuration() { return 20; }
    public void triggerProcedure(String animation) { if (animation != null && procedureAnimations().contains(animation)) triggerAnim("procedure", animation); }
    @Override protected void defineSynchedData() { super.defineSynchedData(); entityData.define(TEXTURE, ""); }
    @Override public void aiStep() { super.aiStep(); updateSwingTime(); }

    @Override public void registerControllers(AnimationData controllers) {
        var procedure = new ClipController<>(this, "procedure", animationTransitionTicks(), state -> PlayState.STOP);
        for (String clip : procedureAnimations()) procedure.triggerableAnim(clip, new AnimationBuilder().playOnce(clip));
        controllers.addAnimationController(new ClipController<>(this, "movement", animationTransitionTicks(), state -> {
            if (procedure.isPlayingTriggeredAnimation()) return PlayState.STOP;
            boolean moving = state.isMoving() || state.getLimbSwingAmount() <= -.15F || state.getLimbSwingAmount() >= .15F;
            return ClipController.play(state, new AnimationBuilder().loop(movementAnimation(moving)));
        }));
        controllers.addAnimationController(procedure);
    }

    @Override public AnimationFactory getFactory() { return animations; }
    @Override protected void dropExperience() { var attacker = getKillCredit(); experiencePending = true; experienceAttacker = attacker == null ? null : attacker.getUUID(); }
    @Override protected void tickDeath() {
        if (++deathTime >= deathDuration() && !isRemoved()) {
            remove(RemovalReason.KILLED);
            if (experiencePending && getLevel() instanceof ServerLevel server) {
                experiencePending = false;
                super.dropExperience();
            }
        }
    }

    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("Texture", texture());
        tag.putBoolean("AnimatedExperiencePending", experiencePending);
        if (experienceAttacker != null) tag.putUUID("AnimatedExperienceAttacker", experienceAttacker);
    }

    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Texture")) setTexture(tag.getString("Texture"));
        experiencePending = tag.getBoolean("AnimatedExperiencePending");
        experienceAttacker = tag.hasUUID("AnimatedExperienceAttacker") ? tag.getUUID("AnimatedExperienceAttacker") : null;
    }
}
