package com.hp.thermalshockreforged.content.dependencies;
import com.hp.thermalshockreforged.backport.LegacyMaterial;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;

import com.hp.thermalshockreforged.ThermalShockReforged;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.level.material.MaterialColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.*;

public final class DependencyBlocks {
    private static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.BLOCKS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<Block> PURE_MUCK = BLOCKS.register("pure_muck", Muck::new);
    public static final RegistryObject<Block> COBALT_BLOCK = BLOCKS.register("cobalt_block", Cobalt::new);
    static { ITEMS.register(PURE_MUCK.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(PURE_MUCK.get(), new net.minecraft.world.item.Item.Properties())); ITEMS.register(COBALT_BLOCK.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(COBALT_BLOCK.get(), new net.minecraft.world.item.Item.Properties())); }

    private DependencyBlocks() { }
    public static void register(IEventBus bus) { BLOCKS.register(bus); ITEMS.register(bus); }

    private static final class Muck extends Block {
        private Muck() { super(Properties.of(LegacyMaterial.of(NoteBlockInstrument.HARP, PushReaction.NORMAL, false, false, false, false, false)).color(MaterialColor.COLOR_GRAY).sound(SoundType.MUD).strength(0.8F, 4).speedFactor(0.6F).jumpFactor(0.7F)); }
        @Override public int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) { return 15; }
        @Override
        public void appendHoverText(ItemStack stack, net.minecraft.world.level.BlockGetter context, List<Component> lines, TooltipFlag flag) {
            super.appendHoverText(stack, context, lines, flag);
            lines.add(Component.translatable("block.thermal_shock_reforged.pure_muck.description_0"));
        }
    }

    private static final class Cobalt extends Block {
        private static final IntegerProperty BLOCKSTATE = IntegerProperty.create("blockstate", 0, 2);
        private Cobalt() {
            super(Properties.of(LegacyMaterial.of(NoteBlockInstrument.BASEDRUM, PushReaction.NORMAL, false, false, false, false, false)).color(MaterialColor.COLOR_BLUE).sound(SoundType.ANCIENT_DEBRIS)
                    .strength(1, 8.001806F).requiresCorrectToolForDrops().lightLevel(state -> switch (state.getValue(BLOCKSTATE)) { case 1 -> 5; case 2 -> 15; default -> 0; }));
            registerDefaultState(stateDefinition.any().setValue(BLOCKSTATE, 0));
        }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(BLOCKSTATE); }
        @Override public int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) { return 15; }
    }
}
