package com.hp.thermalshockreforged.content.npc.larvae;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.entity.qo.QoMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.level.Level;
import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animation.*;
import com.geckolib.animatable.manager.AnimatableManager;
import com.hp.thermalshockreforged.compat.LegacyAnimationController;
import com.geckolib.util.GeckoLibUtil;

public final class LarvaeEntity extends PathfinderMob implements GeoEntity {
    private static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(LarvaeEntity.class, EntityDataSerializers.STRING);
    private final AnimatableInstanceCache animations = GeckoLibUtil.createInstanceCache(this);
    private final boolean laut;

    public LarvaeEntity(EntityType<? extends LarvaeEntity> type, Level level, boolean laut) {
        super(type, level);
        this.laut = laut;
        xpReward = 0;
        setPersistenceRequired();
        entityData.set(TEXTURE, laut ? "lautpain" : "larvae");
        if (!laut) {
            setCustomName(Component.translatable("entity.thermal_shock_reforged.larvae").withStyle(ChatFormatting.GREEN));
            setCustomNameVisible(true);
        }
    }

    static AttributeSupplier.Builder attributes(double health) {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, health).add(Attributes.ARMOR, 30)
                .add(Attributes.MOVEMENT_SPEED, 0).add(Attributes.ATTACK_DAMAGE, 0).add(Attributes.FOLLOW_RANGE, 16)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.STEP_HEIGHT, 0);
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(TEXTURE, "larvae");
    }

    @Override protected void registerGoals() { }
    @Override public boolean removeWhenFarAway(double distance) { return false; }
    public boolean isLaut() { return laut; }
    public String texture() { return entityData.get(TEXTURE); }

    @Override public boolean hurtServer(ServerLevel hurtLevel, DamageSource source, float amount) {
        var direct = source.getDirectEntity();
        if (direct instanceof net.minecraft.world.entity.projectile.arrow.AbstractArrow || direct instanceof net.minecraft.world.entity.projectile.throwableitemprojectile.AbstractThrownPotion || direct instanceof AreaEffectCloud
                || source.is(DamageTypes.IN_FIRE) || source.is(DamageTypes.FALL) || source.is(DamageTypes.CACTUS)
                || source.is(DamageTypes.DROWN) || source.is(DamageTypes.LIGHTNING_BOLT) || source.is(DamageTypes.EXPLOSION)
                || source.is(DamageTypes.TRIDENT) || source.is(DamageTypes.FALLING_ANVIL) || source.is(DamageTypes.DRAGON_BREATH)
                || source.is(DamageTypes.WITHER) || source.is(DamageTypes.WITHER_SKULL)) return false;
        return super.hurtServer(hurtLevel, source, amount);
    }

    @Override protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean hitByPlayer) {
        super.dropCustomDeathLoot(level, source, hitByPlayer);
        if (laut) spawnAtLocation(level, new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath(ThermalShockReforged.MOD_ID, "special_ruby"))));
    }

    @Override protected SoundEvent getDeathSound() {
        return laut ? BuiltInRegistries.SOUND_EVENT.getValue(Identifier.fromNamespaceAndPath(ThermalShockReforged.MOD_ID, "cavebloomer_death")) : super.getDeathSound();
    }

    @Override protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        super.mobInteract(player, hand);
        if (player instanceof ServerPlayer server && isAlive()) {
            var page = laut ? LarvaePage.LAUT_PAIN : QoMenu.completed(server, "spooky_month_2") ? LarvaePage.EPL_10
                    : QoMenu.completed(server, "spooky_month_1") ? LarvaePage.EPL_4 : LarvaePage.EPL_1;
            LarvaeContent.open(server, this, blockPosition(), page);
        }
        return InteractionResult.SUCCESS;
    }

    @Override public void addAdditionalSaveData(ValueOutput tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("Texture", texture());
    }

    @Override public void readAdditionalSaveData(ValueInput tag) {
        super.readAdditionalSaveData(tag);
        if (tag.read("Texture", com.mojang.serialization.Codec.PASSTHROUGH).isPresent() && tag.getStringOr("Texture", "").matches("[a-z0-9_./-]+")) entityData.set(TEXTURE, tag.getStringOr("Texture", ""));
        setPersistenceRequired();
    }

    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new LegacyAnimationController<>(this, "movement", laut ? 0 : 4, state ->
                state.setAndContinue(laut && isDeadOrDying() ? RawAnimation.begin().thenPlay("whywouldyoudothat")
                        : RawAnimation.begin().thenLoop(laut ? "idle" : "0"))));
    }

    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return animations; }
}
