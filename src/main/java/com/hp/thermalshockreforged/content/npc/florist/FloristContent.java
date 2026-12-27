package com.hp.thermalshockreforged.content.npc.florist;

import com.hp.thermalshockreforged.ThermalShockReforged;
import java.util.EnumMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.entity.*;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.registries.*;

public final class FloristContent {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registry.MENU_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final EnumMap<FloristPage, RegistryObject<MenuType<FloristMenu>>> PAGES = new EnumMap<>(FloristPage.class);
    public static final RegistryObject<EntityType<FloristEntity>> FLORIST = TYPES.register("florist", () -> EntityType.Builder.of(FloristEntity::new, MobCategory.MONSTER).sized(.6F, 2F).fireImmune().clientTrackingRange(64).updateInterval(3).build(ThermalShockReforged.MOD_ID + ":florist"));
    static {
        ITEMS.register("leafcutter", LeafcutterItem::new);
        ITEMS.register("florist_spawn_egg", () -> new ForgeSpawnEggItem(FLORIST, -1, -1, new Item.Properties()));
        for (var page : FloristPage.values()) PAGES.put(page, MENUS.register(page.id, () -> IForgeMenuType.create((id, inventory, data) -> new FloristMenu(page, id, inventory, data.readVarInt(), data.readUUID(), data.readBlockPos(), data.readVarInt()))));
    }
    public static MenuType<FloristMenu> menu(FloristPage page) { return PAGES.get(page).get(); }
    public static void open(ServerPlayer player, FloristEntity npc, BlockPos anchor, FloristPage page) {
        var fixedAnchor = anchor.immutable();
        int intro = page == FloristPage.MAIN ? 1 + player.getRandom().nextInt(2) : 0;
        boolean continuing = player.containerMenu instanceof FloristMenu previous && previous.npcUuid.equals(npc.getUUID());
        var provider = new com.hp.thermalshockreforged.backport.MenuOpener.Dialogue() {
            @Override public Component getDisplayName() { return Component.empty(); }
            @Override public AbstractContainerMenu createMenu(int id, Inventory inventory, Player owner) { return new FloristMenu(page, id, inventory, npc.getId(), npc.getUUID(), fixedAnchor, intro); }
            @Override public boolean shouldTriggerClientSideContainerClosingOnOpen() { return !continuing; }
        };
        com.hp.thermalshockreforged.backport.MenuOpener.open(player, provider, data -> { data.writeVarInt(npc.getId()); data.writeUUID(npc.getUUID()); data.writeBlockPos(fixedAnchor); data.writeVarInt(intro); });
    }
    public static void register(IEventBus bus) { TYPES.register(bus); ITEMS.register(bus); MENUS.register(bus); bus.addListener(FloristContent::attributes); }
    private static void attributes(EntityAttributeCreationEvent event) { event.put(FLORIST.get(), FloristEntity.createAttributes().build()); }
}
