package com.hp.thermalshockreforged.content.reactor;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.core.particles.*;
import net.minecraft.core.Registry;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.*;

public final class ReactorContent {
    private static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.BLOCKS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registry.BLOCK_ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registry.PARTICLE_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<StratusReactorCoreBlock> CORE = BLOCKS.register("stratus_reactor_core", StratusReactorCoreBlock::new);
    public static final RegistryObject<BlockEntityType<ReactorCoreBlockEntity>> CORE_ENTITY = BLOCK_ENTITIES.register("stratus_reactor_core", () -> BlockEntityType.Builder.of(ReactorCoreBlockEntity::new, CORE.get()).build(null));
    public static final RegistryObject<EntityType<ReactorSequenceEntity>> SEQUENCE = ENTITIES.register("stratus_reactor_sequence", () -> EntityType.Builder.of(ReactorSequenceEntity::new, MobCategory.MISC).noSummon().fireImmune().sized(.01F, .01F).clientTrackingRange(0).updateInterval(20).build(ThermalShockReforged.MOD_ID + ":stratus_reactor_sequence"));
    public static final RegistryObject<SimpleParticleType> SHOCKWAVE = PARTICLES.register("reactor_shockwave", () -> new SimpleParticleType(false));
    static { ITEMS.register(CORE.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(CORE.get(), new net.minecraft.world.item.Item.Properties())); }
    private ReactorContent() { }
    public static void register(IEventBus bus) { BLOCKS.register(bus); ITEMS.register(bus); BLOCK_ENTITIES.register(bus); ENTITIES.register(bus); PARTICLES.register(bus); }
}
