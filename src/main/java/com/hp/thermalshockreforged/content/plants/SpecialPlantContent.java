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
import net.minecraftforge.registries.*;

public final class SpecialPlantContent {
    private static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.BLOCKS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<Block> BOUNCEWEED = BLOCKS.register("bounceweed", () -> new BuffWeedBlock(MobEffects.JUMP, glowing()));
    public static final RegistryObject<Block> FLOATWEED = BLOCKS.register("floatweed", () -> new BuffWeedBlock(MobEffects.SLOW_FALLING, glowing()));
    public static final RegistryObject<Block> VERMILLION_ROOTS = BLOCKS.register("vermillion_roots", VermillionRootsBlock::new);
    public static final RegistryObject<Block> LOQUE_DANDELION = BLOCKS.register("loque_dandelion", () -> new DandelionBlock(false, properties()));
    public static final RegistryObject<Block> WINDBLOWN_LOQUE_DANDELION = BLOCKS.register("windblown_loque_dandelion", () -> new DandelionBlock(true, properties()));

    static {
        for (var block : List.of(BOUNCEWEED, FLOATWEED, VERMILLION_ROOTS, LOQUE_DANDELION, WINDBLOWN_LOQUE_DANDELION)) ITEMS.register(block.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(block.get(), new net.minecraft.world.item.Item.Properties()));
    }

    private SpecialPlantContent() { }

    public static void register(IEventBus bus) { BLOCKS.register(bus); ITEMS.register(bus); }

    private static BlockBehaviour.Properties properties() {
        return BlockBehaviour.Properties.of(LegacyMaterial.of(NoteBlockInstrument.HARP, PushReaction.DESTROY, false, false, true, false, false)).color(MaterialColor.PLANT).sound(SoundType.GRASS).instabreak().noCollission()
                .offsetType(BlockBehaviour.OffsetType.XZ);
    }

    private static BlockBehaviour.Properties glowing() {
        return properties().lightLevel(state -> 9).hasPostProcess((state, level, pos) -> true).emissiveRendering((state, level, pos) -> true);
    }
}
