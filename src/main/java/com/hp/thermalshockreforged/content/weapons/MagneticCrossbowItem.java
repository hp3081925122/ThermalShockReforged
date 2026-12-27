package com.hp.thermalshockreforged.content.weapons;

import com.hp.thermalshockreforged.animation.GeoItem;
import com.hp.thermalshockreforged.animation.ClipController;
import com.hp.thermalshockreforged.animation.AnimationSync;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.MaterialContent;
import com.hp.thermalshockreforged.entity.projectile.ProjectileContent;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public final class MagneticCrossbowItem extends Item implements GeoItem {
    private final BoundedItemAnimationCache animations = new BoundedItemAnimationCache(this);
    private final boolean zenith;
    public MagneticCrossbowItem() { this(false); }
    public MagneticCrossbowItem(boolean zenith) {
        super(new Properties().durability(800).fireResistant().rarity(Rarity.UNCOMMON));
        this.zenith = zenith;
        AnimationSync.registerItem(this);
    }
    public String textureName() { return zenith ? "zenith_crossbow" : "magnetic_crossbow"; }
    public boolean isZenith() { return zenith; }
    @Override public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) { return false; }
    @Override public int getEnchantmentValue() { return 5; }
    @Override public boolean onEntitySwing(ItemStack stack, LivingEntity wielder) {
        InteractionHand hand = wielder.getMainHandItem() == stack ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        boolean result = super.onEntitySwing(stack, wielder);
        if (!(wielder instanceof Player player) || !(player.getLevel() instanceof ServerLevel server) || player.getCooldowns().isOnCooldown(this)) return result;
        Item ammo = MaterialContent.items().get("specialized_round").get();
        if (!WeaponAmmo.has(player, ammo)) {
            server.playSound(null, player.blockPosition(), SoundEvents.STONE_BUTTON_CLICK_ON, SoundSource.NEUTRAL, 1, 5);
            return result;
        }
        var bomb = ProjectileContent.MAGNETIC_BOMB.get().spawn(server, null, null, null, new BlockPos(player.getX(), player.getY() + 1, player.getZ()), MobSpawnType.MOB_SUMMONED, false, false);
        if (bomb == null || bomb.isRemoved() || server.getEntity(bomb.getUUID()) != bomb) {
            ThermalShockReforged.LOGGER.debug("Magnetic crossbow spawn was rejected for player {}", player.getUUID());
            return result;
        }
        bomb.setDeltaMovement(player.getLookAngle().scale(2));
        player.getCooldowns().addCooldown(this, 40);
        triggerAnim(player, GeoItem.getOrAssignId(stack, server), "procedure", "1");
        server.playSound(null, player.blockPosition(), Registry.SOUND_EVENT.get(new ResourceLocation(ThermalShockReforged.MOD_ID, "magnet_bow_25")), SoundSource.NEUTRAL, .7F, 1);
        MagneticCycleSoundEntity.submit(server, player.getX(), player.getY(), player.getZ());
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 15, 2, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 2, 0, true, false));
        WeaponAmmo.consume(player, ammo);
        return result;
    }
    @Override public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, level, entity, slot, selected);
        if (level instanceof ServerLevel server) GeoItem.getOrAssignId(stack, server);
        if (selected && entity instanceof LivingEntity living) {
            HeldWeaponState.refreshNoMelee(living);
            if (living.isShiftKeyDown()) HeldWeaponState.refreshMagneticZoom(living);
        }
    }
    @Override public void appendHoverText(ItemStack stack, net.minecraft.world.level.Level context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        for (int line = 0; line < 3; line++) lines.add(Component.translatable(getDescriptionId() + ".description_" + line));
    }
    public void pruneAnimations() { animations.prune(); }
    public void clearAnimations() { animations.clear(); }
    @Override public void registerControllers(AnimationData controllers) {
        var procedure = new ClipController<>(this, "procedure", 0, state -> PlayState.STOP).triggerableAnim("1", new AnimationBuilder().playOnce("1"));
        controllers.addAnimationController(procedure);
        controllers.addAnimationController(new ClipController<>(this, "idle", 0, state -> procedure.isPlayingTriggeredAnimation() ? PlayState.STOP : ClipController.play(state, new AnimationBuilder().loop("0"))));
    }
    @Override public AnimationFactory getFactory() { return animations; }
}
