package com.hp.thermalshockreforged.content.labworldgen;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.core.Registry;
import net.minecraft.world.entity.*;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.*;

public final class LabWorldgenContent {
    private static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.BLOCKS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<DissolverGemlockBlock> DISSOLVER_GEMLOCK = BLOCKS.register("dissolver_gemlock", DissolverGemlockBlock::new);
    public static final RegistryObject<EntityType<DissolverCycleEntity>> DISSOLVER_CYCLE = TYPES.register("dissolver_cycle", () -> EntityType.Builder.of(DissolverCycleEntity::new, MobCategory.MISC).noSummon().fireImmune().sized(.01F, .01F).clientTrackingRange(0).updateInterval(20).build(ThermalShockReforged.MOD_ID + ":dissolver_cycle"));
    static { ITEMS.register(DISSOLVER_GEMLOCK.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(DISSOLVER_GEMLOCK.get(), new net.minecraft.world.item.Item.Properties())); }
    private LabWorldgenContent() { }
    public static void register(IEventBus bus) { BLOCKS.register(bus); ITEMS.register(bus); TYPES.register(bus); }
}
