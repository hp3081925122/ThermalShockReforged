package com.hp.thermalshockreforged.entity.bio;

import com.hp.thermalshockreforged.animation.GeoEntity;
import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.util.GeckoLibUtil;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.MaterialContent;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.ForgeEventFactory;

public final class ButterbugEntity extends TamableAnimal implements GeoEntity {
    private static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(ButterbugEntity.class, EntityDataSerializers.STRING);
    private final AnimationFactory animations = GeckoLibUtil.createFactory(this);

    public ButterbugEntity(EntityType<? extends ButterbugEntity> type, Level level) {
        super(type, level);
        xpReward = 0;
        setPersistenceRequired();
    }

    @Override
    protected void defineSynchedData() { super.defineSynchedData(); entityData.define(TEXTURE, "butterbug"); }
    public String texture() { return entityData.get(TEXTURE); }
    public void setTexture(String value) { entityData.set(TEXTURE, value); }
    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new RandomStrollGoal(this, 0));
        goalSelector.addGoal(2, new RandomLookAroundGoal(this));
        goalSelector.addGoal(3, new FloatGoal(this));
    }

    @Override public boolean isFood(ItemStack stack) { return stack.is(Items.COD); }

    private InteractionResult animalInteraction(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.getItem() instanceof SpawnEggItem) return super.mobInteract(player, hand);
        if (getLevel().isClientSide) {
            if (isTame()) return isOwnedBy(player) && isFood(stack) && getHealth() < getMaxHealth() ? InteractionResult.CONSUME : InteractionResult.PASS;
            return isFood(stack) ? InteractionResult.CONSUME : InteractionResult.PASS;
        }
        if (isTame()) {
            if (!isOwnedBy(player)) return InteractionResult.PASS;
            if (isFood(stack) && getHealth() < getMaxHealth()) {
                var food = stack.getFoodProperties(this);
                usePlayerItem(player, hand, stack);
                heal(food == null ? 4 : food.getNutrition());
                return InteractionResult.SUCCESS;
            }
            return super.mobInteract(player, hand);
        }
        if (isFood(stack)) {
            usePlayerItem(player, hand, stack);
            if (random.nextInt(3) == 0 && !ForgeEventFactory.onAnimalTame(this, player)) {
                tame(player);
                getLevel().broadcastEntityEvent(this, (byte)7);
            } else getLevel().broadcastEntityEvent(this, (byte)6);
            setPersistenceRequired();
            return InteractionResult.SUCCESS;
        }
        InteractionResult result = super.mobInteract(player, hand);
        if (result.consumesAction()) setPersistenceRequired();
        return result;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!isAlive() || isRemoved()) return InteractionResult.PASS;
        var result = animalInteraction(player, hand);
        if (!getLevel().isClientSide) player.startRiding(this);
        return result.consumesAction() ? result : InteractionResult.sidedSuccess(getLevel().isClientSide);
    }

    @Override public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob other) {
        ButterbugEntity child = BioMobs.BUTTERBUG.get().create(level);
        if (child != null) child.finalizeSpawn(level, level.getCurrentDifficultyAt(child.blockPosition()), MobSpawnType.BREEDING, null, null);
        return child;
    }

    @Override public boolean removeWhenFarAway(double distance) { return false; }
    @Override public boolean hurt(DamageSource source, float damage) { return !"fall".equals(source.getMsgId()) && super.hurt(source, damage); }
    @Override public void playerTouch(Player player) {
        super.playerTouch(player);
        if (!getLevel().isClientSide) player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SLOW_FALLING, 1, 1, true, false));
    }
    @Override public void tick() {
        super.tick();
        setNoGravity(isVehicle());
        var delta = getDeltaMovement();
        if (isVehicle() && delta.x != 0 && delta.z != 0) setDeltaMovement(delta.x, getLookAngle().y, delta.z);
    }
    @Override public LivingEntity getControllingPassenger() { return getFirstPassenger() instanceof LivingEntity passenger ? passenger : null; }
    private void followPassenger(LivingEntity passenger) {
        setYRot(passenger.getYRot()); yRotO = getYRot(); setXRot(passenger.getXRot() * .5F);
        setRot(getYRot(), getXRot()); yBodyRot = passenger.getYRot(); yHeadRot = passenger.getYRot();
    }
    private void tickRidden(Player player, Vec3 movement) { followPassenger(player); }
    private Vec3 getRiddenInput(Player player, Vec3 movement) { return new Vec3(player.xxa, 0, player.zza); }
    private float getRiddenSpeed(Player player) { return (float)getAttributeValue(Attributes.MOVEMENT_SPEED); }
    @Override public void travel(Vec3 movement) {
        if (getControllingPassenger() instanceof Player player) {
            tickRidden(player, movement);
            if (isControlledByLocalInstance()) {
                setSpeed(getRiddenSpeed(player));
                super.travel(getRiddenInput(player, movement));
            } else {
                setDeltaMovement(Vec3.ZERO);
            }
            calculateEntityAnimation(this, true);
            return;
        }
        LivingEntity passenger = getControllingPassenger();
        if (passenger != null && !(passenger instanceof Player)) {
            followPassenger(passenger); setSpeed((float)getAttributeValue(Attributes.MOVEMENT_SPEED));
            super.travel(new Vec3(passenger.xxa, 0, passenger.zza)); calculateEntityAnimation(this, true);
        } else super.travel(movement);
    }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.SPIDER_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.SPIDER_DEATH; }
    @Override protected void playStepSound(BlockPos pos, BlockState state) { playSound(SoundEvents.SPIDER_STEP, 0.15F, 1); }
    @Override public void aiStep() { super.aiStep(); updateSwingTime(); }
    @Override public void addAdditionalSaveData(CompoundTag tag) { super.addAdditionalSaveData(tag); tag.putString("Texture", texture()); }
    @Override public void readAdditionalSaveData(CompoundTag tag) { super.readAdditionalSaveData(tag); if (tag.contains("Texture")) setTexture(tag.getString("Texture")); }
    @Override
    public void registerControllers(AnimationData controllers) {
        controllers.addAnimationController(new ClipController<>(this, "movement", 4, state -> {
            boolean moving = state.isMoving() || Math.abs(state.getLimbSwingAmount()) >= 0.15F;
            String animation = (isVehicle() ? state.isMoving() : moving) ? "fly" : "idle";
            return ClipController.play(state, new AnimationBuilder().loop(animation));
        }));
    }
    @Override public AnimationFactory getFactory() { return animations; }
}
