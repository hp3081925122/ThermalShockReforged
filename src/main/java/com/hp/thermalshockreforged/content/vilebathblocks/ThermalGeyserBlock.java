package com.hp.thermalshockreforged.content.vilebathblocks;
import com.hp.thermalshockreforged.backport.LegacyMaterial;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.*;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MaterialColor;

final class ThermalGeyserBlock extends Block implements EntityBlock {
    ThermalGeyserBlock() { super(Properties.of(LegacyMaterial.of(NoteBlockInstrument.BASEDRUM, PushReaction.NORMAL, false, false, false, false, false)).color(MaterialColor.COLOR_GRAY).sound(SoundType.NETHERRACK).strength(1, 5).requiresCorrectToolForDrops()); }
    @Override public int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) { return 15; }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new ThermalGeyserBlockEntity(pos, state); }
    @Override public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) { level.addParticle(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, pos.getX() + .5, pos.getY() + 1, pos.getZ() + .5, 0, .1, 0); }
    @Override public MenuProvider getMenuProvider(BlockState state, Level level, BlockPos pos) { return level.getBlockEntity(pos) instanceof ThermalGeyserBlockEntity geyser ? geyser : null; }
    @Override public boolean triggerEvent(BlockState state, Level level, BlockPos pos, int id, int parameter) { super.triggerEvent(state, level, pos, id, parameter); return level.getBlockEntity(pos) instanceof ThermalGeyserBlockEntity geyser && geyser.triggerEvent(id, parameter); }
    @Override public void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moving) {
        if (!state.is(replacement.getBlock())) {
            if (!level.isClientSide && level.getBlockEntity(pos) instanceof ThermalGeyserBlockEntity geyser) { Containers.dropContents(level, pos, geyser); level.updateNeighbourForOutputSignal(pos, this); }
            super.onRemove(state, level, pos, replacement, moving);
        }
    }
    @Override public boolean hasAnalogOutputSignal(BlockState state) { return true; }
    @Override public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) { return level.getBlockEntity(pos) instanceof ThermalGeyserBlockEntity geyser ? AbstractContainerMenu.getRedstoneSignalFromContainer(geyser) : 0; }
}
