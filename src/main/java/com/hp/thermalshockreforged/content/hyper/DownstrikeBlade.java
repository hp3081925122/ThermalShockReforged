package com.hp.thermalshockreforged.content.hyper;

import com.hp.thermalshockreforged.ThermalShockReforged;
import java.util.function.Consumer;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import com.hp.thermalshockreforged.content.tools.SwordItem;
import com.hp.thermalshockreforged.content.tools.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Block;

final class DownstrikeBlade extends SwordItem {
    private static final Tier TIER = new Tier() {
        @Override public int getUses() { return 300; }
        @Override public float getSpeed() { return 10; }
        @Override public float getAttackDamageBonus() { return 5; }
        @Override public int getEnchantmentValue() { return 8; }
        @Override public TagKey<Item> getRepairItems() { return Tier.repairTag("stratus_alloy"); }
        @Override public TagKey<Block> getIncorrectBlocksForDrops() { return BlockTags.INCORRECT_FOR_NETHERITE_TOOL; }
    };
    private final Identifier strike;

    DownstrikeBlade(boolean thermal) {
        super(TIER, 3, -2.8F, com.hp.thermalshockreforged.ModRegistration.item());
        strike = Identifier.fromNamespaceAndPath(ThermalShockReforged.MOD_ID, thermal ? "red_downstrike_attack_entity" : "blue_downstrike_attack_entity");
    }

    @Override public boolean onEntitySwing(ItemStack stack, LivingEntity wielder, InteractionHand hand) {
        if (!(wielder.level() instanceof ServerLevel server) || !wielder.isShiftKeyDown()
                || wielder instanceof Player player && player.getCooldowns().isOnCooldown(stack)) return false;
        var origin = wielder.getEyePosition();
        var look = wielder.getLookAngle();
        var probe = server.clip(new ClipContext(origin, origin.add(look.scale(18)), ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, wielder));
        if (server.isEmptyBlock(probe.getBlockPos())) return false;
        var hit = server.clip(new ClipContext(origin, origin.add(look.scale(16)), ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, wielder));
        var type = BuiltInRegistries.ENTITY_TYPE.getOptional(strike).orElseThrow();
        var attack = type.spawn(server, hit.getBlockPos().above(), EntitySpawnReason.MOB_SUMMONED);
        if (attack == null) return false;
        attack.setYRot(server.getRandom().nextFloat() * 360);
        if (wielder instanceof Player player) player.getCooldowns().addCooldown(stack, 200);
        var sound = BuiltInRegistries.SOUND_EVENT.getValue(Identifier.fromNamespaceAndPath(ThermalShockReforged.MOD_ID, "laser_fires"));
        server.playSound(null, wielder.blockPosition(), sound, SoundSource.PLAYERS, 1, 1);
        return false;
    }

    @Override public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltipAdder, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltipAdder, flag);
        tooltipAdder.accept(Component.translatable(getDescriptionId() + ".description_0"));
        tooltipAdder.accept(Component.translatable(getDescriptionId() + ".description_1"));
    }
}
