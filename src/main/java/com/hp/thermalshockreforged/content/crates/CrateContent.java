package com.hp.thermalshockreforged.content.crates;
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

public final class CrateContent {
    private static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.BLOCKS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<Block> FERRUM_CRATE = BLOCKS.register("ferrum_crate", () -> new CrateBlock(BlockBehaviour.Properties.of(LegacyMaterial.of(NoteBlockInstrument.HARP, PushReaction.NORMAL, false, false, false, false, false)).color(MaterialColor.COLOR_GRAY).sound(SoundType.LANTERN).strength(6, 10).requiresCorrectToolForDrops()));
    public static final RegistryObject<Block> CORRIAL_CRATE = BLOCKS.register("corrial_crate", () -> new CrateBlock(BlockBehaviour.Properties.of(LegacyMaterial.of(NoteBlockInstrument.HARP, PushReaction.NORMAL, false, false, false, false, false)).color(MaterialColor.TERRACOTTA_CYAN).sound(SoundType.LANTERN).strength(6, 10).requiresCorrectToolForDrops()));
    public static final RegistryObject<Block> FRIGID_CRATE = BLOCKS.register("frigid_crate", () -> new CrateBlock.Frigid(BlockBehaviour.Properties.of(LegacyMaterial.of(NoteBlockInstrument.HARP, PushReaction.NORMAL, false, false, false, false, false)).color(MaterialColor.CLAY).sound(SoundType.GLASS).strength(6, 10).requiresCorrectToolForDrops()));
    static { for (var block : List.of(FERRUM_CRATE, CORRIAL_CRATE, FRIGID_CRATE)) ITEMS.register(block.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(block.get(), new net.minecraft.world.item.Item.Properties())); }
    private CrateContent() { }
    public static void register(IEventBus bus) { BLOCKS.register(bus); ITEMS.register(bus); }
}
