package com.hp.thermalshockreforged.entity.kofoni;

import com.hp.thermalshockreforged.ThermalShockReforged;
import java.util.EnumMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.registries.*;

public final class KofoniContent {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registry.MENU_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final EnumMap<KofoniPage, RegistryObject<MenuType<KofoniMenu>>> PAGES = new EnumMap<>(KofoniPage.class);
    public static final RegistryObject<EntityType<KofoniEntity>> KOFONI = TYPES.register("kofoni", () -> EntityType.Builder.of(KofoniEntity::new, MobCategory.MONSTER).sized(.9F, 1.2F).setShouldReceiveVelocityUpdates(true).fireImmune().clientTrackingRange(64).updateInterval(3).build(ThermalShockReforged.MOD_ID + ":kofoni"));
    static {
        ITEMS.register("kofoni_spawn_egg", () -> new ForgeSpawnEggItem(KOFONI, -1, -1, new Item.Properties()));
        for (var page : KofoniPage.values()) PAGES.put(page, MENUS.register(page.id, () -> IForgeMenuType.create((id, inventory, data) -> new KofoniMenu(page, id, inventory, data.readVarInt(), data.readUUID(), data.readBlockPos(), data.readVarInt()))));
    }
    private KofoniContent() { }
    public static net.minecraft.resources.ResourceLocation id(String path) { return new net.minecraft.resources.ResourceLocation(ThermalShockReforged.MOD_ID, path); }
    public static MenuType<KofoniMenu> menu(KofoniPage page) { return PAGES.get(page).get(); }
    public static boolean open(ServerPlayer player, KofoniEntity npc, BlockPos anchor, KofoniPage page) {
        if (npc == null || !npc.isAlive() || npc.getLevel() != player.getLevel() || player.distanceToSqr(npc) > 64) return false;
        var fixedAnchor = anchor.immutable();
        boolean continuing = player.containerMenu instanceof KofoniMenu previous && previous.npcUuid.equals(npc.getUUID());
        int intro = page == KofoniPage.MAIN ? player.getRandom().nextInt(2) + 1 : player.containerMenu instanceof KofoniMenu previous ? previous.intro : 0;
        var provider = new com.hp.thermalshockreforged.backport.MenuOpener.Dialogue() {
            @Override public Component getDisplayName() { return Component.literal(page.title); }
            @Override public AbstractContainerMenu createMenu(int id, Inventory inventory, Player owner) { return new KofoniMenu(page, id, inventory, npc.getId(), npc.getUUID(), fixedAnchor, intro); }
            @Override public boolean shouldTriggerClientSideContainerClosingOnOpen() { return !continuing; }
        };
        return com.hp.thermalshockreforged.backport.MenuOpener.open(player, provider, data -> { data.writeVarInt(npc.getId()); data.writeUUID(npc.getUUID()); data.writeBlockPos(fixedAnchor); data.writeVarInt(intro); }).isPresent();
    }
    public static void register(IEventBus bus) {
        TYPES.register(bus); ITEMS.register(bus); MENUS.register(bus); bus.addListener(KofoniContent::attributes);
    }
    private static void attributes(EntityAttributeCreationEvent event) { event.put(KOFONI.get(), KofoniEntity.createAttributes().build()); }
}
