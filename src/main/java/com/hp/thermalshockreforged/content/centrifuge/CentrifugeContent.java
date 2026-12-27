package com.hp.thermalshockreforged.content.centrifuge;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.core.Registry;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.*;

public final class CentrifugeContent {
    private static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.BLOCKS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES = DeferredRegister.create(Registry.BLOCK_ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registry.MENU_REGISTRY, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<CentrifugeBlock> BLOCK = BLOCKS.register("centrifuge", CentrifugeBlock::new);
    public static final RegistryObject<BlockEntityType<CentrifugeBlockEntity>> ENTITY = ENTITIES.register("centrifuge", () -> BlockEntityType.Builder.of(CentrifugeBlockEntity::new, BLOCK.get()).build(null));
    public static final RegistryObject<MenuType<CentrifugeMenu>> MENU = MENUS.register("centrifuge_page", () -> IForgeMenuType.create(CentrifugeMenu::new));
    static { ITEMS.register(BLOCK.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(BLOCK.get(), new net.minecraft.world.item.Item.Properties())); }
    private CentrifugeContent() { }
    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        ENTITIES.register(bus);
        MENUS.register(bus);

    }

}
