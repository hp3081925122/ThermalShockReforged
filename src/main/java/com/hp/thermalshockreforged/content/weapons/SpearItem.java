package com.hp.thermalshockreforged.content.weapons;

import com.hp.thermalshockreforged.animation.GeoItem;
import com.hp.thermalshockreforged.animation.ClipController;
import com.hp.thermalshockreforged.animation.AnimationSync;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.status.aura.AuraContent;
import java.util.List;
import net.minecraft.advancements.Advancement;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public final class SpearItem extends Item implements GeoItem {
    public enum Kind {
        SPELEOTHEM(1800, 9, 5, 32, 35, "speleothem", "speleothem", true),
        RUBY(1200, 5.5, 3, 20, 23, "rubyspearalt", "rubyspearalt", false),
        CARBORUNDUM(900, 6.5, 3, 20, 23, "rubyspearalt", "carborundum_spear", false),
        HI_VOLT(1200, 6, 3, 16, 16, "hi_volt_lance", "hi_volt_lance", false),
        BLOODSTONE_HALBERD(1200, 5.5, 3, 20, 20, "bloodhalberd", "bloodhalberd", false),
        CARBORUNDUM_HALBERD(900, 6.5, 3, 20, 20, "bloodhalberd", "carborundum_halberd", false);
        final int durability, reach, first, last;
        final double damage;
        public final String model, texture;
        final boolean cryo;
        Kind(int durability, double damage, int reach, int first, int last, String model, String texture, boolean cryo) {
            this.durability = durability; this.damage = damage; this.reach = reach; this.first = first; this.last = last; this.model = model; this.texture = texture; this.cryo = cryo;
        }
        boolean halberd() { return this == BLOODSTONE_HALBERD || this == CARBORUNDUM_HALBERD; }
    }
    private final Kind kind;
    public Kind kind() { return kind; }
    private final BoundedItemAnimationCache animations = new BoundedItemAnimationCache(this);
    public SpearItem(Kind kind) {
        super(new Properties().durability(kind.durability).rarity(kind.cryo || kind == Kind.HI_VOLT ? net.minecraft.world.item.Rarity.UNCOMMON : net.minecraft.world.item.Rarity.COMMON));
        this.kind = kind;
        AnimationSync.registerItem(this);
    }
    @Override public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) { return false; }
    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) return InteractionResultHolder.fail(stack);
        if (kind == Kind.HI_VOLT) {
            if (level instanceof net.minecraft.server.level.ServerLevel server) {
                player.getCooldowns().addCooldown(this, 120);
                triggerAnim(player, GeoItem.getOrAssignId(stack, server), "procedure", "2");
                player.addEffect(new MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 20, 1, false, true));
                HiVoltPulseEntity.submit(server, player, true);
                server.playSound(null, player.blockPosition(), net.minecraft.core.Registry.SOUND_EVENT.get(new ResourceLocation(ThermalShockReforged.MOD_ID, "sparkhum")), SoundSource.NEUTRAL, 1, 1);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        player.getCooldowns().addCooldown(this, 26);
        var look = player.getLookAngle();
        player.setDeltaMovement(player.getDeltaMovement().add(look.x, .25, look.z));
        player.hasImpulse = true;
        if (!level.isClientSide) {
            player.hurtMarked = true;
            player.addEffect(new MobEffectInstance(AuraContent.DAMAGING_AURA.get(), 17, kind.halberd() ? 3 : 2, true, false));
            level.playSound(null, player.blockPosition(), net.minecraft.sounds.SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.NEUTRAL, 1, 1);
            SpeleothemSoundEntity.submit((net.minecraft.server.level.ServerLevel) level, player.getX(), player.getY(), player.getZ(), 26, 29);
        }
        if (level instanceof net.minecraft.server.level.ServerLevel server) triggerAnim(player, GeoItem.getOrAssignId(stack, server), "procedure", "1");
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
    @Override public boolean onEntitySwing(ItemStack stack, LivingEntity wielder) {
        InteractionHand hand = wielder.getMainHandItem() == stack ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        if (kind == Kind.SPELEOTHEM && wielder instanceof Player player) {
            if (player.getCooldowns().isOnCooldown(this)) return false;
            player.getCooldowns().addCooldown(this, 35);
        }
        if (!wielder.getLevel().isClientSide) {
            wielder.getLevel().playSound(null, wielder.blockPosition(), net.minecraft.sounds.SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.NEUTRAL, 1, kind.halberd() ? 1 : 3);
            if (kind == Kind.HI_VOLT) {
                wielder.getLevel().playSound(null, wielder.blockPosition(), net.minecraft.core.Registry.SOUND_EVENT.get(new ResourceLocation(ThermalShockReforged.MOD_ID, "galvanitehurt")), SoundSource.NEUTRAL, .5F, 8);
                HiVoltPulseEntity.submit((net.minecraft.server.level.ServerLevel) wielder.getLevel(), wielder, false);
            } else if (kind.halberd()) SpeleothemSoundEntity.submitSingle((net.minecraft.server.level.ServerLevel) wielder.getLevel(), wielder.getX(), wielder.getY(), wielder.getZ(), 20, .7F, 3);
            else if (kind == Kind.SPELEOTHEM) SpeleothemSoundEntity.follow((net.minecraft.server.level.ServerLevel) wielder.getLevel(), wielder, kind.first, kind.last);
            else SpeleothemSoundEntity.submit((net.minecraft.server.level.ServerLevel) wielder.getLevel(), wielder.getX(), wielder.getY(), wielder.getZ(), kind.first, kind.last);
        }
        if (wielder.getLevel() instanceof net.minecraft.server.level.ServerLevel server) triggerAnim(wielder, GeoItem.getOrAssignId(stack, server), "procedure", kind.halberd() && wielder.getRandom().nextBoolean() ? "2" : "1");
        return false;
    }
    @Override public boolean hurtEnemy(ItemStack stack, LivingEntity victim, LivingEntity attacker) {
        boolean result = super.hurtEnemy(stack, victim, attacker);
        if (victim == attacker) return result;
        if (!victim.getLevel().isClientSide) stack.hurtAndBreak(1, attacker, broken -> broken.broadcastBreakEvent(net.minecraft.world.entity.EquipmentSlot.MAINHAND));
        if (!victim.isAlive() && attacker instanceof ServerPlayer player) {
            if (!((com.hp.thermalshockreforged.mixin.LivingDeathStateAccess) (Object) victim).thermalShockReforged$isDeathCommitted()) {
                ThermalShockReforged.LOGGER.debug("Spear kill challenge skipped before committed death: victim={}, attacker={}", victim.getUUID(), attacker.getUUID());
                return result;
            }
            Advancement advancement = player.server.getAdvancements().getAdvancement(new ResourceLocation(ThermalShockReforged.MOD_ID, "spear_kill_get"));
            if (advancement != null) for (String criterion : player.getAdvancements().getOrStartProgress(advancement).getRemainingCriteria()) player.getAdvancements().award(advancement, criterion);
        }
        return result;
    }
    @Override public void inventoryTick(ItemStack stack, Level level, net.minecraft.world.entity.Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, level, entity, slot, selected);
        if (selected && entity instanceof LivingEntity living && !level.isClientSide) {
            if (kind == Kind.SPELEOTHEM && living instanceof Player player && player.getCooldowns().isOnCooldown(this)) {
                HeldWeaponState.refreshNoMelee(living, 3, 20);
            } else HeldWeaponState.refreshReach(living, kind.reach);
        }
        if (level instanceof net.minecraft.server.level.ServerLevel server) GeoItem.getOrAssignId(stack, server);
    }
    @Override public void appendHoverText(ItemStack stack, net.minecraft.world.level.Level context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        if (kind == Kind.HI_VOLT) {
            lines.add(Component.translatable("item.thermal_shock_reforged.hi_volt_lance.description_0"));
            lines.add(Component.translatable("item.thermal_shock_reforged.hi_volt_lance.description_1"));
            return;
        }
        if (kind.cryo) lines.add(Component.translatable("tooltip.thermal_shock_reforged.weapon.cryo"));
        lines.add(Component.translatable("item.thermal_shock_reforged.spear.lunge"));
    }
    public void pruneAnimations() { animations.prune(); }
    public void clearAnimations() { animations.clear(); }
    @Override public void registerControllers(AnimationData controllers) {
        var procedure = new ClipController<>(this, "procedure", 0, state -> PlayState.STOP).triggerableAnim("1", new AnimationBuilder().playOnce("1"));
        if (kind == Kind.HI_VOLT || kind.halberd()) procedure.triggerableAnim("2", new AnimationBuilder().playOnce("2"));
        controllers.addAnimationController(procedure);
        controllers.addAnimationController(new ClipController<>(this, "idle", 0, state -> procedure.isPlayingTriggeredAnimation() ? PlayState.STOP : ClipController.play(state, new AnimationBuilder().loop("0"))));
    }
    @Override public AnimationFactory getFactory() { return animations; }
    @Override public com.google.common.collect.Multimap<net.minecraft.world.entity.ai.attributes.Attribute, AttributeModifier> getDefaultAttributeModifiers(net.minecraft.world.entity.EquipmentSlot slot) {
        if (slot != net.minecraft.world.entity.EquipmentSlot.MAINHAND) return super.getDefaultAttributeModifiers(slot);
        return com.google.common.collect.ImmutableMultimap.of(
                Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "Weapon modifier", kind.damage, AttributeModifier.Operation.ADDITION),
                Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_UUID, "Weapon modifier", -2.4, AttributeModifier.Operation.ADDITION));
    }
}
