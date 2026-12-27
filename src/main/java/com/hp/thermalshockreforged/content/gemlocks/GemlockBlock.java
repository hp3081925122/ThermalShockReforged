package com.hp.thermalshockreforged.content.gemlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.Level;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import com.hp.thermalshockreforged.backport.LegacyMaterial;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.items.ItemHandlerHelper;

public final class GemlockBlock extends Block {
    public static final IntegerProperty BLOCKSTATE = IntegerProperty.create("blockstate", 0, 1);
    public final GemlockKind kind;
    public GemlockBlock(GemlockKind kind) {
        super(Properties.of(LegacyMaterial.of(NoteBlockInstrument.HARP, PushReaction.NORMAL, false, false, false, false, false)).color(kind.mapColor).sound(SoundType.STONE).strength(2, 30).requiresCorrectToolForDrops().lightLevel(state -> state.getValue(BLOCKSTATE) == 1 ? 15 : 0));
        this.kind = kind;
        registerDefaultState(defaultBlockState().setValue(BLOCKSTATE, 0));
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(BLOCKSTATE); }
    @Override public int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) { return 15; }
    @Override public boolean isSignalSource(BlockState state) { return true; }
    @Override public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) { return state.getValue(BLOCKSTATE) == 1 ? 15 : 0; }
    @Override public boolean canConnectRedstone(BlockState state, BlockGetter level, BlockPos pos, Direction side) { return true; }
    private InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level instanceof ServerLevel server) toggle(server, pos, player);
        return InteractionResult.SUCCESS;
    }
    private InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel server) toggle(server, pos, player);
        return InteractionResult.SUCCESS;
    }
    private void toggle(ServerLevel level, BlockPos pos, Player player) {
        var current = level.getBlockState(pos);
        if (!current.is(this)) return;
        boolean activating = current.getValue(BLOCKSTATE) == 0;
        var held = player.getMainHandItem();
        var key = kind == GemlockKind.RUBY && level.dimension().equals(com.hp.thermalshockreforged.content.atlas.AtlasContent.PALACE)
                ? net.minecraft.core.Registry.ITEM.get(com.hp.thermalshockreforged.content.winter.WinterContent.id("special_ruby"))
                : kind.item();
        if (activating && (held.isEmpty() || !held.is(key))) return;
        boolean creative = player.getAbilities().instabuild;
        var payment = activating && !creative ? held.split(1) : ItemStack.EMPTY;
        if (!level.setBlock(pos, current.setValue(BLOCKSTATE, activating ? 1 : 0), 3)) {
            if (activating && !payment.isEmpty()) ItemHandlerHelper.giveItemToPlayer(player, payment);
            ThermalShockReforged.LOGGER.debug("Gemlock state transition rejected: kind={}, position={}, player={}", kind, pos, player.getUUID());
            return;
        }
        var gem = new ItemStack(key);
        if (!activating && (!creative || !player.getInventory().contains(gem))) ItemHandlerHelper.giveItemToPlayer(player, gem);
        player.getInventory().setChanged();
        level.playSound(null, pos, activating ? SoundEvents.EXPERIENCE_ORB_PICKUP : SoundEvents.GLASS_BREAK, SoundSource.NEUTRAL, 1, 1);
        ThermalShockReforged.LOGGER.debug("Gemlock state changed: kind={}, active={}, position={}, player={}", kind, activating, pos, player.getUUID());
    }

    @Override public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        InteractionResult result = useItemOn(player.getItemInHand(hand), state, level, pos, player, hand, hit);
        if (result != InteractionResult.PASS) return result;
        return hand == InteractionHand.MAIN_HAND ? useWithoutItem(state, level, pos, player, hit) : InteractionResult.PASS;
    }
}
