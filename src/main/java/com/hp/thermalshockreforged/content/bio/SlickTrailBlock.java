package com.hp.thermalshockreforged.content.bio;
import com.hp.thermalshockreforged.backport.LegacyMaterial;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.*;

final class SlickTrailBlock extends FallingBlock {
    private static final VoxelShape SHAPE = box(0, 0, 0, 16, 1, 16);
    SlickTrailBlock() {
        this(Properties.of(LegacyMaterial.of(NoteBlockInstrument.HARP, PushReaction.NORMAL, false, false, false, false, false)).sound(SoundType.SLIME_BLOCK).strength(0.45F, 0).speedFactor(1.1F).jumpFactor(0.6F)
                .noOcclusion().isRedstoneConductor((state, level, pos) -> false));
    }
    private SlickTrailBlock(Properties properties) { super(properties); }

    @Override public boolean skipRendering(BlockState state, BlockState next, Direction direction) { return next.is(this) || super.skipRendering(state, next, direction); }
    @Override public boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) { return true; }
    @Override public int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) { return 0; }
    @Override public VoxelShape getVisualShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) { return Shapes.empty(); }
    @Override public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) { return SHAPE; }
}
