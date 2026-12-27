package com.hp.thermalshockreforged.content.trial;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.MissingMappingsEvent;
import net.minecraftforge.registries.RegistryObject;

public final class TrialContent {
    private static final String MOD = ThermalShockReforged.MOD_ID;
    private static final String CAGE = "trial_spawner";
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MOD);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MOD);
    private static final DeferredRegister<BlockEntityType<?>> TILES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, MOD);
    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, MOD);
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MOD);
    public static final RegistryObject<TrialCageBlock> BLOCK = BLOCKS.register(CAGE, TrialCageBlock::new);
    public static final RegistryObject<BlockItem> ITEM = ITEMS.register(CAGE, () -> new BlockItem(BLOCK.get(), new Item.Properties()));
    public static final RegistryObject<BlockEntityType<TrialCage>> TILE = TILES.register(CAGE,
            () -> BlockEntityType.Builder.of(TrialCage::new, BLOCK.get()).build(null));
    public static final RegistryObject<MobEffect> OMEN = EFFECTS.register("trial_omen",
            () -> new MobEffect(MobEffectCategory.NEUTRAL, 0x16B5AC) {});
    public static final RegistryObject<EntityType<OminousDrop>> DROP = ENTITIES.register("ominous_item_spawner",
            () -> EntityType.Builder.<OminousDrop>of(OminousDrop::new, MobCategory.MISC).sized(.25F, .25F)
                    .clientTrackingRange(10).updateInterval(10).build(MOD + ":ominous_item_spawner"));

    private TrialContent() {}

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        TILES.register(bus);
        EFFECTS.register(bus);
        ENTITIES.register(bus);
        MinecraftForge.EVENT_BUS.addListener(TrialContent::remap);
    }

    // 只处理旧存档真正缺失的注册项，整合包仍装着原模组时不接管它的内容。
    private static void remap(MissingMappingsEvent event) {
        for (var entry : event.getMappings(ForgeRegistries.Keys.BLOCKS, "onetwentyone"))
            if (CAGE.equals(entry.getKey().getPath())) entry.remap(BLOCK.get());
        for (var entry : event.getMappings(ForgeRegistries.Keys.ITEMS, "onetwentyone"))
            if (CAGE.equals(entry.getKey().getPath())) entry.remap(ITEM.get());
        for (var entry : event.getMappings(ForgeRegistries.Keys.BLOCK_ENTITY_TYPES, "onetwentyone"))
            if (CAGE.equals(entry.getKey().getPath())) entry.remap(TILE.get());
        for (var entry : event.getMappings(ForgeRegistries.Keys.MOB_EFFECTS, "onetwentyone"))
            if ("trial_omen".equals(entry.getKey().getPath())) entry.remap(OMEN.get());
        for (var entry : event.getMappings(ForgeRegistries.Keys.ENTITY_TYPES, "onetwentyone"))
            if ("ominous_item_spawner".equals(entry.getKey().getPath())) entry.remap(DROP.get());
    }
}
