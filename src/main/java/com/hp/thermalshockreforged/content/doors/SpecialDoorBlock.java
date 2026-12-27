package com.hp.thermalshockreforged.content.doors;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.Level;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;

import com.hp.thermalshockreforged.content.MaterialContent;
import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import com.hp.thermalshockreforged.content.decor.nativeblocks.NativeDecorContent;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.level.material.*;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;

public class SpecialDoorBlock extends Block implements EntityBlock {
    public static final IntegerProperty BLOCKSTATE = IntegerProperty.create("blockstate", 0, 1);
    public static final IntegerProperty ANIMATION = IntegerProperty.create("animation", 0, 1);
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public final DoorKind kind;

    SpecialDoorBlock(DoorKind kind) {
        super(kind.properties());
        this.kind = kind;
        registerDefaultState(defaultBlockState().setValue(BLOCKSTATE, 0).setValue(ANIMATION, 0).setValue(FACING, Direction.NORTH));
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(BLOCKSTATE, ANIMATION, FACING); }
    @Override public RenderShape getRenderShape(BlockState state) { return RenderShape.ENTITYBLOCK_ANIMATED; }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new SpecialDoorBlockEntity(kind, pos, state); }
    @Override public int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) { return 0; }
    @Override public boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) { return true; }
    @Override public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return kind == DoorKind.MAW ? kind.cellShape(state.getValue(FACING), state.getValue(BLOCKSTATE) == 1, BlockPos.ZERO) : kind.shape(state.getValue(FACING), state.getValue(BLOCKSTATE) == 1);
    }
    @Override public BlockState getStateForPlacement(BlockPlaceContext context) { return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite()); }
    @Override public void onPlace(BlockState state, Level level, BlockPos pos, BlockState previous, boolean moving) {
        super.onPlace(state, level, pos, previous, moving);
        if (kind == DoorKind.MAW && !level.isClientSide && !previous.is(this)) {
            for (BlockPos offset : MawDoorPartBlock.offsets(state.getValue(FACING))) {
                if (offset.equals(BlockPos.ZERO)) continue;
                BlockPos part = pos.offset(offset);
                if (!level.getBlockState(part).getMaterial().isReplaceable()) {
                    level.destroyBlock(pos, true);
                    return;
                }
            }
            for (BlockPos offset : MawDoorPartBlock.offsets(state.getValue(FACING))) {
                if (!offset.equals(BlockPos.ZERO)) level.setBlock(pos.offset(offset), SpecialDoorsContent.mawPart().state(offset), 3);
            }
        }
    }
    @Override public BlockState rotate(BlockState state, Rotation rotation) { return state.setValue(FACING, rotation.rotate(state.getValue(FACING))); }
    @Override public BlockState mirror(BlockState state, Mirror mirror) { return state.rotate(mirror.getRotation(state.getValue(FACING))); }
    @Override public MenuProvider getMenuProvider(BlockState state, Level level, BlockPos pos) { return level.getBlockEntity(pos) instanceof SpecialDoorBlockEntity entity ? entity : null; }
    @Override public boolean triggerEvent(BlockState state, Level level, BlockPos pos, int id, int param) {
        super.triggerEvent(state, level, pos, id, param);
        return level.getBlockEntity(pos) instanceof SpecialDoorBlockEntity entity && entity.triggerEvent(id, param);
    }
    @Override public void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moving) {
        if (!state.is(replacement.getBlock())) {
            if (kind == DoorKind.MAW && !level.isClientSide) {
                MawDoorPartBlock.clean(() -> {
                    for (BlockPos offset : MawDoorPartBlock.offsets(state.getValue(FACING))) {
                        if (offset.equals(BlockPos.ZERO)) continue;
                        BlockPos part = pos.offset(offset);
                        if (level.getBlockState(part).is(SpecialDoorsContent.mawPart())) level.setBlock(part, Blocks.AIR.defaultBlockState(), 3);
                    }
                });
            }
            if (!level.isClientSide && level.getBlockEntity(pos) instanceof SpecialDoorBlockEntity entity) {
                Containers.dropContents(level, pos, entity);
                level.updateNeighbourForOutputSignal(pos, this);
            }
            super.onRemove(state, level, pos, replacement, moving);
        }
    }

    private void unlockMaw(BlockState state, Level level, BlockPos pos, Player player) {
        if (!(level instanceof ServerLevel) || state.getValue(BLOCKSTATE) != 0) return;
        var keys = player.getMainHandItem();
        boolean creative = player.getAbilities().instabuild;
        if (keys.is(MaterialContent.items().get("herald_key").get()) && (keys.getCount() >= 3 || creative)) {
            BlockState current = level.getBlockState(pos);
            if (!current.is(this) || current.getValue(BLOCKSTATE) != 0) return;
            if (!level.setBlock(pos, current.setValue(BLOCKSTATE, 1).setValue(ANIMATION, 1), 3)) return;
            if (!creative) keys.shrink(3);
            level.playSound(null, pos, SoundEvents.BEACON_POWER_SELECT, SoundSource.NEUTRAL, 1, 1);
            level.playSound(null, pos, SoundEvents.MINECART_RIDING, SoundSource.NEUTRAL, 1, 1);
        } else {
            level.playSound(null, pos, SoundEvents.NOTE_BLOCK_BASS, SoundSource.NEUTRAL, 1, 1);
            player.displayClientMessage(Component.translatable("message.thermal_shock_reforged.door.herald_keys"), true);
        }
    }
    private InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (kind != DoorKind.MAW) return super.use(state, level, pos, player, hand, hit);
        unlockMaw(state, level, pos, player);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
    @Override public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        InteractionResult result = useItemOn(player.getItemInHand(hand), state, level, pos, player, hand, hit);
        if (result != InteractionResult.PASS) return result;
        return hand == InteractionHand.MAIN_HAND ? useWithoutItem(state, level, pos, player, hit) : InteractionResult.PASS;
    }

    private InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (kind != DoorKind.MAW) return super.use(state, level, pos, player, net.minecraft.world.InteractionHand.MAIN_HAND, hit);
        unlockMaw(state, level, pos, player);
        return InteractionResult.sidedSuccess(level.isClientSide);
}

    public static final class Bunker extends SpecialDoorBlock implements SimpleWaterloggedBlock {
        public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
        Bunker() { super(DoorKind.BUNKER); registerDefaultState(defaultBlockState().setValue(WATERLOGGED, false)); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { super.createBlockStateDefinition(builder); builder.add(WATERLOGGED); }
        @Override public BlockState getStateForPlacement(BlockPlaceContext context) { return super.getStateForPlacement(context).setValue(WATERLOGGED, context.getLevel().getFluidState(context.getClickedPos()).getType() == Fluids.WATER); }
        @Override public FluidState getFluidState(BlockState state) { return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state); }
        @Override public boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) { return state.getFluidState().isEmpty(); }
        @Override public BlockState updateShape(BlockState state, Direction side, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
            if (state.getValue(WATERLOGGED)) level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
            return super.updateShape(state, side, neighbor, level, pos, neighborPos);
        }
        @Override public boolean canConnectRedstone(BlockState state, BlockGetter level, BlockPos pos, Direction side) { return true; }
        @Override public void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor, BlockPos fromPos, boolean moving) {
            super.neighborChanged(state, level, pos, neighbor, fromPos, moving);
            if (!(level instanceof ServerLevel) || state.getValue(BLOCKSTATE) != 0 || level.getBestNeighborSignal(pos) <= 0) return;
            BlockState current = level.getBlockState(pos);
            if (!current.is(this) || current.getValue(BLOCKSTATE) != 0) return;
            if (!level.setBlock(pos, current.setValue(BLOCKSTATE, 1).setValue(ANIMATION, 1), 3)) return;
            level.playSound(null, pos, Registry.SOUND_EVENT.get(new ResourceLocation(ThermalShockReforged.MOD_ID, "bunker_door")), SoundSource.NEUTRAL, 1, 1);
            BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
            for (int y = -4; y <= 4; y++) for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) {
                cursor.set(pos.getX() + x, pos.getY() + y, pos.getZ() + z);
                if (level.getBlockState(cursor).is(NativeDecorContent.LIGHT_BLOCKING_BARRIER.get())) level.setBlock(cursor, Blocks.AIR.defaultBlockState(), 3);
            }
        }
    }
}
