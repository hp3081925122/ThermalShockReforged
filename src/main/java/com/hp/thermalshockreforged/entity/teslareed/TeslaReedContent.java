package com.hp.thermalshockreforged.entity.teslareed;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.combat.AttackAttemptEvent;
import net.minecraft.core.Registry;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.registries.*;

public final class TeslaReedContent {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.BLOCKS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<EntityType<TeslaReedEntity>> TESLA_REED = TYPES.register("tesla_reed", () -> EntityType.Builder.of(TeslaReedEntity::new, MobCategory.MONSTER).sized(.7F, .7F).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build(ThermalShockReforged.MOD_ID + ":tesla_reed"));
    public static final RegistryObject<EntityType<TeslaPulseEntity>> PULSE = TYPES.register("tesla_pulse_task", () -> EntityType.Builder.<TeslaPulseEntity>of(TeslaPulseEntity::new, MobCategory.MISC).noSummon().sized(.01F, .01F).clientTrackingRange(0).updateInterval(20).build(ThermalShockReforged.MOD_ID + ":tesla_pulse_task"));
    public static final RegistryObject<Block> SEED = BLOCKS.register("tesla_reed_seed", TeslaReedSeedBlock::new);
    static { ITEMS.register("tesla_reed_seed", () -> new BlockItem(SEED.get(), new Item.Properties())); }
    public static void register(IEventBus bus) { TYPES.register(bus); BLOCKS.register(bus); ITEMS.register(bus); bus.addListener(TeslaReedContent::attributes); MinecraftForge.EVENT_BUS.addListener(TeslaReedContent::attack); }
    private static void attributes(EntityAttributeCreationEvent event) { event.put(TESLA_REED.get(), TeslaReedEntity.attributes().build()); }
    private static void attack(AttackAttemptEvent event) { if (event.getSource().getEntity() instanceof TeslaReedEntity caster) { event.setCanceled(true); caster.beginAttack(event.getEntity()); } }
    private TeslaReedContent() { }
}
