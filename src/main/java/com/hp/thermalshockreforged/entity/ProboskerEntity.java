package com.hp.thermalshockreforged.entity;

import com.hp.thermalshockreforged.animation.GeoEntity;
import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.util.GeckoLibUtil;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.MaterialContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;

import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.ForgeEventFactory;

public final class ProboskerEntity extends TamableAnimal implements GeoEntity {
    private static final EntityDataAccessor<Boolean> PURPLE = SynchedEntityData.defineId(ProboskerEntity.class, EntityDataSerializers.BOOLEAN);
    private static final java.util.UUID MOVEMENT_LOCK = java.util.UUID.nameUUIDFromBytes(new ResourceLocation(ThermalShockReforged.MOD_ID, "probosker_movement_lock").toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
    private static final AnimationBuilder WALK = new AnimationBuilder().loop("walk");
    private static final AnimationBuilder SIT = new AnimationBuilder().loop("sit");
    private static final AnimationBuilder IDLE = new AnimationBuilder().loop("idle");
    private final AnimationFactory animations = GeckoLibUtil.createFactory(this);

    public ProboskerEntity(EntityType<? extends ProboskerEntity> type, Level level) {
        super(type, level);
        setPersistenceRequired();
        xpReward = 1;
    }

    @Override public boolean removeWhenFarAway(double distance) { return false; }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.25).add(Attributes.MAX_HEALTH, 32)
                .add(Attributes.ARMOR, 0).add(Attributes.ATTACK_DAMAGE, 6).add(Attributes.FOLLOW_RANGE, 16).add(net.minecraftforge.common.ForgeMod.STEP_HEIGHT_ADDITION.get(), (0.6) - 0.6F);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(PURPLE, false);
    }

    public String texture() {
        return entityData.get(PURPLE) ? "purple_probosker" : "blue_probosker";
    }

    public void setPurple(boolean purple) {
        entityData.set(PURPLE, purple);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new SitWhenOrderedToGoal(this));
        goalSelector.addGoal(1, new RandomStrollGoal(this, 1));
        goalSelector.addGoal(2, new TemptGoal(this, 1.3, Ingredient.of(MaterialContent.items().get("raw_crystal_koi").get()), false));
        targetSelector.addGoal(3, new OwnerHurtByTargetGoal(this));
        targetSelector.addGoal(4, new OwnerHurtTargetGoal(this));
        goalSelector.addGoal(5, new RandomLookAroundGoal(this));
        goalSelector.addGoal(6, new FloatGoal(this));
        targetSelector.addGoal(7, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, false, false, entity -> hasType(entity, "infestophage_seed")));
        targetSelector.addGoal(8, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, false, false, entity -> hasType(entity, "louse")));
        goalSelector.addGoal(9, new MeleeAttackGoal(this, 1.6, false));
        goalSelector.addGoal(10, new AvoidEntityGoal<>(this, LivingEntity.class, 6, 1, 1.2, entity -> hasType(entity, "monolith")));
    }

    private static boolean hasType(LivingEntity entity, String path) {
        var id = Registry.ENTITY_TYPE.getKey(entity.getType());
        return id.getNamespace().equals(ThermalShockReforged.MOD_ID) && id.getPath().equals(path);
    }

    @Override
    public boolean isWithinMeleeAttackRange(LivingEntity entity) {
        return distanceToSqr(entity) <= 1;
    }

    @Override
    public boolean isFood(ItemStack stack) {
        if (stack.is(Items.COD) || stack.is(Items.SALMON)) return true;
        var id = Registry.ITEM.getKey(stack.getItem());
        return id.getNamespace().equals(ThermalShockReforged.MOD_ID) && switch (id.getPath()) {
            case "raw_sentrapede", "raw_crystal_koi", "raw_chromefish", "raw_pondler" -> true;
            default -> false;
        };
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.getItem() instanceof SpawnEggItem) return super.mobInteract(player, hand);
        if (getLevel().isClientSide) return isOwnedBy(player) || isFood(stack) ? InteractionResult.CONSUME : InteractionResult.PASS;
        if (!isTame() && isFood(stack)) {
            usePlayerItem(player, hand, stack);
            if (random.nextInt(3) == 0 && !ForgeEventFactory.onAnimalTame(this, player)) {
                tame(player);
                getLevel().broadcastEntityEvent(this, (byte) 7);
            } else {
                getLevel().broadcastEntityEvent(this, (byte) 6);
            }
            setPersistenceRequired();
            return InteractionResult.SUCCESS;
        }
        if (isTame() && !isOwnedBy(player)) return InteractionResult.PASS;
        if (isOwnedBy(player) && isFood(stack) && getHealth() < getMaxHealth()) {
            var food = stack.getFoodProperties(this);
            float healing = food == null ? 4 : food.getNutrition();
            usePlayerItem(player, hand, stack);
            heal(healing);
            return InteractionResult.SUCCESS;
        }
        InteractionResult result = super.mobInteract(player, hand);
        if (result.consumesAction()) {
            setPersistenceRequired();
            return result;
        }
        if (isOwnedBy(player) && !isFood(stack)) {
            boolean sitting = !isOrderedToSit();
            setOrderedToSit(sitting);
            setInSittingPose(sitting);
            setShiftKeyDown(sitting);
            navigation.stop();
            setTarget(null);
            getLevel().playSound(null, blockPosition(), sitting ? SoundEvents.PUFFER_FISH_BLOW_OUT : SoundEvents.PUFFER_FISH_BLOW_UP, SoundSource.NEUTRAL, 1, 1);
            return InteractionResult.SUCCESS;
        }
        return result;
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason, SpawnGroupData group, net.minecraft.nbt.CompoundTag spawnTag) {
        SpawnGroupData result = super.finalizeSpawn(level, difficulty, reason, group, spawnTag);
        setPurple(random.nextDouble() < 0.4);
        return result;
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob other) {
        ProboskerEntity child = ModEntities.PROBOSKER.get().create(level);
        if (child != null) child.finalizeSpawn(level, level.getCurrentDifficultyAt(child.blockPosition()), MobSpawnType.BREEDING, null, null);
        return child;
    }

    @Override
    public boolean hurt(DamageSource source, float damage) {
        return !"drown".equals(source.getMsgId()) && super.hurt(source, damage);
    }

    @Override
    public SoundEvent getAmbientSound() { return SoundEvents.PUFFER_FISH_AMBIENT; }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.PUFFER_FISH_HURT; }

    @Override
    protected SoundEvent getDeathSound() { return SoundEvents.PUFFER_FISH_DEATH; }

    @Override
    protected void playStepSound(BlockPos position, BlockState state) { playSound(SoundEvents.WOLF_STEP, 0.15F, 1); }

    @Override
    public void aiStep() {
        super.aiStep();
        updateSwingTime();
    }

    @Override
    public void baseTick() {
        super.baseTick();
        if (!getLevel().isClientSide()) {
            boolean locked = isOrderedToSit() || isInSittingPose();
            if (isShiftKeyDown() != locked) setShiftKeyDown(locked);
            var speed = getAttribute(Attributes.MOVEMENT_SPEED);
            if (speed != null) {
                if (locked) {
                    if ((speed.getModifier(MOVEMENT_LOCK) == null)) {
                        speed.addTransientModifier(new AttributeModifier(MOVEMENT_LOCK, "thermal_shock_reforged:movement_lock", -1, AttributeModifier.Operation.MULTIPLY_TOTAL));
                    }
                } else {
                    speed.removeModifier(MOVEMENT_LOCK);
                }
            }
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("Texture", texture());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setPurple(tag.getString("Texture").equals("purple_probosker"));
        setShiftKeyDown(isOrderedToSit() || isInSittingPose());
    }

    public void setAnimation(String animation) { triggerAnim("procedure", animation); }

    @Override
    public void registerControllers(AnimationData controllers) {
        var procedure = new ClipController<>(this, "procedure", 4, state -> PlayState.STOP);
        for (String animation : new String[]{"sit", "idle", "walk", "swim", "swim2", "swim3"}) {
            procedure.triggerableAnim(animation, new AnimationBuilder().playOnce(animation));
        }
        controllers.addAnimationController(new ClipController<>(this, "movement", 4, state -> procedure.isPlayingTriggeredAnimation()
                ? PlayState.STOP : ClipController.play(state, state.isMoving() || Math.abs(state.getLimbSwingAmount()) >= 0.15F ? WALK : isInSittingPose() ? SIT : IDLE)));
        controllers.addAnimationController(procedure);
    }

    @Override
    public AnimationFactory getFactory() { return animations; }
}
