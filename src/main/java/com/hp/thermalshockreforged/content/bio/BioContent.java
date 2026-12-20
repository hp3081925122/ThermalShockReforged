package com.hp.thermalshockreforged.content.bio;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import com.hp.thermalshockreforged.content.terrain.ThermalSaplingBlock;
import com.hp.thermalshockreforged.entity.bio.BioMobs;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.*;

public final class BioContent {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ThermalShockReforged.MOD_ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, ThermalShockReforged.MOD_ID);
    public static final DeferredBlock<BiofuserBlock> BLOCK = BLOCKS.register("biofuser", BiofuserBlock::new);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BiofuserBlockEntity>> ENTITY = ENTITIES.register("biofuser", () -> BlockEntityType.Builder.of(BiofuserBlockEntity::new, BLOCK.get()).build(null));
    public static final DeferredHolder<MenuType<?>, MenuType<BiofuserMenu>> MENU = MENUS.register("biofuser_page", () -> IMenuTypeExtension.create(BiofuserMenu::new));
    public static final DeferredBlock<Block> TUNER = BLOCKS.register("helion_tuner", HelionTunerBlock::new);
    public static final DeferredBlock<Block> TRAIL = BLOCKS.register("slick_trail", SlickTrailBlock::new);
    public static final DeferredBlock<Block> HAVEN = BLOCKS.register("havenling_constructor", () -> new ConstructorBlock(false));
    public static final DeferredBlock<Block> FLYTRAP = BLOCKS.register("flytrap_seed", () -> new ConstructorBlock(true));
    public static final DeferredBlock<Block> SAPLING = BLOCKS.register("vermillion_fungus_sapling", () -> new ThermalSaplingBlock("vermillion_fungus_sapling", "vermilli_fungus"));
    public static final DeferredItem<SurstrommingItem> SURSTROMMING = ITEMS.register("surstromming", SurstrommingItem::new);
    static {
        ITEMS.registerSimpleBlockItem(BLOCK);
        ITEMS.registerSimpleBlockItem(TUNER);
        ITEMS.registerSimpleBlockItem(TRAIL);
        ITEMS.registerSimpleBlockItem(HAVEN);
        ITEMS.registerSimpleBlockItem(FLYTRAP);
        ITEMS.registerSimpleBlockItem(SAPLING);
        ITEMS.register("biosampler", BiosamplerItem::new);
        ITEMS.register("butter", () -> new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.6F).build())));
        ITEMS.register("raw_slickpede", () -> new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(-2).saturationModifier(0).build())));
        for (String name : java.util.List.of("sentrapede_cell", "pondler_cell", "razorwing_cell", "trilobite_cell", "roly_poly_cell", "chilloo_cell", "probosker_cell", "glastrekker_cell")) {
            ITEMS.registerSimpleItem(name);
        }
    }

    public static ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath(ThermalShockReforged.MOD_ID, path); }
    public static Item item(String path) { return BuiltInRegistries.ITEM.get(id(path)); }

    private BioContent() { }
    public static void register(IEventBus bus) {
        BioMobs.register(bus);
        BLOCKS.register(bus);
        ITEMS.register(bus);
        ENTITIES.register(bus);
        MENUS.register(bus);
        bus.addListener(BioContent::capabilities);
    }
    private static void capabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ENTITY.get(), (entity, side) -> entity.itemHandler(side));
    }
}
