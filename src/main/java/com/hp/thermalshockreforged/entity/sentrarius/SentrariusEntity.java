package com.hp.thermalshockreforged.entity.sentrarius;

import com.hp.thermalshockreforged.animation.GeoEntity;
import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.util.GeckoLibUtil;

import com.hp.thermalshockreforged.content.utility.UtilityContent;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import com.hp.thermalshockreforged.content.MaterialContent;
import net.minecraft.world.level.block.state.BlockState;

public final class SentrariusEntity extends PathfinderMob implements GeoEntity {
    private static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(SentrariusEntity.class, EntityDataSerializers.STRING);
    private final AnimationFactory animations = GeckoLibUtil.createFactory(this);
    private int feeding;
    private boolean experiencePending;
    private UUID experienceAttacker;
    public SentrariusEntity(EntityType<? extends SentrariusEntity> type, Level level) { super(type, level); xpReward = 3; setPersistenceRequired(); }
    @Override public boolean removeWhenFarAway(double distance) { return false; }

    public static AttributeSupplier.Builder createAttributes() { return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 20).add(Attributes.ARMOR, 8).add(Attributes.ATTACK_DAMAGE, 0).add(Attributes.MOVEMENT_SPEED, .15).add(Attributes.FOLLOW_RANGE, 16).add(Attributes.KNOCKBACK_RESISTANCE, .5).add(net.minecraftforge.common.ForgeMod.STEP_HEIGHT_ADDITION.get(), (1) - 0.6F); }
    @Override protected void defineSynchedData() { super.defineSynchedData(); entityData.define(TEXTURE, "sentariusmouth"); }
    public String texture() { return entityData.get(TEXTURE); }
    public void setTexture(String texture) { entityData.set(TEXTURE, texture); }
    @Override protected void registerGoals() { goalSelector.addGoal(1, new TemptGoal(this, 1, Ingredient.of(MaterialContent.items().get("starfruit_item").get()), false)); goalSelector.addGoal(2, new TemptGoal(this, 1, Ingredient.of(MaterialContent.items().get("lunalemon_item").get()), false)); goalSelector.addGoal(3, new FollowMobGoal(this, 1, 10, 5)); goalSelector.addGoal(4, new RandomStrollGoal(this, 1)); goalSelector.addGoal(5, new PanicGoal(this, 1.2)); goalSelector.addGoal(6, new FloatGoal(this)); }
    @Override protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        var parent = super.mobInteract(player, hand);
        if (parent.consumesAction() || !isAlive() || isRemoved()) return parent;
        var held = player.getItemInHand(hand);
        if (feeding != 0 || !held.is(MaterialContent.items().get("starfruit_item").get())
                && !held.is(MaterialContent.items().get("lunalemon_item").get())) return parent;
        if (!getLevel().isClientSide) {
            feeding = 30;
            if (!player.getAbilities().instabuild) held.shrink(1);
            getLevel().playSound(null, blockPosition(), SoundEvents.EVOKER_FANGS_ATTACK, SoundSource.NEUTRAL, 1, 1);
            triggerAnim("procedure", "bite");
        }
        return InteractionResult.sidedSuccess(getLevel().isClientSide);
    }
    @Override protected void tickEffects() { super.tickEffects(); if (!getLevel().isClientSide && feeding > 0 && --feeding == 0) finishFeeding(); }
    @Override public boolean removeAllEffects() { boolean removed = super.removeAllEffects(); if (!getLevel().isClientSide && feeding > 0) { feeding = 0; finishFeeding(); return true; } return removed; }
    private void finishFeeding() {
        if (!(getLevel() instanceof ServerLevel server)) return;
        server.playSound(null, blockPosition(), SoundEvents.STEM_PLACE, SoundSource.NEUTRAL, 1, 2);
        for (var drop : com.hp.thermalshockreforged.content.loot.LootContent.roll(server, "gameplay/sentrarius_feeding", this)) com.hp.thermalshockreforged.content.loot.LootContent.spawn(server, position().add(0, 1, 0), drop, 10);
    }
    @Override public void aiStep() { super.aiStep(); updateSwingTime(); }
    @Override protected void playStepSound(BlockPos pos, BlockState state) { playSound(SoundEvents.RAVAGER_STEP, .15F, 1); }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.GENERIC_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.GENERIC_DEATH; }
    @Override protected void dropExperience() { var attacker = getKillCredit(); experiencePending = true; experienceAttacker = attacker == null ? null : attacker.getUUID(); }
    @Override protected void tickDeath() { if (++deathTime >= 20 && !isRemoved()) { remove(RemovalReason.KILLED); if (experiencePending && getLevel() instanceof ServerLevel server) { experiencePending = false; super.dropExperience(); } } }
    @Override public void addAdditionalSaveData(CompoundTag tag) { super.addAdditionalSaveData(tag); tag.putString("Texture", texture()); tag.putInt("SentrariusFeeding", feeding); tag.putBoolean("SentrariusExperiencePending", experiencePending); if (experienceAttacker != null) tag.putUUID("SentrariusExperienceAttacker", experienceAttacker); }
    @Override public void readAdditionalSaveData(CompoundTag tag) { super.readAdditionalSaveData(tag); if (tag.contains("Texture")) setTexture(tag.getString("Texture")); feeding = net.minecraft.util.Mth.clamp(tag.getInt("SentrariusFeeding"), 0, 30); experiencePending = tag.getBoolean("SentrariusExperiencePending"); experienceAttacker = tag.hasUUID("SentrariusExperienceAttacker") ? tag.getUUID("SentrariusExperienceAttacker") : null; }
    @Override public void registerControllers(AnimationData controllers) {
        var procedure = new ClipController<>(this, "procedure", 4, state -> PlayState.STOP).triggerableAnim("bite", new AnimationBuilder().playOnce("bite"));
        controllers.addAnimationController(new ClipController<>(this, "movement", 4, state -> procedure.isPlayingTriggeredAnimation() ? PlayState.STOP : ClipController.play(state, new AnimationBuilder().loop(state.isMoving() || Math.abs(state.getLimbSwingAmount()) >= .15F ? "walk" : "idle")))); controllers.addAnimationController(procedure);
    }
    @Override public AnimationFactory getFactory() { return animations; }
}
