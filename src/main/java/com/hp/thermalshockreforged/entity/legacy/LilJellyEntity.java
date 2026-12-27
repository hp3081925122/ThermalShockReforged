package com.hp.thermalshockreforged.entity.legacy;

import com.hp.thermalshockreforged.content.MaterialContent;
import com.hp.thermalshockreforged.entity.base.AnimatedMonsterEntity;
import com.hp.thermalshockreforged.entity.projectile.MagnetCrossbowBulletEntity;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;

import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;

public final class LilJellyEntity extends AnimatedMonsterEntity implements RangedAttackMob {
    public LilJellyEntity(EntityType<? extends LilJellyEntity> type, Level level) {
        super(type, level, "lil_jelly", 0);
        setCustomName(Component.translatable("entity.thermal_shock_reforged.lil_jelly").withStyle(ChatFormatting.GREEN));
        setCustomNameVisible(true);
        setPersistenceRequired();
        moveControl = new FlyingMoveControl(this, 10, true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0).add(Attributes.MAX_HEALTH, 99)
                .add(Attributes.ARMOR, 99).add(Attributes.ATTACK_DAMAGE, 3).add(Attributes.FOLLOW_RANGE, 64)
                .add(Attributes.FLYING_SPEED, 0).add(net.minecraftforge.common.ForgeMod.STEP_HEIGHT_ADDITION.get(), (.6) - 0.6F);
    }

    @Override protected void registerGoals() {
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Monster.class, false, true));
        goalSelector.addGoal(2, new RandomLookAroundGoal(this));
        goalSelector.addGoal(1, new RangedAttackGoal(this, 1.25, 20, 10) {
            @Override public boolean canContinueToUse() { return canUse(); }
        });
    }

    @Override protected PathNavigation createNavigation(Level level) { return new FlyingPathNavigation(this, level); }
    @Override protected List<String> procedureAnimations() { return List.of("idle"); }
    @Override protected String movementAnimation(boolean moving) { return "idle"; }
    @Override public boolean removeWhenFarAway(double distance) { return false; }
    @Override public boolean isPushable() { return false; }
    @Override protected void doPush(Entity entity) { }
    @Override protected void pushEntities() { }
    @Override public void setNoGravity(boolean ignored) { super.setNoGravity(true); }
    @Override public void aiStep() { super.aiStep(); setNoGravity(true); }
    @Override public boolean causeFallDamage(float distance, float multiplier, DamageSource source) { return false; }
    @Override protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) { }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.GENERIC_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.GENERIC_DEATH; }

    @Override public boolean hurt(DamageSource source, float damage) {
        Entity direct = source.getDirectEntity();
        if (direct instanceof AbstractArrow || direct instanceof Player || direct instanceof ThrownPotion || direct instanceof AreaEffectCloud
                || "inFire".equals(source.getMsgId()) || "fall".equals(source.getMsgId()) || "cactus".equals(source.getMsgId())
                || "drown".equals(source.getMsgId()) || "lightningBolt".equals(source.getMsgId()) || "explosion".equals(source.getMsgId())
                || "trident".equals(source.getMsgId()) || "anvil".equals(source.getMsgId()) || "dragonBreath".equals(source.getMsgId())
                || "wither".equals(source.getMsgId()) || "witherSkull".equals(source.getMsgId())) return false;
        return super.hurt(source, damage);
    }

    @Override public void performRangedAttack(LivingEntity target, float power) {
        if (!getLevel().isClientSide) MagnetCrossbowBulletEntity.shoot(this, target, getAttributeValue(Attributes.ATTACK_DAMAGE) * (5.0 / 3));
    }

    @Override public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason, SpawnGroupData data, net.minecraft.nbt.CompoundTag spawnTag) {
        SpawnGroupData result = super.finalizeSpawn(level, difficulty, reason, data, spawnTag);
        if (level instanceof ServerLevel server) server.sendParticles(ParticleTypes.POOF, getX(), getY(), getZ(), 5, .1, .1, .1, .1);
        return result;
    }

    @Override public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (isAlive() && !isRemoved() && player.getItemInHand(hand).is(MaterialContent.items().get("empty_amaljelly_canister").get())) {
            if (!getLevel().isClientSide) {
                discard();
                AmaljellyCanisterItem.exchangeOne(player, hand, new ItemStack(LegacyContent.AMALJELLY_CANISTER.get()));
            }
            return InteractionResult.sidedSuccess(getLevel().isClientSide);
        }
        super.mobInteract(player, hand);
        return InteractionResult.sidedSuccess(getLevel().isClientSide);
    }
}
