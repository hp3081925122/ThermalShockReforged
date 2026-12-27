package com.hp.thermalshockreforged.content.farming;
import com.hp.thermalshockreforged.backport.LegacyMaterial;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;

import net.minecraft.core.*;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MaterialColor;

public final class PlanterBlock extends Block {
    public PlanterBlock(boolean metal) {
        super(Properties.of(LegacyMaterial.of(NoteBlockInstrument.HARP, PushReaction.NORMAL, false, false, false, false, false)).color(metal ? MaterialColor.METAL : MaterialColor.WOOD).sound(metal ? SoundType.METAL : SoundType.WOOD).strength(1, 3.8f).requiresCorrectToolForDrops());
    }
    @Override public int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) { return 15; }
    @Override public boolean canSustainPlant(BlockState state, BlockGetter level, BlockPos pos, Direction face, net.minecraftforge.common.IPlantable plant) { return true; }
}
