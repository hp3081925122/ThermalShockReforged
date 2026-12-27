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
import com.hp.thermalshockreforged.entity.projectile.LiteprismBeamEntity;
import java.util.List;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

public final class LiteprismLaserItem extends Item implements GeoItem {
    private final BoundedItemAnimationCache animations = new BoundedItemAnimationCache(this);
    public LiteprismLaserItem() {
        super(new Properties().durability(1000).rarity(Rarity.UNCOMMON));
        AnimationSync.registerItem(this);
    }
    @Override public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) { return false; }
    @Override public int getEnchantmentValue() { return 5; }
    @Override public int getUseDuration(ItemStack stack) { return 20; }
    @Override public boolean onEntitySwing(ItemStack stack, LivingEntity wielder) {
        InteractionHand hand = wielder.getMainHandItem() == stack ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        if (!(wielder instanceof Player player) || !(player.getLevel() instanceof ServerLevel server) || player.getCooldowns().isOnCooldown(this)) return false;
        Item ammo = MaterialContent.items().get("specialized_round").get();
        if (!WeaponAmmo.has(player, ammo)) return false;
        player.getCooldowns().addCooldown(this, 5);
        triggerAnim(player, GeoItem.getOrAssignId(stack, server), "procedure", "1");
        server.playSound(null, player.blockPosition(), Registry.SOUND_EVENT.get(new ResourceLocation(ThermalShockReforged.MOD_ID, "laser_fires")), SoundSource.NEUTRAL, 1, 1);
        int segments = LiteprismBeamEntity.fireWeaponLine(server, player);
        WeaponAmmo.consume(player, ammo);
        ThermalShockReforged.LOGGER.debug("Liteprism laser fired: player={}, hand={}, segments={}", player.getUUID(), hand, segments);
        return false;
    }
    @Override public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, level, entity, slot, selected);
        if (level instanceof ServerLevel server) GeoItem.getOrAssignId(stack, server);
        if (selected && entity instanceof LivingEntity living) HeldWeaponState.refreshNoMelee(living);
    }
    @Override public void appendHoverText(ItemStack stack, net.minecraft.world.level.Level context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        for (int line = 0; line < 4; line++) lines.add(Component.translatable("item.thermal_shock_reforged.liteprism_laser.description_" + line));
    }
    public void pruneAnimations() { animations.prune(); }
    public void clearAnimations() { animations.clear(); }
    @Override public void registerControllers(AnimationData controllers) {
        var procedure = new ClipController<>(this, "procedure", 0, state -> PlayState.STOP);
        for (String clip : List.of("1", "2")) procedure.triggerableAnim(clip, new AnimationBuilder().playOnce(clip));
        controllers.addAnimationController(procedure);
        controllers.addAnimationController(new ClipController<>(this, "idle", 0, state -> procedure.isPlayingTriggeredAnimation() ? PlayState.STOP : ClipController.play(state, new AnimationBuilder().loop("0"))));
    }
    @Override public AnimationFactory getFactory() { return animations; }
}
