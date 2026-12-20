package com.hp.thermalshockreforged.content.remainingutility;
import net.minecraft.world.item.component.TooltipDisplay;
import java.util.function.Consumer;

import com.hp.thermalshockreforged.content.MaterialContent;
import com.hp.thermalshockreforged.content.decor.nativeblocks.NativeDecorContent;
import com.hp.thermalshockreforged.content.terrain.TerrainContent;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class SnowMelterItem extends Item {
    private final boolean area;
    SnowMelterItem() { this(false); }
    public SnowMelterItem(boolean area) {
        super(com.hp.thermalshockreforged.ModRegistration.item().stacksTo(1));
        this.area = area;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltipAdder, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltipAdder, flag);
        tooltipAdder.accept(Component.translatable(getDescriptionId() + ".description_0"));
        tooltipAdder.accept(Component.translatable(getDescriptionId() + ".description_1"));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!(context.getPlayer() instanceof ServerPlayer player) || player.getCooldowns().isOnCooldown(getDefaultInstance())) return InteractionResult.SUCCESS;
        ServerLevel level = ((net.minecraft.server.level.ServerLevel) player.level());
        var pos = context.getClickedPos();
        player.getCooldowns().addCooldown(getDefaultInstance(), 5);
        var advancement = player.level().getServer().getAdvancements().get(RemainingUtilityContent.id("hpsm_get"));
        if (!area && advancement != null) {
            var progress = player.getAdvancements().getOrStartProgress(advancement);
            if (!progress.isDone()) for (String criterion : progress.getRemainingCriteria()) player.getAdvancements().award(advancement, criterion);
        }
        level.playSound(null, pos, SoundEvents.PLAYER_BREATH, SoundSource.NEUTRAL, area ? .5F : 1, area ? 3 : 2);
        double spread = area ? 1 : .25;
        level.sendParticles(ParticleTypes.POOF, pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5, 5, spread, 0, spread, 0);
        BlockState state = level.getBlockState(pos);
        Block replacement = null;
        if (state.is(MaterialContent.blocks().get("shale").get()) || state.is(TerrainContent.GRASSY_SHALE.get())) replacement = TerrainContent.SNOWY_SHALE.get();
        else if (state.is(TerrainContent.SNOWY_SHALE.get())) replacement = MaterialContent.blocks().get("shale").get();
        else if (state.is(MaterialContent.blocks().get("permafrost").get())) replacement = NativeDecorContent.SNOWY_PERMAFROST.get();
        else if (state.is(NativeDecorContent.SNOWY_PERMAFROST.get())) replacement = MaterialContent.blocks().get("permafrost").get();
        else if (state.is(Blocks.SNOW)) replacement = Blocks.AIR;
        if (replacement == null) return InteractionResult.SUCCESS;
        if (!area || state.is(Blocks.SNOW)) {
            level.setBlock(pos, replacement.withPropertiesOf(state), 3);
        } else {
            for (int y = -4; y <= 4; y++) for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) {
                if (x * x + y * y + z * z > 16) continue;
                var target = pos.offset(x, y, z);
                if (!level.hasChunkAt(target) || !level.isEmptyBlock(target.above())) continue;
                BlockState previous = level.getBlockState(target);
                if (previous.is(state.getBlock())) level.setBlock(target, replacement.withPropertiesOf(previous), 3);
            }
        }
        return InteractionResult.SUCCESS;
    }
}
