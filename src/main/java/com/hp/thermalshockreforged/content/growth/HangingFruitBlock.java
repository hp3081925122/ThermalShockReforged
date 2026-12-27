package com.hp.thermalshockreforged.content.growth;
import com.hp.thermalshockreforged.backport.LegacyMaterial;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.*;
import net.minecraft.world.phys.shapes.*;

public final class HangingFruitBlock extends Block {
    private final boolean lunar;
    public HangingFruitBlock(boolean lunar) { super(properties(lunar)); this.lunar = lunar; }
    private static Properties properties(boolean lunar) {
        var properties = Properties.of(LegacyMaterial.of(NoteBlockInstrument.BASEDRUM, PushReaction.NORMAL, false, false, true, false, false)).color(lunar ? MaterialColor.COLOR_LIGHT_BLUE : MaterialColor.COLOR_ORANGE).sound(SoundType.FUNGUS).strength(.2f, 0).noCollission().noOcclusion().isRedstoneConductor((s,l,p)->false);
        return lunar ? properties.lightLevel(s->7).hasPostProcess((s,l,p)->true).emissiveRendering((s,l,p)->true) : properties;
    }
    @Override public int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) { return 0; }
    @Override public boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) { return true; }
    @Override public VoxelShape getVisualShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) { return Shapes.empty(); }
    @Override public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) { return box(5, lunar ? 11 : 0, 5, 11, 16, 11); }
    private void checkAbove(Level level, BlockPos pos) {
        if (level.isClientSide || !level.getBlockState(pos.above()).is(Blocks.AIR)) return;
        var state = level.getBlockState(pos);
        if (state.is(this) && level.destroyBlock(pos, false) && !level.getBlockState(pos).is(this)) dropResources(state, level, pos, null);
    }
    @Override public void onPlace(BlockState state, Level level, BlockPos pos, BlockState previous, boolean moving) { super.onPlace(state, level, pos, previous, moving); checkAbove(level, pos); }
    @Override public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos from, boolean moving) { super.neighborChanged(state, level, pos, block, from, moving); checkAbove(level, pos); }
}
