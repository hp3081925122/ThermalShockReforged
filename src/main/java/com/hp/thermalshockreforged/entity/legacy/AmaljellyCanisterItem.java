package com.hp.thermalshockreforged.entity.legacy;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.MaterialContent;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public final class AmaljellyCanisterItem extends Item {
    public AmaljellyCanisterItem() { super(new Properties().stacksTo(1).rarity(Rarity.UNCOMMON)); }
    @Override public void appendHoverText(ItemStack stack, net.minecraft.world.level.Level context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("item.thermal_shock_reforged.amaljelly_canister.description_0"));
    }

    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) return InteractionResultHolder.fail(stack);
        if (level instanceof ServerLevel server) {
            BlockPos pos = new BlockPos(player.getX(), player.getY() + 1, player.getZ());
            LilJellyEntity jelly = LegacyContent.LIL_JELLY.get().spawn(server, null, null, null, pos, MobSpawnType.MOB_SUMMONED, false, false);
            if (jelly == null || jelly.isRemoved() || server.getEntity(jelly.getUUID()) != jelly) {
                ThermalShockReforged.LOGGER.debug("Amaljelly deployment rejected: player={}, hand={}, position={}", player.getUUID(), hand, pos);
                if (jelly != null && !jelly.isRemoved()) jelly.discard();
                return InteractionResultHolder.fail(stack);
            }
            jelly.setYRot(server.random.nextFloat() * 360);
            server.playSound(null, player.blockPosition(), SoundEvents.EVOKER_CAST_SPELL, SoundSource.NEUTRAL, 1, 3);
            server.sendParticles(ParticleTypes.WITCH, player.getX(), player.getY(), player.getZ(), 15, 1, 1, 1, .1);
            exchangeOne(player, hand, new ItemStack(MaterialContent.items().get("empty_amaljelly_canister").get()));
            player.getCooldowns().addCooldown(this, 60);
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }

    public static void exchangeOne(Player player, InteractionHand hand, ItemStack replacement) {
        ItemStack input = player.getItemInHand(hand);
        input.shrink(1);
        if (input.isEmpty()) player.setItemInHand(hand, replacement);
        else if (!player.getInventory().add(replacement)) player.drop(replacement, false);
        player.getInventory().setChanged();
    }
}
