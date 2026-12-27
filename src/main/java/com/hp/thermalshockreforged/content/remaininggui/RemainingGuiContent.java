package com.hp.thermalshockreforged.content.remaininggui;

import com.hp.thermalshockreforged.ThermalShockReforged;
import java.util.EnumMap;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public final class RemainingGuiContent {
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registry.MENU_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final EnumMap<RemainingGuiPage, RegistryObject<MenuType<RemainingGuiMenu>>> TYPES = new EnumMap<>(RemainingGuiPage.class);

    static {
        for (var page : RemainingGuiPage.values()) TYPES.put(page, MENUS.register(page.id,
                () -> IForgeMenuType.create((id, inventory, data) -> new RemainingGuiMenu(page, id, inventory, data))));
    }

    private RemainingGuiContent() { }
    public static ResourceLocation id(String path) { return new ResourceLocation(ThermalShockReforged.MOD_ID, path); }
    public static MenuType<RemainingGuiMenu> type(RemainingGuiPage page) { return TYPES.get(page).get(); }
    public static void register(IEventBus bus) {
        MENUS.register(bus);
        bus.addListener(VaultCodePayload::register);
    }
}
