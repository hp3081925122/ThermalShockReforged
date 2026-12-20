package com.hp.thermalshockreforged.content.npc.larvae;

import com.hp.thermalshockreforged.ThermalShockReforged;
import java.util.EnumMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.entity.*;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.minecraft.world.item.SpawnEggItem;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.*;

public final class LarvaeContent {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister.Items ITEMS = com.hp.thermalshockreforged.ModRegistration.items(ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, ThermalShockReforged.MOD_ID);
    private static final EnumMap<LarvaePage, DeferredHolder<MenuType<?>, MenuType<LarvaeMenu>>> PAGES = new EnumMap<>(LarvaePage.class);
    public static final DeferredHolder<EntityType<?>, EntityType<LarvaeEntity>> LARVAE = TYPES.register("larvae", () ->
            EntityType.Builder.<LarvaeEntity>of((type, level) -> new LarvaeEntity(type, level, false), MobCategory.MONSTER)
                    .sized(.6F, .6F).fireImmune().clientTrackingRange(64).updateInterval(3).build(com.hp.thermalshockreforged.ThermalShockReforged.entityKey("larvae")));
    public static final DeferredHolder<EntityType<?>, EntityType<LarvaeEntity>> LAUT_PAIN = TYPES.register("laut_pain", () ->
            EntityType.Builder.<LarvaeEntity>of((type, level) -> new LarvaeEntity(type, level, true), MobCategory.MONSTER)
                    .sized(.8F, 2.1F).fireImmune().clientTrackingRange(64).updateInterval(3).build(com.hp.thermalshockreforged.ThermalShockReforged.entityKey("laut_pain")));

    static {
        ITEMS.register("larvae_spawn_egg", () -> new SpawnEggItem(com.hp.thermalshockreforged.ModRegistration.item().spawnEgg(LARVAE.get())));
        ITEMS.register("laut_pain_spawn_egg", () -> new SpawnEggItem(com.hp.thermalshockreforged.ModRegistration.item().spawnEgg(LAUT_PAIN.get())));
        for (var page : LarvaePage.values()) PAGES.put(page, MENUS.register(page.id, () -> IMenuTypeExtension.create((id, inventory, data) -> new LarvaeMenu(page, id, inventory, data.readVarInt(), data.readUUID(), data.readBlockPos()))));
    }
    public static MenuType<LarvaeMenu> menu(LarvaePage page) { return PAGES.get(page).get(); }
    public static void open(ServerPlayer player, LarvaeEntity npc, BlockPos anchor, LarvaePage page) {
        var fixedAnchor = anchor.immutable();
        boolean continuing = player.containerMenu instanceof LarvaeMenu previous && previous.npcUuid.equals(npc.getUUID());
        var provider = new MenuProvider() {
            @Override public Component getDisplayName() { return Component.empty(); }
            @Override public AbstractContainerMenu createMenu(int id, Inventory inventory, Player owner) { return new LarvaeMenu(page, id, inventory, npc.getId(), npc.getUUID(), fixedAnchor); }
            @Override public boolean shouldTriggerClientSideContainerClosingOnOpen() { return !continuing; }
        };
        player.openMenu(provider, data -> { data.writeVarInt(npc.getId()); data.writeUUID(npc.getUUID()); data.writeBlockPos(fixedAnchor); });
    }
    public static void register(IEventBus bus) { TYPES.register(bus); ITEMS.register(bus); MENUS.register(bus); bus.addListener(LarvaeContent::attributes); }
    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(LARVAE.get(), LarvaeEntity.attributes(75).build());
        event.put(LAUT_PAIN.get(), LarvaeEntity.attributes(1).build());
    }
}
