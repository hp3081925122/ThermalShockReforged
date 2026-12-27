package com.hp.thermalshockreforged.content.dialogue;

import com.hp.thermalshockreforged.ThermalShockReforged;
import java.util.EnumMap;
import net.minecraft.core.Registry;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.*;

public final class DialogueContent {
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registry.MENU_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final EnumMap<DialoguePage, RegistryObject<MenuType<DialogueMenu>>> TYPES = new EnumMap<>(DialoguePage.class);
    static { for (var page : DialoguePage.values()) TYPES.put(page, MENUS.register(page.id, () -> IForgeMenuType.create((id, inventory, data) -> new DialogueMenu(page, id, inventory, data.readBlockPos())))); }
    public static MenuType<DialogueMenu> type(DialoguePage page) { return TYPES.get(page).get(); }
    public static void register(IEventBus bus) { MENUS.register(bus); }
}
