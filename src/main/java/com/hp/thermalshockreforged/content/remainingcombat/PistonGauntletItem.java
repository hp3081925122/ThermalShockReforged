package com.hp.thermalshockreforged.content.remainingcombat;

import com.hp.thermalshockreforged.content.status.StatusContent;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.*;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

public final class PistonGauntletItem extends AnimatedCombatItem {
    private final boolean corrial;
    public PistonGauntletItem() { this(false); }
    public PistonGauntletItem(boolean corrial) {
        super(new Properties().durability(corrial ? 130 : 50).rarity(Rarity.COMMON));
        this.corrial = corrial;
    }
    @Override public String modelName() { return "cobalt_fist"; }
    @Override public String textureName() { return corrial ? "corrial_gauntlet" : "cobalt_fist"; }
    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!player.getOffhandItem().is(this)) return InteractionResultHolder.pass(stack);
        if (player.getCooldowns().isOnCooldown(this)) return InteractionResultHolder.fail(stack);
        if (level instanceof ServerLevel server) {
            animate(player, stack);
            player.getCooldowns().addCooldown(this, corrial ? 40 : 60);
            var slot = hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
            stack.hurtAndBreak(1, server, (net.minecraft.world.entity.LivingEntity) null, broken -> player.onEquippedItemBroken(broken, slot));
            server.playSound(null, player.blockPosition(), net.minecraft.sounds.SoundEvents.PISTON_EXTEND, net.minecraft.sounds.SoundSource.NEUTRAL, .8F, 4);
            player.addEffect(new MobEffectInstance(StatusContent.PARRYING, 15, corrial ? 6 : 4));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
    @Override public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        lines.add(Component.translatable(getDescriptionId() + ".description_0"));
    }
}
