package com.hp.thermalshockreforged.content.plants;
import com.hp.thermalshockreforged.backport.LegacyMaterial;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;

import com.hp.thermalshockreforged.ThermalShockReforged;
import java.util.List;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MaterialColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public final class PlantContent {
    private static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.BLOCKS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<Block> ANGLER_BULB = BLOCKS.register("angler_bulb", () -> new GardenFlowerBlock(MobEffects.DIG_SPEED, properties().lightLevel(state -> 5)));
    public static final RegistryObject<Block> BELLFLOWER = BLOCKS.register("bellflower", () -> new GardenFlowerBlock(MobEffects.REGENERATION, properties()));
    public static final RegistryObject<Block> DULL_SHRUB = BLOCKS.register("dull_shrub", () -> new GardenFlowerBlock.StickClone(properties(true)));
    public static final RegistryObject<Block> LOQUE_FERN = BLOCKS.register("loque_fern", () -> new GardenFlowerBlock(MobEffects.LUCK, properties()));
    public static final RegistryObject<Block> LUNEI = BLOCKS.register("lunei", () -> new GardenFlowerBlock(MobEffects.REGENERATION, properties().hasPostProcess((state, level, pos) -> true).emissiveRendering((state, level, pos) -> true)));
    public static final RegistryObject<Block> PIXIETILL = BLOCKS.register("pixietill", () -> new GardenFlowerBlock(MobEffects.REGENERATION, properties().hasPostProcess((state, level, pos) -> true).emissiveRendering((state, level, pos) -> true)));
    public static final RegistryObject<Block> POLEMONIUM = BLOCKS.register("polemonium", () -> new GardenFlowerBlock(MobEffects.REGENERATION, properties()));
    public static final RegistryObject<Block> PURIFIED_LOQUE_GRASS = BLOCKS.register("purified_loque_grass", () -> new GardenFlowerBlock(MobEffects.FIRE_RESISTANCE, properties(true)));
    public static final RegistryObject<Block> TOPHAZ = BLOCKS.register("tophaz", () -> new GardenFlowerBlock(MobEffects.REGENERATION, properties().hasPostProcess((state, level, pos) -> true).emissiveRendering((state, level, pos) -> true)));
    public static final RegistryObject<Block> TWILIT_SHRUB = BLOCKS.register("twilit_shrub", () -> new GardenFlowerBlock.Waterlogged(properties()));
    public static final RegistryObject<Block> VERMILLION_FERN = BLOCKS.register("vermillion_fern", () -> new GardenFlowerBlock(MobEffects.LUCK, properties()));

    static {
        for (var block : List.of(ANGLER_BULB, BELLFLOWER, DULL_SHRUB, LOQUE_FERN, LUNEI, PIXIETILL, POLEMONIUM, PURIFIED_LOQUE_GRASS, TOPHAZ, TWILIT_SHRUB, VERMILLION_FERN)) ITEMS.register(block.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(block.get(), new net.minecraft.world.item.Item.Properties()));
    }

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
    }

    private static BlockBehaviour.Properties properties() { return properties(false); }
    private static BlockBehaviour.Properties properties(boolean replaceable) {
        return BlockBehaviour.Properties.of(LegacyMaterial.of(NoteBlockInstrument.HARP, PushReaction.DESTROY, false, replaceable, true, false, false)).color(MaterialColor.PLANT).sound(SoundType.GRASS).instabreak().noCollission()
                .offsetType(BlockBehaviour.OffsetType.XZ);
    }
}
