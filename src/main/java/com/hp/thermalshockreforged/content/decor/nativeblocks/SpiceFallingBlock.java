package com.hp.thermalshockreforged.content.decor.nativeblocks;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;

final class SpiceFallingBlock extends FallingBlock {

    SpiceFallingBlock(Properties properties) {
        super(properties);
    }



    @Override
    public int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) {
        return 15;
    }
}
