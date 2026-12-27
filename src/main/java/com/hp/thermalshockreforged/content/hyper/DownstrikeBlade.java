package com.hp.thermalshockreforged.content.hyper;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.MaterialContent;
import java.util.List;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Block;

final class DownstrikeBlade extends SwordItem {
    private static final Tier TIER = new Tier() {
        @Override public int getUses() { return 300; }
        @Override public float getSpeed() { return 10; }
        @Override public float getAttackDamageBonus() { return 5; }
        @Override public int getEnchantmentValue() { return 8; }
        @Override public Ingredient getRepairIngredient() { return Ingredient.of(MaterialContent.items().get("stratus_alloy").get()); }
        @Override public int getLevel() { return 4; }
    };
    private final ResourceLocation strike;

    DownstrikeBlade(boolean thermal) {
        super(TIER, 3, -2.8F, new Properties());
        strike = new ResourceLocation(ThermalShockReforged.MOD_ID, thermal ? "red_downstrike_attack_entity" : "blue_downstrike_attack_entity");
    }

    @Override public boolean onEntitySwing(ItemStack stack, LivingEntity wielder) {
        InteractionHand hand = wielder.getMainHandItem() == stack ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        if (!(wielder.getLevel() instanceof ServerLevel server) || !wielder.isShiftKeyDown()
                || wielder instanceof Player player && player.getCooldowns().isOnCooldown(this)) return false;
        var origin = wielder.getEyePosition();
        var look = wielder.getLookAngle();
        var probe = server.clip(new ClipContext(origin, origin.add(look.scale(18)), ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, wielder));
        if (server.isEmptyBlock(probe.getBlockPos())) return false;
        var hit = server.clip(new ClipContext(origin, origin.add(look.scale(16)), ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, wielder));
        var type = Registry.ENTITY_TYPE.getOptional(strike).orElseThrow();
        var attack = type.spawn(server, null, null, null, hit.getBlockPos().above(), MobSpawnType.MOB_SUMMONED, false, false);
        if (attack == null) return false;
        attack.setYRot(server.random.nextFloat() * 360);
        if (wielder instanceof Player player) player.getCooldowns().addCooldown(this, 200);
        var sound = Registry.SOUND_EVENT.get(new ResourceLocation(ThermalShockReforged.MOD_ID, "laser_fires"));
        server.playSound(null, wielder.blockPosition(), sound, SoundSource.PLAYERS, 1, 1);
        return false;
    }

    @Override public void appendHoverText(ItemStack stack, net.minecraft.world.level.Level context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        lines.add(Component.translatable(getDescriptionId() + ".description_0"));
        lines.add(Component.translatable(getDescriptionId() + ".description_1"));
    }
}
