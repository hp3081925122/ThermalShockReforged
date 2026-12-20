package com.hp.thermalshockreforged.content.bio;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.*;

final class SlickTrailBlock extends FallingBlock {
    private static final MapCodec<SlickTrailBlock> CODEC = simpleCodec(SlickTrailBlock::new);
    private static final VoxelShape SHAPE = box(0, 0, 0, 16, 1, 16);
    SlickTrailBlock() {
        this(com.hp.thermalshockreforged.ModRegistration.block().sound(SoundType.SLIME_BLOCK).strength(0.45F, 0).speedFactor(1.1F).jumpFactor(0.6F)
                .noOcclusion().isRedstoneConductor((state, level, pos) -> false));
    }
    private SlickTrailBlock(Properties properties) { super(properties); }
    @Override public int getDustColor(BlockState state, BlockGetter level, BlockPos pos) { return -16777216; }
    @Override protected MapCodec<? extends FallingBlock> codec() { return CODEC; }
    @Override protected boolean skipRendering(BlockState state, BlockState next, Direction direction) { return next.is(this) || super.skipRendering(state, next, direction); }
    @Override protected boolean propagatesSkylightDown(BlockState state) { return true; }
    @Override protected int getLightDampening(BlockState state) { return 0; }
    @Override protected VoxelShape getVisualShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) { return Shapes.empty(); }
    @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) { return SHAPE; }
}
