package com.hp.thermalshockreforged.content.npc.larvae;

import com.hp.thermalshockreforged.animation.GeoEntity;
import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.util.GeckoLibUtil;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.entity.qo.QoMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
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

public final class LarvaeEntity extends PathfinderMob implements GeoEntity {
    private static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(LarvaeEntity.class, EntityDataSerializers.STRING);
    private final AnimationFactory animations = GeckoLibUtil.createFactory(this);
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
                .add(Attributes.KNOCKBACK_RESISTANCE, 1).add(net.minecraftforge.common.ForgeMod.STEP_HEIGHT_ADDITION.get(), (0) - 0.6F);
    }

    @Override protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(TEXTURE, "larvae");
    }

    @Override protected void registerGoals() { }
    @Override public boolean removeWhenFarAway(double distance) { return false; }
    public boolean isLaut() { return laut; }
    public String texture() { return entityData.get(TEXTURE); }

    @Override public boolean hurt(DamageSource source, float amount) {
        var direct = source.getDirectEntity();
        if (direct instanceof AbstractArrow || direct instanceof ThrownPotion || direct instanceof AreaEffectCloud
                || "inFire".equals(source.getMsgId()) || "fall".equals(source.getMsgId()) || "cactus".equals(source.getMsgId())
                || "drown".equals(source.getMsgId()) || "lightningBolt".equals(source.getMsgId()) || "explosion".equals(source.getMsgId())
                || "trident".equals(source.getMsgId()) || "anvil".equals(source.getMsgId()) || "dragonBreath".equals(source.getMsgId())
                || "wither".equals(source.getMsgId()) || "witherSkull".equals(source.getMsgId())) return false;
        return super.hurt(source, amount);
    }

    @Override protected void dropCustomDeathLoot(DamageSource source, int looting, boolean hitByPlayer) {
        super.dropCustomDeathLoot(source, looting, hitByPlayer);
        if (laut) spawnAtLocation(new ItemStack(Registry.ITEM.get(new ResourceLocation(ThermalShockReforged.MOD_ID, "special_ruby"))));
    }

    @Override protected SoundEvent getDeathSound() {
        return laut ? Registry.SOUND_EVENT.get(new ResourceLocation(ThermalShockReforged.MOD_ID, "cavebloomer_death")) : super.getDeathSound();
    }

    @Override protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        super.mobInteract(player, hand);
        if (player instanceof ServerPlayer server && isAlive()) {
            var page = laut ? LarvaePage.LAUT_PAIN : QoMenu.completed(server, "spooky_month_2") ? LarvaePage.EPL_10
                    : QoMenu.completed(server, "spooky_month_1") ? LarvaePage.EPL_4 : LarvaePage.EPL_1;
            LarvaeContent.open(server, this, blockPosition(), page);
        }
        return InteractionResult.sidedSuccess(getLevel().isClientSide);
    }

    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("Texture", texture());
    }

    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Texture") && tag.getString("Texture").matches("[a-z0-9_./-]+")) entityData.set(TEXTURE, tag.getString("Texture"));
        setPersistenceRequired();
    }

    @Override public void registerControllers(AnimationData controllers) {
        controllers.addAnimationController(new ClipController<>(this, "movement", laut ? 0 : 4, state ->
                ClipController.play(state, laut && isDeadOrDying() ? new AnimationBuilder().playOnce("whywouldyoudothat")
                        : new AnimationBuilder().loop(laut ? "idle" : "0"))));
    }

    @Override public AnimationFactory getFactory() { return animations; }
}
