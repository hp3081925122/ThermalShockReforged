package com.hp.thermalshockreforged.content.trial;

import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.phys.BlockHitResult;

public final class TrialCageBlock extends BaseEntityBlock {
    public enum Phase implements StringRepresentable {
        INACTIVE(0, 0), WAITING_FOR_PLAYERS(4, 200), ACTIVE(8, 1000),
        WAITING_FOR_REWARD_EJECTION(8, 0), EJECTING_REWARD(8, 0), COOLDOWN(0, 0);

        final int light;
        final int spin;
        Phase(int light, int spin) { this.light = light; this.spin = spin; }
        @Override public String getSerializedName() { return name().toLowerCase(Locale.ROOT); }
    }

    public static final EnumProperty<Phase> PHASE = EnumProperty.create("trial_spawner_state", Phase.class);
    public static final BooleanProperty OMINOUS = BooleanProperty.create("ominous");

    TrialCageBlock() {
        super(Properties.of(Material.STONE).strength(50).sound(SoundType.METAL).noOcclusion().noLootTable()
                .isViewBlocking((s, l, p) -> false).lightLevel(s -> s.getValue(PHASE).light));
        registerDefaultState(defaultBlockState().setValue(PHASE, Phase.INACTIVE).setValue(OMINOUS, false));
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PHASE, OMINOUS);
    }

    @Override public RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }
    @Override public TrialCage newBlockEntity(BlockPos pos, BlockState state) { return new TrialCage(pos, state); }
    @Override public <T extends net.minecraft.world.level.block.entity.BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, TrialContent.TILE.get(), level.isClientSide ? TrialCage::clientTick : TrialCage::serverTick);
    }

    @Override public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        var stack = player.getItemInHand(hand);
        if (!(stack.getItem() instanceof SpawnEggItem egg) || !(level.getBlockEntity(pos) instanceof TrialCage cage)) return InteractionResult.PASS;
        if (!level.isClientSide) {
            cage.setMob(egg.getType(stack.getTag()));
            if (!player.getAbilities().instabuild) stack.shrink(1);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override public void appendHoverText(ItemStack stack, BlockGetter level, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, level, lines, flag);
        var tag = net.minecraft.world.item.BlockItem.getBlockEntityData(stack);
        var type = tag == null ? null : net.minecraft.world.entity.EntityType.by(tag.getCompound("spawn_data").getCompound("entity")).orElse(null);
        lines.add(type == null ? Component.translatable("block.thermal_shock_reforged.trial_spawner.hint").withStyle(ChatFormatting.GRAY)
                : type.getDescription().copy().withStyle(ChatFormatting.BLUE));
    }
}
