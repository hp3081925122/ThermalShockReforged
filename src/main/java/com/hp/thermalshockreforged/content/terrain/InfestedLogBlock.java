package com.hp.thermalshockreforged.content.terrain;
import com.hp.thermalshockreforged.backport.LegacyMaterial;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;

import com.hp.thermalshockreforged.entity.infestation.InfestationEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.MaterialColor;

public final class InfestedLogBlock extends Block {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

    public InfestedLogBlock() {
        super(Properties.of(LegacyMaterial.of(NoteBlockInstrument.HARP, PushReaction.NORMAL, true, false, false, false, false)).color(MaterialColor.COLOR_RED).sound(SoundType.STEM)
                .strength(1.35F, 15.0F).requiresCorrectToolForDrops());
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos, Player player,
            boolean willHarvest, FluidState fluid) {
        boolean destroyed = super.onDestroyedByPlayer(state, level, pos, player, willHarvest, fluid);
        if (destroyed && level instanceof ServerLevel server) {
            double roll = server.random.nextDouble();
            int count = roll < 0.25 ? 3 : roll < 0.8125 ? 4 : 5;
            for (int index = 0; index < count; index++) {
                Entity louse = InfestationEntities.LOUSE.get().spawn(server, null, null, null, pos, MobSpawnType.MOB_SUMMONED, false, false);
                if (louse != null) {
                    louse.setYRot(server.random.nextFloat() * 360.0F);
                }
            }
        }
        return destroyed;
    }
}
