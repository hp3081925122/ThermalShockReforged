package com.hp.thermalshockreforged.content.npc.larvae;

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

public final class LarvaeContent {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registry.MENU_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final EnumMap<LarvaePage, RegistryObject<MenuType<LarvaeMenu>>> PAGES = new EnumMap<>(LarvaePage.class);
    public static final RegistryObject<EntityType<LarvaeEntity>> LARVAE = TYPES.register("larvae", () ->
            EntityType.Builder.<LarvaeEntity>of((type, level) -> new LarvaeEntity(type, level, false), MobCategory.MONSTER)
                    .sized(.6F, .6F).fireImmune().clientTrackingRange(64).updateInterval(3).build(ThermalShockReforged.MOD_ID + ":larvae"));
    public static final RegistryObject<EntityType<LarvaeEntity>> LAUT_PAIN = TYPES.register("laut_pain", () ->
            EntityType.Builder.<LarvaeEntity>of((type, level) -> new LarvaeEntity(type, level, true), MobCategory.MONSTER)
                    .sized(.8F, 2.1F).fireImmune().clientTrackingRange(64).updateInterval(3).build(ThermalShockReforged.MOD_ID + ":laut_pain"));

    static {
        ITEMS.register("larvae_spawn_egg", () -> new ForgeSpawnEggItem(LARVAE, -1, -1, new Item.Properties()));
        ITEMS.register("laut_pain_spawn_egg", () -> new ForgeSpawnEggItem(LAUT_PAIN, -1, -1, new Item.Properties()));
        for (var page : LarvaePage.values()) PAGES.put(page, MENUS.register(page.id, () -> IForgeMenuType.create((id, inventory, data) -> new LarvaeMenu(page, id, inventory, data.readVarInt(), data.readUUID(), data.readBlockPos()))));
    }
    public static MenuType<LarvaeMenu> menu(LarvaePage page) { return PAGES.get(page).get(); }
    public static void open(ServerPlayer player, LarvaeEntity npc, BlockPos anchor, LarvaePage page) {
        var fixedAnchor = anchor.immutable();
        boolean continuing = player.containerMenu instanceof LarvaeMenu previous && previous.npcUuid.equals(npc.getUUID());
        var provider = new com.hp.thermalshockreforged.backport.MenuOpener.Dialogue() {
            @Override public Component getDisplayName() { return Component.empty(); }
            @Override public AbstractContainerMenu createMenu(int id, Inventory inventory, Player owner) { return new LarvaeMenu(page, id, inventory, npc.getId(), npc.getUUID(), fixedAnchor); }
            @Override public boolean shouldTriggerClientSideContainerClosingOnOpen() { return !continuing; }
        };
        com.hp.thermalshockreforged.backport.MenuOpener.open(player, provider, data -> { data.writeVarInt(npc.getId()); data.writeUUID(npc.getUUID()); data.writeBlockPos(fixedAnchor); });
    }
    public static void register(IEventBus bus) { TYPES.register(bus); ITEMS.register(bus); MENUS.register(bus); bus.addListener(LarvaeContent::attributes); }
    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(LARVAE.get(), LarvaeEntity.attributes(75).build());
        event.put(LAUT_PAIN.get(), LarvaeEntity.attributes(1).build());
    }
}
