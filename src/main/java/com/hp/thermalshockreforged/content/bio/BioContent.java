package com.hp.thermalshockreforged.content.bio;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import com.hp.thermalshockreforged.content.terrain.ThermalSaplingBlock;
import com.hp.thermalshockreforged.entity.bio.BioMobs;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.*;

public final class BioContent {
    private static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.BLOCKS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES = DeferredRegister.create(Registry.BLOCK_ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registry.MENU_REGISTRY, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<BiofuserBlock> BLOCK = BLOCKS.register("biofuser", BiofuserBlock::new);
    public static final RegistryObject<BlockEntityType<BiofuserBlockEntity>> ENTITY = ENTITIES.register("biofuser", () -> BlockEntityType.Builder.of(BiofuserBlockEntity::new, BLOCK.get()).build(null));
    public static final RegistryObject<MenuType<BiofuserMenu>> MENU = MENUS.register("biofuser_page", () -> IForgeMenuType.create(BiofuserMenu::new));
    public static final RegistryObject<Block> TUNER = BLOCKS.register("helion_tuner", HelionTunerBlock::new);
    public static final RegistryObject<Block> TRAIL = BLOCKS.register("slick_trail", SlickTrailBlock::new);
    public static final RegistryObject<Block> HAVEN = BLOCKS.register("havenling_constructor", () -> new ConstructorBlock(false));
    public static final RegistryObject<Block> FLYTRAP = BLOCKS.register("flytrap_seed", () -> new ConstructorBlock(true));
    public static final RegistryObject<Block> SAPLING = BLOCKS.register("vermillion_fungus_sapling", () -> new ThermalSaplingBlock("vermillion_fungus_sapling", "vermilli_fungus"));
    public static final RegistryObject<SurstrommingItem> SURSTROMMING = ITEMS.register("surstromming", SurstrommingItem::new);
    static {
        ITEMS.register(BLOCK.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(BLOCK.get(), new net.minecraft.world.item.Item.Properties()));
        ITEMS.register(TUNER.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(TUNER.get(), new net.minecraft.world.item.Item.Properties()));
        ITEMS.register(TRAIL.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(TRAIL.get(), new net.minecraft.world.item.Item.Properties()));
        ITEMS.register(HAVEN.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(HAVEN.get(), new net.minecraft.world.item.Item.Properties()));
        ITEMS.register(FLYTRAP.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(FLYTRAP.get(), new net.minecraft.world.item.Item.Properties()));
        ITEMS.register(SAPLING.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(SAPLING.get(), new net.minecraft.world.item.Item.Properties()));
        ITEMS.register("biosampler", BiosamplerItem::new);
        ITEMS.register("butter", () -> new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationMod(0.6F).build())));
        ITEMS.register("raw_slickpede", () -> new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(-2).saturationMod(0).build())));
        for (String name : java.util.List.of("sentrapede_cell", "pondler_cell", "razorwing_cell", "trilobite_cell", "roly_poly_cell", "chilloo_cell", "probosker_cell", "glastrekker_cell")) {
            ITEMS.register(name, () -> new net.minecraft.world.item.Item(new net.minecraft.world.item.Item.Properties()));
        }
    }

    public static ResourceLocation id(String path) { return new ResourceLocation(ThermalShockReforged.MOD_ID, path); }
    public static Item item(String path) { return Registry.ITEM.get(id(path)); }

    private BioContent() { }
    public static void register(IEventBus bus) {
        BioMobs.register(bus);
        BLOCKS.register(bus);
        ITEMS.register(bus);
        ENTITIES.register(bus);
        MENUS.register(bus);

    }

}
