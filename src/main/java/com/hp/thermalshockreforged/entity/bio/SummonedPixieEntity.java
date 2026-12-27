package com.hp.thermalshockreforged.entity.bio;

import com.hp.thermalshockreforged.animation.GeoEntity;
import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.util.GeckoLibUtil;

import com.hp.thermalshockreforged.content.status.StatusContent;
import net.minecraft.world.effect.MobEffectInstance;

import com.hp.thermalshockreforged.entity.ambient.AmbientContent;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class SummonedPixieEntity extends PathfinderMob implements GeoEntity {
    private static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(SummonedPixieEntity.class, EntityDataSerializers.STRING);
    private final AnimationFactory animations = GeckoLibUtil.createFactory(this);

    public SummonedPixieEntity(EntityType<? extends SummonedPixieEntity> type, Level level) {
        super(type, level);
        xpReward = 0;
        moveControl = new net.minecraft.world.entity.ai.control.FlyingMoveControl(this, 10, true);
    }
    @Override public SpawnGroupData finalizeSpawn(net.minecraft.world.level.ServerLevelAccessor level, net.minecraft.world.DifficultyInstance difficulty, MobSpawnType reason, SpawnGroupData group, net.minecraft.nbt.CompoundTag spawnTag) {
        var result = super.finalizeSpawn(level, difficulty, reason, group, spawnTag);
        addEffect(new MobEffectInstance(StatusContent.COOLDOWN.get(), 320, 0, false, false));
        return result;
    }

    @Override public void tick() {
        super.tick();
        if (getLevel() instanceof net.minecraft.server.level.ServerLevel server && isAlive() && !hasEffect(StatusContent.COOLDOWN.get())) {
            server.sendParticles(net.minecraft.core.particles.ParticleTypes.POOF, getX(), getY(), getZ(), 5, .001, .001, .001, 0);
            discard();
        }
    }

    @Override
    protected void defineSynchedData() { super.defineSynchedData(); entityData.define(TEXTURE, "zerkglow"); }
    public String texture() { return entityData.get(TEXTURE); }
    public void setTexture(String value) { entityData.set(TEXTURE, value); }
    public void setAnimation(String value) { triggerAnim("procedure", value); }
    @Override
    protected void registerGoals() { goalSelector.addGoal(1, new RandomStrollGoal(this, 1, 20) { @Override protected Vec3 getPosition() { return position().add((random.nextFloat() * 2 - 1) * 16, (random.nextFloat() * 2 - 1) * 16, (random.nextFloat() * 2 - 1) * 16); } }); goalSelector.addGoal(2, new RandomLookAroundGoal(this)); goalSelector.addGoal(3, new FloatGoal(this)); goalSelector.addGoal(4, new LeapAtTargetGoal(this, 0.5F)); }

    @Override
    protected net.minecraft.world.entity.ai.navigation.PathNavigation createNavigation(Level level) { return new net.minecraft.world.entity.ai.navigation.FlyingPathNavigation(this, level); }
    @Override
    public void setNoGravity(boolean ignored) { super.setNoGravity(true); }
    @Override
    public void aiStep() { super.aiStep(); setNoGravity(true); }
    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) { return false; }
    @Override
    protected void checkFallDamage(double distance, boolean ground, net.minecraft.world.level.block.state.BlockState state, net.minecraft.core.BlockPos pos) { }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.getDirectEntity() instanceof net.minecraft.world.entity.projectile.AbstractArrow || source.getDirectEntity() instanceof net.minecraft.world.entity.projectile.ThrownPotion || source.getDirectEntity() instanceof AreaEffectCloud) return false;
        if ("inFire".equals(source.getMsgId()) || "fall".equals(source.getMsgId()) || "cactus".equals(source.getMsgId()) || "drown".equals(source.getMsgId()) || "lightningBolt".equals(source.getMsgId()) || "explosion".equals(source.getMsgId()) || "trident".equals(source.getMsgId()) || "anvil".equals(source.getMsgId()) || "dragonBreath".equals(source.getMsgId()) || "wither".equals(source.getMsgId()) || "witherSkull".equals(source.getMsgId())) return false;
        return super.hurt(source, amount);
    }
    @Override
    public net.minecraft.world.InteractionResult mobInteract(Player player, net.minecraft.world.InteractionHand hand) {
        var parent = super.mobInteract(player, hand);
        if (parent.consumesAction() || !isAlive() || isRemoved()) return parent;
        var stack = player.getItemInHand(hand);
        if (!stack.is(net.minecraft.world.item.Items.GLASS_BOTTLE)) return parent;
        if (!getLevel().isClientSide) {
            if (!player.getAbilities().instabuild) stack.shrink(1);
            var bottled = new net.minecraft.world.item.ItemStack(AmbientContent.BOTTLED_PIXIE.get());
            if (stack.isEmpty()) player.setItemInHand(hand, bottled);
            else if (!player.getInventory().add(bottled)) player.drop(bottled, false);
            discard();
        }
        return net.minecraft.world.InteractionResult.sidedSuccess(getLevel().isClientSide);
    }
    @Override
    protected net.minecraft.sounds.SoundEvent getHurtSound(DamageSource source) { return net.minecraft.sounds.SoundEvents.ALLAY_HURT; }
    @Override
    protected net.minecraft.sounds.SoundEvent getDeathSound() { return net.minecraft.sounds.SoundEvents.ALLAY_DEATH; }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) { super.addAdditionalSaveData(tag); tag.putString("Texture", texture());  }
    @Override
    public void readAdditionalSaveData(CompoundTag tag) { super.readAdditionalSaveData(tag); if (tag.contains("Texture")) setTexture(tag.getString("Texture"));  }
    @Override
    public void registerControllers(AnimationData controllers) {
        var procedure = new ClipController<>(this, "procedure", 4, state -> PlayState.STOP) .triggerableAnim("idle", new AnimationBuilder().playOnce("idle"));
        controllers.addAnimationController(new ClipController<>(this, "movement", 4, state -> procedure.isPlayingTriggeredAnimation() ? PlayState.STOP : ClipController.play(state, new AnimationBuilder().loop("idle"))));
        controllers.addAnimationController(procedure);
    }
    @Override
    public AnimationFactory getFactory() { return animations; }
}
