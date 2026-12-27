package com.hp.thermalshockreforged.entity.snobol;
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
import net.minecraft.server.level.ServerLevel;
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

public final class SiibolEntity extends PathfinderMob implements GeoEntity, ServerEndTickTask {
    private static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(SiibolEntity.class, EntityDataSerializers.STRING);
    private final AnimationFactory animations = GeckoLibUtil.createFactory(this);

    private long startedCastAt = Long.MIN_VALUE;
    private int cooldown;
    private int remainingCast;
    private net.minecraft.world.phys.Vec3 castPosition = net.minecraft.world.phys.Vec3.ZERO;
    private String castDimension = "";
    private static final net.minecraft.tags.TagKey<EntityType<?>> CHARACTERS = net.minecraft.tags.TagKey.create(net.minecraft.core.Registry.ENTITY_TYPE_REGISTRY, new net.minecraft.resources.ResourceLocation("thermal_shock_reforged", "character_mobs"));

    public SiibolEntity(EntityType<? extends SiibolEntity> type, Level level) {
        super(type, level);
        xpReward = 3;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.MAX_HEALTH, 4).add(Attributes.ARMOR, 0).add(Attributes.ATTACK_DAMAGE, 1).add(Attributes.FOLLOW_RANGE, 16).add(net.minecraftforge.common.ForgeMod.STEP_HEIGHT_ADDITION.get(), (0.6) - 0.6F);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(TEXTURE, "sybol");
    }

    public String texture() { return entityData.get(TEXTURE); }

    public void setTexture(String texture) { entityData.set(TEXTURE, texture); }

    public void setAnimation(String animation) { triggerAnim("procedure", animation); }

    @Override
    protected void registerGoals() {
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, false, true,
                entity -> !(entity instanceof SiibolEntity) && !(entity instanceof net.minecraft.world.entity.decoration.ArmorStand) && !entity.getType().is(CHARACTERS)));
        goalSelector.addGoal(2, new AttackGoal(this, 0.1, false) {
            @Override
            protected boolean canPerformAttack(LivingEntity target) { return isTimeToAttack() && mob.distanceToSqr(target) <= 25; }
        });
        goalSelector.addGoal(3, new RandomStrollGoal(this, 1));
        goalSelector.addGoal(4, new RandomLookAroundGoal(this));
        goalSelector.addGoal(5, new LeapAtTargetGoal(this, 0.5F));
    }

    @Override
    public SoundEvent getAmbientSound() { return SoundEvents.RABBIT_AMBIENT; }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) { playSound(SoundEvents.RABBIT_JUMP, 0.15F, 1); }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.RABBIT_HURT; }

    @Override
    protected SoundEvent getDeathSound() { return SoundEvents.RABBIT_DEATH; }

    @Override
    public boolean hurt(DamageSource source, float amount) { return !"fall".equals(source.getMsgId()) && !"drown".equals(source.getMsgId()) && super.hurt(source, amount); }

    @Override
    public boolean isWithinMeleeAttackRange(LivingEntity target) { return distanceToSqr(target) <= 25; }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (target instanceof LivingEntity living && !(living instanceof SiibolEntity)) beginCast(living);
        return false;
    }

    void beginCast(LivingEntity target) {
        if (getLevel().isClientSide || cooldown > 0 || !isAlive()) return;
        startedCastAt = getLevel().getGameTime();
        cooldown = 50;
        remainingCast = 20;
        castPosition = target.position();
        castDimension = getLevel().dimension().location().toString();
        getLevel().playSound(null, target.blockPosition(), SoundEvents.RABBIT_HURT, SoundSource.NEUTRAL, 1, -3);
        getNavigation().stop();
        if (getLevel() instanceof ServerLevel server) ServerEndTickTasks.schedule(server, getUUID());
    }

    @Override
    protected boolean isImmobile() { return remainingCast > 0 || super.isImmobile(); }

    @Override
    public void baseTick() {
        super.baseTick();
        if (!getLevel().isClientSide && startedCastAt != getLevel().getGameTime() && cooldown > 0) cooldown--;
    }

    @Override
    public void onAddedToWorld() {
        super.onAddedToWorld();
        if (remainingCast > 0 && getLevel() instanceof ServerLevel server) ServerEndTickTasks.schedule(server, getUUID());
    }

    @Override
    public void tick() {
        super.tick();
        if (!(getLevel() instanceof net.minecraft.server.level.ServerLevel server)) return;
        if (!isAlive()) {
            remainingCast = 0;
            return;
        }
        if (remainingCast <= 0) return;
        if (!castDimension.equals(server.dimension().location().toString())) {
            remainingCast = 0;
            return;
        }
        ServerEndTickTasks.schedule(server, getUUID());
    }

    @Override
    public void endTick(ServerLevel server) {
        if (remainingCast <= 0 || isRemoved()) return;
        if (!isAlive() || !castDimension.equals(server.dimension().location().toString())) { remainingCast = 0; return; }
        if (--remainingCast > 0) { ServerEndTickTasks.schedule(server, getUUID()); return; }
        ThermalShockReforged.LOGGER.debug("Siibol cast at server end tick: entity={}, origin={}", getUUID(), castPosition);
        server.playSound(null, new BlockPos(castPosition), SoundEvents.ZOMBIE_VILLAGER_CURE, SoundSource.NEUTRAL, 1, 3);
        server.sendParticles(SnobolContent.TOXIC_BUBBLE.get(), castPosition.x, castPosition.y, castPosition.z, 35, 2.5, 0, 2.5, 0);
        var box = new net.minecraft.world.phys.AABB(castPosition, castPosition).inflate(2.75);
        var targets = server.getEntitiesOfClass(Entity.class, box, entity -> true);
        if (targets.stream().noneMatch(entity -> entity instanceof LivingEntity)) return;
        for (var target : targets) {
            if (target instanceof net.minecraft.world.entity.item.ItemEntity || target instanceof ExperienceOrb || target instanceof SiibolEntity || target.getType().is(CHARACTERS)) continue;
            if (target instanceof LivingEntity living) {
                if (living.hasEffect(com.hp.thermalshockreforged.content.status.StatusContent.ANTITOXIN_EFFECT.get())) continue;
                living.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.POISON, 60, 3));
            }
            target.hurt(net.minecraft.world.damagesource.DamageSource.DROWN, (float) getAttributeValue(Attributes.ATTACK_DAMAGE));
        }
    }

    @Override
    public net.minecraft.world.InteractionResult mobInteract(Player player, net.minecraft.world.InteractionHand hand) {
        var parent = super.mobInteract(player, hand);
        if (parent.consumesAction() || !isAlive() || isRemoved()) return parent;
        var held = player.getItemInHand(hand);
        if (!held.is(net.minecraft.world.item.Items.BUCKET)) return parent;
        if (!getLevel().isClientSide) {
            if (!player.getAbilities().instabuild) held.shrink(1);
            var filled = new net.minecraft.world.item.ItemStack(SnobolContent.BUCKET_OF_SIIBOL.get());
            if (held.isEmpty()) player.setItemInHand(hand, filled);
            else SnobolContent.give(player, filled);
            discard();
        }
        return net.minecraft.world.InteractionResult.sidedSuccess(getLevel().isClientSide);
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
        tag.putInt("SkillCooldown", cooldown);
        tag.putInt("RemainingCast", remainingCast);
        tag.putDouble("CastX", castPosition.x);
        tag.putDouble("CastY", castPosition.y);
        tag.putDouble("CastZ", castPosition.z);
        tag.putString("CastDimension", castDimension);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Texture")) setTexture(tag.getString("Texture"));
        cooldown = Math.max(0, Math.min(50, tag.getInt("SkillCooldown")));
        remainingCast = Math.max(0, Math.min(20, tag.getInt("RemainingCast")));
        castPosition = new net.minecraft.world.phys.Vec3(tag.getDouble("CastX"), tag.getDouble("CastY"), tag.getDouble("CastZ"));
        castDimension = tag.getString("CastDimension");
    }

    @Override
    public void registerControllers(AnimationData controllers) {
        var procedure = new ClipController<>(this, "procedure", 4, state -> PlayState.STOP)
                .triggerableAnim("idle", new AnimationBuilder().playOnce("idle"))
                .triggerableAnim("swim", new AnimationBuilder().playOnce("swim"));
        controllers.addAnimationController(new ClipController<>(this, "movement", 4, state -> procedure.isPlayingTriggeredAnimation()
                ? PlayState.STOP : ClipController.play(state, new AnimationBuilder().loop(state.isMoving() || Math.abs(state.getLimbSwingAmount()) >= 0.15F ? "swim" : "idle"))));
        controllers.addAnimationController(procedure);
    }

    @Override
    public AnimationFactory getFactory() { return animations; }
}
