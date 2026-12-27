package com.hp.thermalshockreforged.mixin;

import com.hp.thermalshockreforged.content.status.InfectionStatus;
import com.hp.thermalshockreforged.content.status.ParryingStatus;
import com.hp.thermalshockreforged.combat.AttackAttemptEvent;
import com.hp.thermalshockreforged.combat.PreArmorDamageEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.network.syncher.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class PlayerInfectionStatusMixin extends LivingEntity implements com.hp.thermalshockreforged.content.atlas.AtlasArrivalState {
    protected PlayerInfectionStatusMixin(EntityType<? extends LivingEntity> type, Level level) { super(type, level); }
    @org.spongepowered.asm.mixin.Unique private static final EntityDataAccessor<Integer> thermalShockReforged$visual = SynchedEntityData.defineId(Player.class, EntityDataSerializers.INT);
    @Inject(method = "defineSynchedData", at = @At("TAIL"))
    private void thermalShockReforged$initVisual(CallbackInfo callback) { getEntityData().define(thermalShockReforged$visual, 0); }
    @Override public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (key.equals(thermalShockReforged$visual)) receiveArrivalProtectionData(getEntityData().get(thermalShockReforged$visual));
    }
    @org.spongepowered.asm.mixin.Unique private int thermalShockReforged$arrivalTicks;
    @org.spongepowered.asm.mixin.Unique private boolean thermalShockReforged$arrivalVisualDirty;
    @Override public int arrivalProtectionTicks() { return thermalShockReforged$arrivalTicks; }
    @Override public boolean hasArrivalProtectionVisual() { return getEntityData().get(thermalShockReforged$visual) > 0; }
    @Override public void beginArrivalProtection(int ticks) {
        Player player = (Player)(Object)this;
        if (player.getLevel().isClientSide) return;
        thermalShockReforged$arrivalTicks = net.minecraft.util.Mth.clamp(ticks, 0, 180);
        if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer && serverPlayer.connection == null) {
            thermalShockReforged$arrivalVisualDirty = thermalShockReforged$arrivalTicks > 0;
            return;
        }
        thermalShockReforged$arrivalVisualDirty = false;
        player.getEntityData().set(thermalShockReforged$visual, thermalShockReforged$arrivalTicks);
    }
    @Override public void tickArrivalProtection() {
        Player player = (Player)(Object)this;
        if (!player.getLevel().isClientSide && thermalShockReforged$arrivalVisualDirty && player instanceof net.minecraft.server.level.ServerPlayer serverPlayer && serverPlayer.connection != null) {
            thermalShockReforged$arrivalVisualDirty = false;
            player.getEntityData().set(thermalShockReforged$visual, thermalShockReforged$arrivalTicks);
        }
        if (thermalShockReforged$arrivalTicks > 0 && --thermalShockReforged$arrivalTicks == 0 && !player.getLevel().isClientSide) {
            thermalShockReforged$arrivalVisualDirty = false;
            player.getEntityData().set(thermalShockReforged$visual, 0);
        }
    }
    @Override public void receiveArrivalProtectionData(int ticks) {
        if (((Player)(Object)this).getLevel().isClientSide) thermalShockReforged$arrivalTicks = net.minecraft.util.Mth.clamp(ticks, 0, 180);
    }
    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void thermalShockReforged$saveArrival(net.minecraft.nbt.CompoundTag tag, CallbackInfo callback) { if (thermalShockReforged$arrivalTicks > 0) tag.putInt("ThermalShockReforgedArrivalTicks", thermalShockReforged$arrivalTicks); }
    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void thermalShockReforged$loadArrival(net.minecraft.nbt.CompoundTag tag, CallbackInfo callback) {
        thermalShockReforged$arrivalTicks = net.minecraft.util.Mth.clamp(tag.getInt("ThermalShockReforgedArrivalTicks"), 0, 180);
        thermalShockReforged$arrivalVisualDirty = thermalShockReforged$arrivalTicks > 0;
    }

    @Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
    private void thermalShockReforged$infectionAttack(DamageSource source, float amount, CallbackInfoReturnable<Boolean> callback) {
        Player entity = (Player) (Object) this;
        InfectionStatus.onAttack(entity, source);
        if (MinecraftForge.EVENT_BUS.post(new AttackAttemptEvent(entity, source, amount))) callback.setReturnValue(false);
    }

    @Inject(method = "actuallyHurt", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getDamageAfterArmorAbsorb(Lnet/minecraft/world/damagesource/DamageSource;F)F", ordinal = 0), require = 1)
    private void thermalShockReforged$parryBeforeArmor(DamageSource source, float amount, CallbackInfo callback) {
        Player player = (Player) (Object) this;
        ParryingStatus.beforeArmor(player);
        MinecraftForge.EVENT_BUS.post(new PreArmorDamageEvent(player, source, amount));
    }
}
