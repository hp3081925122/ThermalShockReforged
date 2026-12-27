package com.hp.thermalshockreforged.content.legacyfabricator;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.core.Registry;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public final class LegacyFabricatorContent {
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registry.MENU_REGISTRY, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<MenuType<LegacyFabricatorMenu>> ENDER_TENTACLE = MENUS.register("ender_tentacle_page", () -> IForgeMenuType.create((id, inventory, data) -> new LegacyFabricatorMenu(id, inventory, data, Page.ENDER_TENTACLE)));
    public static final RegistryObject<MenuType<LegacyFabricatorMenu>> GHOSTGLASS_SWORD = MENUS.register("ghostglass_sword_page", () -> IForgeMenuType.create((id, inventory, data) -> new LegacyFabricatorMenu(id, inventory, data, Page.GHOSTGLASS_SWORD)));

    public enum Page {
        ENDER_TENTACLE("ender_tentacle_page"),
        GHOSTGLASS_SWORD("ghostglass_sword_page");

        public final String id;
        Page(String id) { this.id = id; }
        public MenuType<LegacyFabricatorMenu> type() { return (this == ENDER_TENTACLE ? LegacyFabricatorContent.ENDER_TENTACLE : LegacyFabricatorContent.GHOSTGLASS_SWORD).get(); }
    }

    private LegacyFabricatorContent() { }
    public static void register(IEventBus bus) { MENUS.register(bus); }
}
