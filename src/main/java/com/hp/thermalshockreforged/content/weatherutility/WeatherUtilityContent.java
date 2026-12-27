package com.hp.thermalshockreforged.content.weatherutility;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.*;

public final class WeatherUtilityContent {
    private static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.BLOCKS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registry.BLOCK_ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<RainDrumBlock> RAIN_DRUM = BLOCKS.register("rain_drum", RainDrumBlock::new);
    public static final RegistryObject<PurifierBlock> PURIFIER = BLOCKS.register("purifier", PurifierBlock::new);
    public static final RegistryObject<BlockEntityType<PurifierBlockEntity>> PURIFIER_ENTITY = BLOCK_ENTITIES.register("purifier", () -> BlockEntityType.Builder.of(PurifierBlockEntity::new, PURIFIER.get()).build(null));
    public static final RegistryObject<EntityType<PurifierPulseEntity>> PURIFIER_PULSE = ENTITIES.register("purifier_pulse", () -> EntityType.Builder.of(PurifierPulseEntity::new, MobCategory.MISC).noSummon().fireImmune().sized(.01F, .01F).clientTrackingRange(0).updateInterval(20).build(id("purifier_pulse").toString()));
    static { ITEMS.register(RAIN_DRUM.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(RAIN_DRUM.get(), new net.minecraft.world.item.Item.Properties())); ITEMS.register(PURIFIER.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(PURIFIER.get(), new net.minecraft.world.item.Item.Properties())); }
    private WeatherUtilityContent() { }
    public static ResourceLocation id(String path) { return new ResourceLocation(ThermalShockReforged.MOD_ID, path); }
    public static void register(IEventBus bus) { BLOCKS.register(bus); ITEMS.register(bus); BLOCK_ENTITIES.register(bus); ENTITIES.register(bus); }
    static void award(ServerPlayer player, String path) {
        var advancement = player.server.getAdvancements().getAdvancement(id(path));
        if (advancement == null) return;
        var progress = player.getAdvancements().getOrStartProgress(advancement);
        if (!progress.isDone()) for (String criterion : progress.getRemainingCriteria()) player.getAdvancements().award(advancement, criterion);
    }
}
