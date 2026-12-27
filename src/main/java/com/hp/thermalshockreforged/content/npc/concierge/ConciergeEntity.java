package com.hp.thermalshockreforged.content.npc.concierge;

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

public final class ConciergeEntity extends PathfinderMob implements GeoEntity, ServerEndTickTask {
    private static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(ConciergeEntity.class, EntityDataSerializers.STRING);
    private final AnimationFactory animations = GeckoLibUtil.createFactory(this);
    private int noticeSchedule;
    public ConciergeEntity(EntityType<? extends ConciergeEntity> type, Level level) { super(type, level); xpReward = 0; if (atShalespring()) entityData.set(TEXTURE, "conciergeshalespring"); setCustomName(Component.translatable("entity.thermal_shock_reforged.concierge.display_name")); setCustomNameVisible(true); setPersistenceRequired(); }
    public static AttributeSupplier.Builder createAttributes() { return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 75).add(Attributes.ARMOR, 64).add(Attributes.MOVEMENT_SPEED, 0).add(Attributes.ATTACK_DAMAGE, 0).add(Attributes.FOLLOW_RANGE, 16).add(Attributes.KNOCKBACK_RESISTANCE, 1).add(net.minecraftforge.common.ForgeMod.STEP_HEIGHT_ADDITION.get(), (0) - 0.6F); }
    @Override protected void defineSynchedData() { super.defineSynchedData(); entityData.define(TEXTURE, "concierge"); }
    public boolean atShalespring() { return getType() == ConciergeContent.SHALESPRING.get(); }
    public String texture() { return entityData.get(TEXTURE); }
    @Override public boolean removeWhenFarAway(double distance) { return false; }
    @Override public boolean isInvulnerableTo(DamageSource source) {
        if (source.isBypassInvul()) return false;
        return !(source.getEntity() instanceof net.minecraft.world.entity.player.Player player && player.isCreative());
    }
    @Override protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        super.mobInteract(player, hand);
        if (player instanceof ServerPlayer serverPlayer) {
            var item = net.minecraft.core.Registry.ITEM.getKey(player.getMainHandItem().getItem());
            if (item.toString().equals("untagged_mobs:scrambler")) {
                serverPlayer.displayClientMessage(Component.translatable("message.thermal_shock_reforged.concierge.static"), true);
                if (!atShalespring()) entityData.set(TEXTURE, "concierge_static");
            } else if (isShiftKeyDown()) {
                if (!atShalespring()) triggerAnim("procedure", "notice");
                noticeSchedule |= 1 << 19;
                ServerEndTickTasks.schedule(serverPlayer.getLevel(), getUUID());
                ThermalShockReforged.LOGGER.debug("Concierge notice armed: entity={}, pendingEndTickSlots={}", getUUID(), Integer.bitCount(noticeSchedule));
            } else {
                ConciergeContent.open(serverPlayer, this, blockPosition(), ConciergePage.MAIN);
            }
        }
        return InteractionResult.sidedSuccess(getLevel().isClientSide);
    }
    @Override public SpawnGroupData finalizeSpawn(net.minecraft.world.level.ServerLevelAccessor world, net.minecraft.world.DifficultyInstance difficulty, MobSpawnType reason, SpawnGroupData group, net.minecraft.nbt.CompoundTag spawnTag) { var result = super.finalizeSpawn(world, difficulty, reason, group, spawnTag); if (!atShalespring()) setNoGravity(true); return result; }
    @Override public void tick() {
        super.tick();
        if (noticeSchedule != 0 && getLevel() instanceof ServerLevel server) ServerEndTickTasks.schedule(server, getUUID());
    }
    @Override public void onAddedToWorld() { super.onAddedToWorld(); if (noticeSchedule != 0 && getLevel() instanceof ServerLevel server) ServerEndTickTasks.schedule(server, getUUID()); }
    @Override public void endTick(ServerLevel server) {
        if (isRemoved() || noticeSchedule == 0) return;
        boolean completed = (noticeSchedule & 1) != 0;
        noticeSchedule >>>= 1;
        if (completed) setShiftKeyDown(false);
        if (noticeSchedule != 0) ServerEndTickTasks.schedule(server, getUUID());
    }
    @Override protected void tickDeath() { if (++deathTime >= 20) remove(RemovalReason.KILLED); }
    @Override public void addAdditionalSaveData(CompoundTag tag) { super.addAdditionalSaveData(tag); tag.putString("Texture", texture()); tag.putInt("ConciergeNoticeSchedule", noticeSchedule); tag.putBoolean("ConciergeNoticeShifted", isShiftKeyDown()); }
    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (!tag.contains("NeoForgeData", 10) && tag.contains("ForgeData", 10)) getPersistentData().merge(tag.getCompound("ForgeData"));
        if (tag.contains("Texture")) entityData.set(TEXTURE, tag.getString("Texture"));
        int legacyTicks = net.minecraft.util.Mth.clamp(tag.getInt("ConciergeNoticeTicks"), 0, 20);
        noticeSchedule = tag.contains("ConciergeNoticeSchedule") ? tag.getInt("ConciergeNoticeSchedule") & 0xfffff : legacyTicks > 0 ? 1 << (legacyTicks - 1) : 0;
        if (noticeSchedule != 0) setShiftKeyDown(!tag.contains("ConciergeNoticeShifted") || tag.getBoolean("ConciergeNoticeShifted"));
        setPersistenceRequired();
    }
    @Override public void registerControllers(AnimationData controllers) {
        controllers.shouldPlayWhilePaused = true;
        var procedure = new ClipController<>(this, "procedure", 4, state -> PlayState.STOP).triggerableAnim("notice", new AnimationBuilder().playOnce("notice"));
        controllers.addAnimationController(new ClipController<>(this, "movement", 4, state -> procedure.isPlayingTriggeredAnimation() ? PlayState.STOP : ClipController.play(state, new AnimationBuilder().loop(atShalespring() ? "0" : "idle"))));
        controllers.addAnimationController(procedure);
    }
    @Override public AnimationFactory getFactory() { return animations; }
}
