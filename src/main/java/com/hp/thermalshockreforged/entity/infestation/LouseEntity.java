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

public final class LouseEntity extends Monster implements GeoEntity {
    private static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(LouseEntity.class, EntityDataSerializers.STRING);
    private final AnimationFactory animations = GeckoLibUtil.createFactory(this);

    public LouseEntity(EntityType<? extends LouseEntity> type, Level level) {
        super(type, level);
        xpReward = 0;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.MAX_HEALTH, 1).add(Attributes.ARMOR, 0).add(Attributes.ATTACK_DAMAGE, 0).add(Attributes.FOLLOW_RANGE, 16).add(net.minecraftforge.common.ForgeMod.STEP_HEIGHT_ADDITION.get(), (1) - 0.6F);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(TEXTURE, "ash_louse");
    }

    public String texture() { return entityData.get(TEXTURE); }

    public void setTexture(String texture) { entityData.set(TEXTURE, texture); }

    public void setAnimation(String animation) { triggerAnim("procedure", animation); }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new RandomStrollGoal(this, 1));
        goalSelector.addGoal(2, new RandomLookAroundGoal(this));
        goalSelector.addGoal(3, new FloatGoal(this));
        goalSelector.addGoal(4, new AvoidEntityGoal<>(this, Player.class, 6, 1, 1.2));
        goalSelector.addGoal(5, new AvoidEntityGoal<>(this, com.hp.thermalshockreforged.entity.ProboskerEntity.class, 6, 1, 1));
        goalSelector.addGoal(6, new AvoidEntityGoal<>(this, LivingEntity.class, 6, 1, 1, entity -> InfestationEntities.hasType(entity, "razorwing")));
        goalSelector.addGoal(7, new AvoidEntityGoal<>(this, LivingEntity.class, 6, 1, 1.2, entity -> InfestationEntities.hasType(entity, "monolith")));
        goalSelector.addGoal(8, new AvoidEntityGoal<>(this, LivingEntity.class, 12, 1, 1.2, entity -> InfestationEntities.hasType(entity, "squall")));
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.GENERIC_HURT; }

    @Override
    protected SoundEvent getDeathSound() { return SoundEvents.GENERIC_DEATH; }

    @Override
    public boolean hurt(DamageSource source, float amount) { return !"fall".equals(source.getMsgId()) && super.hurt(source, amount); }

    @Override
    public SpawnGroupData finalizeSpawn(net.minecraft.world.level.ServerLevelAccessor level, net.minecraft.world.DifficultyInstance difficulty, MobSpawnType reason, SpawnGroupData group, net.minecraft.nbt.CompoundTag spawnTag) {
        var result = super.finalizeSpawn(level, difficulty, reason, group, spawnTag);
        if (random.nextDouble() < 0.6) setTexture(random.nextDouble() < 0.6 ? "cobalt_louse" : "ruby_louse");
        return result;
    }

    @Override
    public net.minecraft.world.InteractionResult mobInteract(Player player, net.minecraft.world.InteractionHand hand) {
        var result = super.mobInteract(player, hand);
        if (result.consumesAction()) return result;
        if (!getLevel().isClientSide) {
            discard();
            getLevel().playSound(null, blockPosition(), SoundEvents.GENERIC_EAT, SoundSource.PLAYERS, 1, 1);
            player.getFoodData().setFoodLevel(player.getFoodData().getFoodLevel() + 1);
        }
        return net.minecraft.world.InteractionResult.sidedSuccess(getLevel().isClientSide);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("Texture", texture());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Texture")) setTexture(tag.getString("Texture"));
    }

    @Override
    public void registerControllers(AnimationData controllers) {
        var procedure = new ClipController<>(this, "procedure", 0, state -> PlayState.STOP)
                .triggerableAnim("idle", new AnimationBuilder().playOnce("idle"))
                .triggerableAnim("walk", new AnimationBuilder().playOnce("walk"));
        controllers.addAnimationController(new ClipController<>(this, "movement", 0, state -> procedure.isPlayingTriggeredAnimation()
                ? PlayState.STOP : ClipController.play(state, new AnimationBuilder().loop(state.isMoving() || Math.abs(state.getLimbSwingAmount()) >= 0.15F ? "walk" : "idle"))));
        controllers.addAnimationController(procedure);
    }

    @Override
    public AnimationFactory getFactory() { return animations; }
}
