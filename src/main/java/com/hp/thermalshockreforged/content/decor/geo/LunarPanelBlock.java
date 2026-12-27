package com.hp.thermalshockreforged.content.decor.geo;

import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class LunarPanelBlock extends GeoDecorBlock {
    public LunarPanelBlock() { super(GeoDecorKind.LUNAR_PANEL); }
    @Override public void onPlace(BlockState state, Level level, BlockPos pos, BlockState previous, boolean moving) {
        super.onPlace(state, level, pos, previous, moving);
        level.scheduleTick(pos, this, 1);
    }
    @Override public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        BlockPos below = pos.below();
        if (level.hasChunkAt(below) && level.getBlockEntity(below) != null) {
            int amount = 150;
            if (level.isDay()) {
                var unsided = level.getBlockEntity(below).getCapability(net.minecraftforge.common.capabilities.ForgeCapabilities.ENERGY, null).orElse(null);
                if (unsided != null && unsided.canReceive()) amount = 5;
            }
            var receiver = level.getBlockEntity(below).getCapability(net.minecraftforge.common.capabilities.ForgeCapabilities.ENERGY, Direction.UP).orElse(null);
            if (receiver != null) receiver.receiveEnergy(amount, false);
        }
        level.scheduleTick(pos, this, 1);
    }
}
