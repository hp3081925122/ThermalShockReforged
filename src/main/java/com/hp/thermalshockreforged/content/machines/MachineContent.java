package com.hp.thermalshockreforged.content.machines;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public final class MachineContent {
    private static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.BLOCKS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<EntityType<?>> TASKS = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<TransmutatorBlock> TRANSMUTATOR = BLOCKS.register("transmutator", TransmutatorBlock::new);
    public static final RegistryObject<EntityType<BlasphemerProcessEntity>> BLASPHEMER_PROCESS = TASKS.register("blasphemer_process_task", () -> EntityType.Builder.<BlasphemerProcessEntity>of(BlasphemerProcessEntity::new, MobCategory.MISC)
            .noSummon().sized(.01F, .01F).clientTrackingRange(0).updateInterval(20).build(ThermalShockReforged.MOD_ID + ":blasphemer_process_task"));
    static {
        ITEMS.register(TRANSMUTATOR.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(TRANSMUTATOR.get(), new net.minecraft.world.item.Item.Properties()));
    }
    private MachineContent() { }
    public static ResourceLocation id(String path) { return new ResourceLocation(ThermalShockReforged.MOD_ID, path); }
    public static boolean drop(ServerLevel level, double x, double y, double z, ItemStack stack) {
        var drop = new ItemEntity(level, x, y, z, stack);
        drop.setPickUpDelay(10);
        return level.addFreshEntity(drop);
    }
    public static void register(IEventBus bus) { BLOCKS.register(bus); ITEMS.register(bus); TASKS.register(bus); }
}
