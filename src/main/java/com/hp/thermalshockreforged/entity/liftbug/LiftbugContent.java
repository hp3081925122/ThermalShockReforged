package com.hp.thermalshockreforged.entity.liftbug;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.core.Registry;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.event.entity.*;
import net.minecraftforge.registries.*;

public final class LiftbugContent {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.BLOCKS, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<LiftbugConstructorBlock> CONSTRUCTOR = BLOCKS.register("liftbug_constructor", LiftbugConstructorBlock::new);
    public static final RegistryObject<EntityType<LiftbugEntity>> LIFTBUG = TYPES.register("liftbug", () -> EntityType.Builder.of(LiftbugEntity::new, MobCategory.MONSTER).sized(3F, .35F).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build(ThermalShockReforged.MOD_ID + ":liftbug"));
    static { ITEMS.register(CONSTRUCTOR.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(CONSTRUCTOR.get(), new net.minecraft.world.item.Item.Properties())); }
    public static void register(IEventBus bus) { TYPES.register(bus); ITEMS.register(bus); BLOCKS.register(bus); bus.addListener(LiftbugContent::attributes);  }
    private static void attributes(EntityAttributeCreationEvent event) { event.put(LIFTBUG.get(), LiftbugEntity.attributes().build()); }
    private LiftbugContent() { }
}
