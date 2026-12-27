package com.hp.thermalshockreforged.content.npc.huntress;

import com.hp.thermalshockreforged.ThermalShockReforged;
import java.util.EnumMap;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.*;

public final class HuntressMenus {
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registry.MENU_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final EnumMap<HuntressPage, RegistryObject<MenuType<HuntressMenu>>> PAGES = new EnumMap<>(HuntressPage.class);
    static { for (var page : HuntressPage.values()) PAGES.put(page, MENUS.register(page.id, () -> IForgeMenuType.create((id, inventory, data) -> new HuntressMenu(page, id, inventory, data.readVarInt(), data.readUUID(), data.readVarInt())))); }
    public static void register(IEventBus bus) { MENUS.register(bus); }
    public static MenuType<HuntressMenu> menu(HuntressPage page) { return PAGES.get(page).get(); }
    public static boolean open(ServerPlayer player, HuntressEntity npc, HuntressPage page) {
        if (npc == null || !npc.isAlive() || npc.getLevel() != player.getLevel() || player.distanceToSqr(npc) > 64) return false;
        int intro = player.getRandom().nextInt(2) + 1;
        boolean continuing = player.containerMenu instanceof HuntressMenu previous && previous.npcUuid.equals(npc.getUUID());
        var provider = new com.hp.thermalshockreforged.backport.MenuOpener.Dialogue() {
            @Override public Component getDisplayName() { return Component.literal(page.title); }
            @Override public AbstractContainerMenu createMenu(int id, Inventory inventory, Player owner) { return new HuntressMenu(page, id, inventory, npc.getId(), npc.getUUID(), intro); }
            @Override public boolean shouldTriggerClientSideContainerClosingOnOpen() { return !continuing; }
        };
        return com.hp.thermalshockreforged.backport.MenuOpener.open(player, provider, data -> { data.writeVarInt(npc.getId()); data.writeUUID(npc.getUUID()); data.writeVarInt(intro); }).isPresent();
    }
    private HuntressMenus() { }
}
