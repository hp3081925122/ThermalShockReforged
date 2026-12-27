package com.hp.thermalshockreforged.mixin;

import com.hp.thermalshockreforged.content.status.StatusContent;
import com.hp.thermalshockreforged.content.status.StatusEvents;
import com.hp.thermalshockreforged.content.status.InfectionStatus;
import com.hp.thermalshockreforged.content.status.ParryingStatus;
import com.hp.thermalshockreforged.combat.AttackAttemptEvent;
import com.hp.thermalshockreforged.combat.PreArmorDamageEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.tags.TagKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.Registry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityStatusMixin {
    @org.spongepowered.asm.mixin.Unique private static final TagKey<EntityType<?>> thermalShockReforged$water = TagKey.create(Registry.ENTITY_TYPE_REGISTRY, new ResourceLocation("sensitive_to_impaling"));
    @org.spongepowered.asm.mixin.Unique private static final TagKey<EntityType<?>> thermalShockReforged$arthropods = TagKey.create(Registry.ENTITY_TYPE_REGISTRY, new ResourceLocation("sensitive_to_bane_of_arthropods"));
    @org.spongepowered.asm.mixin.Unique private static final TagKey<EntityType<?>> thermalShockReforged$smite = TagKey.create(Registry.ENTITY_TYPE_REGISTRY, new ResourceLocation("sensitive_to_smite"));

    @org.spongepowered.asm.mixin.Unique private static final TagKey<EntityType<?>> thermalShockReforged$breathing =
            TagKey.create(Registry.ENTITY_TYPE_REGISTRY, new ResourceLocation("can_breathe_under_water"));

    @Inject(method = "canBreatheUnderwater", at = @At("HEAD"), cancellable = true)
    private void thermalShockReforged$breathing(CallbackInfoReturnable<Boolean> callback) {
        if (((LivingEntity)(Object)this).getType().is(thermalShockReforged$breathing)) callback.setReturnValue(true);
    }

    @Inject(method = "getMobType", at = @At("HEAD"), cancellable = true)
    private void thermalShockReforged$mobType(CallbackInfoReturnable<MobType> callback) {
        var type = ((LivingEntity)(Object)this).getType();
        if (type.is(thermalShockReforged$water)) callback.setReturnValue(MobType.WATER);
        else if (type.is(thermalShockReforged$arthropods)) callback.setReturnValue(MobType.ARTHROPOD);
        else if (type.is(thermalShockReforged$smite)) callback.setReturnValue(MobType.UNDEAD);
    }

    @org.spongepowered.asm.mixin.injection.Redirect(method = "hurt", at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/LivingEntity;invulnerableTime:I", opcode = org.objectweb.asm.Opcodes.GETFIELD, ordinal = 0))
    private int thermalShockReforged$cooldown(LivingEntity entity, DamageSource source, float amount) {
        String type = source.getMsgId();
        return ("therm_iframe_bypass".equals(type) || "errant_damage".equals(type)) ? 0 : entity.invulnerableTime;
    }

    @Inject(method = "getDamageAfterMagicAbsorb", at = @At("HEAD"), cancellable = true)
    private void thermalShockReforged$arrivalProtection(DamageSource source, float amount, CallbackInfoReturnable<Float> callback) {
        LivingEntity entity = (LivingEntity)(Object)this;
        if (!(entity instanceof com.hp.thermalshockreforged.content.atlas.AtlasArrivalState arrival) || arrival.arrivalProtectionTicks() <= 0 || source.isBypassMagic() || source.equals(net.minecraft.world.damagesource.DamageSource.OUT_OF_WORLD)) return;
        if (Float.isFinite(amount) && amount > 0) {
            if (amount < 3.4028235E37F) {
                if (entity instanceof net.minecraft.server.level.ServerPlayer player) player.awardStat(net.minecraft.stats.Stats.DAMAGE_RESISTED, Math.round(amount * 10));
                else if (source.getEntity() instanceof net.minecraft.server.level.ServerPlayer attacker) attacker.awardStat(net.minecraft.stats.Stats.DAMAGE_DEALT_RESISTED, Math.round(amount * 10));
            }
        }
        callback.setReturnValue(0F);
    }
    @org.spongepowered.asm.mixin.injection.Redirect(method = "tickEffects", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/syncher/SynchedEntityData;get(Lnet/minecraft/network/syncher/EntityDataAccessor;)Ljava/lang/Object;", ordinal = 0), require = 1)
    private Object thermalShockReforged$replaceArrivalParticles(net.minecraft.network.syncher.SynchedEntityData data, net.minecraft.network.syncher.EntityDataAccessor<?> key) {
        Object original = data.get(key);
        if (((LivingEntity)(Object)this).hasEffect(com.hp.thermalshockreforged.content.armor.fabricated.FabricatedArmorContent.COOLDOWN_VISUAL.get())) return 0;
        return com.hp.thermalshockreforged.content.atlas.AtlasArrivalVisuals.active((LivingEntity)(Object)this) ? 0 : original;
    }
    @Inject(method = "tickEffects", at = @At("TAIL"))
    private void thermalShockReforged$arrivalParticles(CallbackInfo callback) {
        LivingEntity entity = (LivingEntity)(Object)this;
        if (entity instanceof com.hp.thermalshockreforged.content.atlas.AtlasArrivalState arrival) arrival.tickArrivalProtection();
        com.hp.thermalshockreforged.content.atlas.AtlasArrivalVisuals.tick(entity);
        com.hp.thermalshockreforged.world.sanctum.PylonBuildingLock.tick(entity);
    }

    @Inject(method = "removeAllEffects", at = @At("TAIL"), cancellable = true)
    private void thermalShockReforged$clearArrival(CallbackInfoReturnable<Boolean> callback) {
        LivingEntity entity = (LivingEntity)(Object)this;
        if (com.hp.thermalshockreforged.entity.sopel.SopelEntityContent.clearOwnerCooldown(entity)) callback.setReturnValue(true);
        if (entity.hasEffect(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE)) return;
        if (!entity.getLevel().isClientSide && entity instanceof com.hp.thermalshockreforged.content.atlas.AtlasArrivalState arrival && arrival.arrivalProtectionTicks() > 0) { arrival.beginArrivalProtection(0); callback.setReturnValue(true); }
    }
    @Inject(method = "curePotionEffects", remap = false, at = @At("TAIL"), cancellable = true)
    private void thermalShockReforged$cureArrival(net.minecraft.world.item.ItemStack cure, CallbackInfoReturnable<Boolean> callback) {
        LivingEntity entity = (LivingEntity)(Object)this;
        if (entity.hasEffect(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE)) return;
        if (!entity.getLevel().isClientSide && cure.is(net.minecraft.world.item.Items.MILK_BUCKET) && entity instanceof com.hp.thermalshockreforged.content.atlas.AtlasArrivalState arrival && arrival.arrivalProtectionTicks() > 0) { arrival.beginArrivalProtection(0); callback.setReturnValue(true); }
    }
    @Inject(method = "removeEffect", at = @At("TAIL"), cancellable = true)
    private void thermalShockReforged$removeArrival(net.minecraft.world.effect.MobEffect effect, CallbackInfoReturnable<Boolean> callback) {
        LivingEntity entity = (LivingEntity)(Object)this;
        if (entity.hasEffect(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE)) return;
        if (!entity.getLevel().isClientSide && effect.equals(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE) && entity instanceof com.hp.thermalshockreforged.content.atlas.AtlasArrivalState arrival && arrival.arrivalProtectionTicks() > 0) { arrival.beginArrivalProtection(0); callback.setReturnValue(true); }
    }
    @Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
    private void thermalShockReforged$infectionAttack(DamageSource source, float amount, CallbackInfoReturnable<Boolean> callback) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (!(entity instanceof Player)) {
            InfectionStatus.onAttack(entity, source);
            if (MinecraftForge.EVENT_BUS.post(new AttackAttemptEvent(entity, source, amount))) callback.setReturnValue(false);
        }
    }

    @Inject(method = "onEffectRemoved", at = @At("TAIL"))
    private void thermalShockReforged$infectionRemoved(MobEffectInstance instance, CallbackInfo callback) {
        if (instance.getEffect() == StatusContent.INFECTED.get()) InfectionStatus.onRemoved((LivingEntity) (Object) this);
        if (instance.getEffect() == StatusContent.TIMED_HEAL.get()) StatusEvents.onTimedHealRemoved((LivingEntity) (Object) this);
    }

    @Inject(method = "onEffectAdded", at = @At("TAIL"))
    private void thermalShockReforged$effectAdded(MobEffectInstance instance, Entity source, CallbackInfo callback) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (!entity.getLevel().isClientSide && instance.getEffect() == StatusContent.ELECTRIFIED.get()) {
            StatusEvents.playElectrifiedVisual(entity);
        }
    }

    @Inject(method = "onEffectUpdated", at = @At("TAIL"))
    private void thermalShockReforged$effectUpdated(MobEffectInstance instance, boolean reapplyModifiers, Entity source, CallbackInfo callback) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (reapplyModifiers && !entity.getLevel().isClientSide && instance.getEffect() == StatusContent.ELECTRIFIED.get()) {
            StatusEvents.playElectrifiedVisual(entity);
        }
    }

    @Inject(method = "actuallyHurt", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getDamageAfterArmorAbsorb(Lnet/minecraft/world/damagesource/DamageSource;F)F", ordinal = 0), require = 1)
    private void thermalShockReforged$parryBeforeArmor(DamageSource source, float amount, CallbackInfo callback) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (!(entity instanceof Player)) {
            ParryingStatus.beforeArmor(entity);
            MinecraftForge.EVENT_BUS.post(new PreArmorDamageEvent(entity, source, amount));
        }
    }
}
