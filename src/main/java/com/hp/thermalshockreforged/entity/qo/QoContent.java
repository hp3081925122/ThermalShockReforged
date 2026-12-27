package com.hp.thermalshockreforged.entity.qo;

import com.hp.thermalshockreforged.ThermalShockReforged;
import java.util.EnumMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.registries.*;

public final class QoContent {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registry.MENU_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final EnumMap<QoPage, RegistryObject<MenuType<QoMenu>>> PAGES = new EnumMap<>(QoPage.class);
    public static final RegistryObject<EntityType<DefectorMachinistEntity>> DEFECTOR_MACHINIST = TYPES.register("defector_machinist", () -> EntityType.Builder.of(DefectorMachinistEntity::new, MobCategory.MONSTER).sized(.9F, 1.4F).setShouldReceiveVelocityUpdates(true).fireImmune().clientTrackingRange(64).updateInterval(3).build(id("defector_machinist").toString()));
    public static final RegistryObject<EntityType<ThermoidEntity>> THERMOID = TYPES.register("thermoid", () -> EntityType.Builder.of(ThermoidEntity::new, MobCategory.MONSTER).sized(.8F, .8F).setShouldReceiveVelocityUpdates(true).fireImmune().clientTrackingRange(64).updateInterval(3).build(id("thermoid").toString()));
    public static final RegistryObject<IceArtifactItem> ICE_ARTIFACT = ITEMS.register("ice_artifact", IceArtifactItem::new);
    public static final RegistryObject<UneasyAllianceBundleItem> ALLIANCE_BUNDLE = ITEMS.register("uneasy_alliance_loot_bundle", UneasyAllianceBundleItem::new);
    static {
        ITEMS.register("defector_machinist_spawn_egg", () -> new ForgeSpawnEggItem(DEFECTOR_MACHINIST, -1, -1, new Item.Properties()));
        for (var page : QoPage.values()) PAGES.put(page, MENUS.register(page.id, () -> IForgeMenuType.create((id, inventory, data) -> new QoMenu(page, id, inventory, data.readVarInt(), data.readUUID(), data.readBlockPos(), data.readUtf()))));
    }
    private QoContent() { }
    public static ResourceLocation id(String path) { return new ResourceLocation(ThermalShockReforged.MOD_ID, path); }
    public static MenuType<QoMenu> menu(QoPage page) { return PAGES.get(page).get(); }
    public static boolean open(ServerPlayer player, PathfinderMob npc, BlockPos anchor, QoPage page) {
        if (npc == null || !(npc instanceof DefectorMachinistEntity || npc instanceof com.hp.thermalshockreforged.entity.labmachinist.LabMachinistEntity) || !npc.isAlive() || npc.getLevel() != player.getLevel() || player.distanceToSqr(npc) > 64) return false;
        var fixed = anchor.immutable();
        boolean continuing = player.containerMenu instanceof QoMenu previous && previous.npcUuid.equals(npc.getUUID()) || player.containerMenu instanceof com.hp.thermalshockreforged.entity.labmachinist.LabMenu previousLab && previousLab.npcUuid.equals(npc.getUUID());
        String openingSound = player.containerMenu instanceof QoMenu previous ? previous.page.sound : player.containerMenu instanceof com.hp.thermalshockreforged.entity.labmachinist.LabMenu previousLab ? previousLab.page.sound : "qo_main_speak";
        var provider = new com.hp.thermalshockreforged.backport.MenuOpener.Dialogue() {
            @Override public Component getDisplayName() { return Component.literal(page.title); }
            @Override public AbstractContainerMenu createMenu(int id, Inventory inventory, Player owner) { return new QoMenu(page, id, inventory, npc.getId(), npc.getUUID(), fixed, openingSound); }
            @Override public boolean shouldTriggerClientSideContainerClosingOnOpen() { return !continuing; }
        };
        return com.hp.thermalshockreforged.backport.MenuOpener.open(player, provider, data -> { data.writeVarInt(npc.getId()); data.writeUUID(npc.getUUID()); data.writeBlockPos(fixed); data.writeUtf(openingSound); }).isPresent();
    }
    public static void give(ServerPlayer player, ItemStack reward) { net.minecraftforge.items.ItemHandlerHelper.giveItemToPlayer(player, reward); }
    public static void register(IEventBus bus) { TYPES.register(bus); ITEMS.register(bus); MENUS.register(bus); bus.addListener(QoContent::attributes); }
    private static void attributes(EntityAttributeCreationEvent event) { event.put(DEFECTOR_MACHINIST.get(), DefectorMachinistEntity.createAttributes().build()); event.put(THERMOID.get(), ThermoidEntity.createAttributes().build()); }
}
