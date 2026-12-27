package com.hp.thermalshockreforged.content.glass.variants;
import com.hp.thermalshockreforged.backport.LegacyMaterial;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;

import com.hp.thermalshockreforged.ThermalShockReforged;
import java.util.List;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MaterialColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public final class GlassVariantsContent {
    private static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.BLOCKS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<Block> SHALE_GHOSTGLASS = BLOCKS.register("shale_ghostglass", () -> new FacedGlassBlock(faced(MaterialColor.STONE)));
    public static final RegistryObject<Block> MANTLE_GHOSTGLASS = BLOCKS.register("mantle_ghostglass", () -> new FacedGlassBlock(faced(MaterialColor.TERRACOTTA_GRAY)));
    public static final RegistryObject<Block> COBALT_GHOSTGLASS = BLOCKS.register("cobalt_ghostglass", () -> new FacedGlassBlock(faced(MaterialColor.COLOR_BLUE)));
    public static final RegistryObject<Block> SHALE_BRICK_GHOSTGLASS = BLOCKS.register("shale_brick_ghostglass", () -> new FacedGlassBlock(faced(MaterialColor.COLOR_GRAY)));
    public static final RegistryObject<Block> MANTLE_BRICK_GHOSTGLASS = BLOCKS.register("mantle_brick_ghostglass", () -> new FacedGlassBlock(faced(MaterialColor.TERRACOTTA_GRAY)));
    public static final RegistryObject<Block> COBALT_BLOCK_GHOSTGLASS = BLOCKS.register("cobalt_block_ghostglass", () -> new FacedGlassBlock(faced(MaterialColor.COLOR_BLUE)));
    public static final RegistryObject<Block> SEAGLASS = BLOCKS.register("seaglass", () -> new VariantGlassBlock(base(MaterialColor.COLOR_LIGHT_BLUE, com.hp.thermalshockreforged.backport.BackportSounds.SUSPICIOUS_GRAVEL, 0.6F, 0).friction(0.9F), 5));
    public static final RegistryObject<Block> MARINE_SEAGLASS_WINDOW = BLOCKS.register("marine_seaglass_window", () -> new SeaWindowBlock(base(MaterialColor.COLOR_CYAN, com.hp.thermalshockreforged.backport.BackportSounds.SUSPICIOUS_GRAVEL, 0.5F, 0).requiresCorrectToolForDrops()));
    public static final RegistryObject<Block> VIOLET_SEAGLASS_WINDOW = BLOCKS.register("violet_seaglass_window", () -> new SeaWindowBlock(base(MaterialColor.COLOR_PURPLE, com.hp.thermalshockreforged.backport.BackportSounds.SUSPICIOUS_GRAVEL, 0.5F, 0).requiresCorrectToolForDrops()));
    public static final RegistryObject<Block> SHALE_LITEPRISM = BLOCKS.register("shale_liteprism", () -> new FacedGlassBlock(faced(MaterialColor.STONE)));
    public static final RegistryObject<Block> SHALE_BRICKS_LITEPRISM = BLOCKS.register("shale_bricks_liteprism", () -> new FacedGlassBlock(faced(MaterialColor.COLOR_GRAY)));
    public static final RegistryObject<Block> MANTLE_LITEPRISM = BLOCKS.register("mantle_liteprism", () -> new FacedGlassBlock(faced(MaterialColor.TERRACOTTA_GRAY)));
    public static final RegistryObject<Block> MANTLE_BRICKS_LITEPRISM = BLOCKS.register("mantle_bricks_liteprism", () -> new FacedGlassBlock(faced(MaterialColor.TERRACOTTA_GRAY)));
    public static final RegistryObject<Block> COBALT_LITEPRISM = BLOCKS.register("cobalt_liteprism", () -> new FacedGlassBlock(faced(MaterialColor.COLOR_BLUE)));
    public static final RegistryObject<Block> COBALT_BLOCK_LITEPRISM = BLOCKS.register("cobalt_block_liteprism", () -> new FacedGlassBlock(faced(MaterialColor.COLOR_BLUE)));
    public static final RegistryObject<Block> GREENHOUSE_GLASS = BLOCKS.register("greenhouse_glass", () -> new GreenhouseGlassBlock(base(MaterialColor.COLOR_LIGHT_GRAY, SoundType.GLASS, 1, 10).requiresCorrectToolForDrops()));

    static {
        for (var block : List.of(SHALE_GHOSTGLASS, MANTLE_GHOSTGLASS, COBALT_GHOSTGLASS, SHALE_BRICK_GHOSTGLASS, MANTLE_BRICK_GHOSTGLASS, COBALT_BLOCK_GHOSTGLASS, SEAGLASS, MARINE_SEAGLASS_WINDOW, VIOLET_SEAGLASS_WINDOW, SHALE_LITEPRISM, SHALE_BRICKS_LITEPRISM, MANTLE_LITEPRISM, MANTLE_BRICKS_LITEPRISM, COBALT_LITEPRISM, COBALT_BLOCK_LITEPRISM, GREENHOUSE_GLASS)) ITEMS.register(block.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(block.get(), new net.minecraft.world.item.Item.Properties()));
    }

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
    }

    private static BlockBehaviour.Properties base(MaterialColor color, SoundType sound, float hardness, float resistance) {
        return BlockBehaviour.Properties.of(LegacyMaterial.of(NoteBlockInstrument.HARP, PushReaction.NORMAL, false, false, false, false, false)).color(color).sound(sound).strength(hardness, resistance).noOcclusion().isRedstoneConductor((state, level, pos) -> false);
    }

    private static BlockBehaviour.Properties faced(MaterialColor color) {
        return BlockBehaviour.Properties.of(LegacyMaterial.of(NoteBlockInstrument.HAT, PushReaction.NORMAL, false, false, false, false, false)).color(color).sound(SoundType.GLASS).strength(.5F, 0).noOcclusion().isRedstoneConductor((state, level, pos) -> false).requiresCorrectToolForDrops().hasPostProcess((state, level, pos) -> true).emissiveRendering((state, level, pos) -> true);
    }
}
