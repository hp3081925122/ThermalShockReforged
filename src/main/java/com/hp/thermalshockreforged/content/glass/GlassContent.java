package com.hp.thermalshockreforged.content.glass;
import com.hp.thermalshockreforged.backport.LegacyMaterial;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.MaterialColor;
import net.minecraft.world.phys.shapes.*;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.*;

public final class GlassContent {
    private static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.BLOCKS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<Block> GHOSTGLASS_BLOCK = BLOCKS.register("ghostglass_block", () -> new DirectionalGlassBlock(MaterialColor.COLOR_LIGHT_BLUE));
    public static final RegistryObject<Block> LITEPRISM_WINDOW = BLOCKS.register("liteprism_window", () -> new DirectionalGlassBlock(MaterialColor.COLOR_CYAN));

    static {
        ITEMS.register(GHOSTGLASS_BLOCK.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(GHOSTGLASS_BLOCK.get(), new net.minecraft.world.item.Item.Properties()));
        ITEMS.register(LITEPRISM_WINDOW.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(LITEPRISM_WINDOW.get(), new net.minecraft.world.item.Item.Properties()));
    }

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
    }

    private static final class DirectionalGlassBlock extends Block {
        private static final DirectionProperty FACING = DirectionalBlock.FACING;

        private DirectionalGlassBlock(MaterialColor color) {
            super(Properties.of(LegacyMaterial.of(NoteBlockInstrument.HAT, PushReaction.NORMAL, false, false, false, false, false)).color(color).sound(SoundType.GLASS).strength(0.5F, 0)
                    .lightLevel(state -> 2).requiresCorrectToolForDrops().noOcclusion().hasPostProcess((s, l, p) -> true)
                    .emissiveRendering((s, l, p) -> true).isRedstoneConductor((s, l, p) -> false));
            registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
        }

        @Override public boolean shouldDisplayFluidOverlay(BlockState state, BlockAndTintGetter level, BlockPos pos, FluidState fluid) { return true; }
        @Override public boolean skipRendering(BlockState state, BlockState adjacent, Direction side) { return adjacent.is(this) || super.skipRendering(state, adjacent, side); }
        @Override public int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) { return 15; }
        @Override public VoxelShape getVisualShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) { return Shapes.empty(); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(FACING); }
        @Override public BlockState getStateForPlacement(BlockPlaceContext context) { return defaultBlockState().setValue(FACING, context.getNearestLookingDirection().getOpposite()); }
        @Override public BlockState rotate(BlockState state, Rotation rotation) { return state.setValue(FACING, rotation.rotate(state.getValue(FACING))); }
        @Override public BlockState mirror(BlockState state, Mirror mirror) { return state.rotate(mirror.getRotation(state.getValue(FACING))); }
    }
}
