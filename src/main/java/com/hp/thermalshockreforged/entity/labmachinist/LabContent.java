package com.hp.thermalshockreforged.entity.labmachinist;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.entity.qo.QoMenu;
import java.util.EnumMap;
import java.util.UUID;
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
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.registries.*;

public final class LabContent {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.BLOCKS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES = DeferredRegister.create(Registry.BLOCK_ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registry.MENU_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final EnumMap<LabPage, RegistryObject<MenuType<LabMenu>>> PAGES = new EnumMap<>(LabPage.class);
    public static final RegistryObject<EntityType<LabMachinistEntity>> LAB_MACHINIST = TYPES.register("lab_machinist", () -> EntityType.Builder.of(LabMachinistEntity::new, MobCategory.MONSTER).sized(2, 2).setShouldReceiveVelocityUpdates(true).fireImmune().clientTrackingRange(64).updateInterval(3).build(id("lab_machinist").toString()));
    public static final RegistryObject<EntityType<WallboreCycleEntity>> WALLBORE_CYCLE = TYPES.register("wallbore_cycle", () -> EntityType.Builder.<WallboreCycleEntity>of(WallboreCycleEntity::new, MobCategory.MISC).sized(.01F, .01F).noSummon().fireImmune().clientTrackingRange(1).updateInterval(20).build(id("wallbore_cycle").toString()));
    public static final RegistryObject<LabMachineBlock> ASSEMBLER = BLOCKS.register("assembler", LabMachineBlock.Assembler::new);
    public static final RegistryObject<LabMachineBlock> WALLBORE = BLOCKS.register("wallbore", LabMachineBlock.Wallbore::new);
    public static final RegistryObject<LabUtilityBlock> WALLBORE_CONSTRUCTOR = BLOCKS.register("wallbore_constructor", LabUtilityBlock.Constructor::new);
    public static final RegistryObject<LabUtilityBlock> SUSPICIOUS_SAFE = BLOCKS.register("suspicious_safe", LabUtilityBlock.Safe::new);
    public static final RegistryObject<LabUtilityBlock> STORM_BATTERY = BLOCKS.register("storm_battery", LabUtilityBlock.Battery::new);
    public static final RegistryObject<BlockEntityType<LabMachineBlockEntity>> ASSEMBLER_ENTITY = ENTITIES.register("assembler", () -> BlockEntityType.Builder.of((BlockPos pos, net.minecraft.world.level.block.state.BlockState state) -> new LabMachineBlockEntity(false, pos, state), ASSEMBLER.get()).build(null));
    public static final RegistryObject<BlockEntityType<LabMachineBlockEntity>> WALLBORE_ENTITY = ENTITIES.register("wallbore", () -> BlockEntityType.Builder.of((BlockPos pos, net.minecraft.world.level.block.state.BlockState state) -> new LabMachineBlockEntity(true, pos, state), WALLBORE.get()).build(null));
    public static final RegistryObject<LabMachineItem> ASSEMBLER_ITEM = ITEMS.register("assembler", () -> new LabMachineItem(ASSEMBLER.get(), false));
    public static final RegistryObject<LabMachineItem> WALLBORE_ITEM = ITEMS.register("wallbore", () -> new LabMachineItem(WALLBORE.get(), true));
    public static final RegistryObject<SylviaRifleItem> SYLVIA_RIFLE = ITEMS.register("sylvia_rifle", SylviaRifleItem::new);
    public static final RegistryObject<EnderTentacleItem> ENDER_TENTACLE = ITEMS.register("ender_tentacle", EnderTentacleItem::new);
    public static final RegistryObject<ClimbingPickItem> CLIMBING_PICK = ITEMS.register("climbing_pick", () -> new ClimbingPickItem(false));
    public static final RegistryObject<ClimbingPickItem> JELLY_PICK = ITEMS.register("jelly_pick", () -> new ClimbingPickItem(true));
    static {
        ITEMS.register(WALLBORE_CONSTRUCTOR.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(WALLBORE_CONSTRUCTOR.get(), new net.minecraft.world.item.Item.Properties())); ITEMS.register(SUSPICIOUS_SAFE.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(SUSPICIOUS_SAFE.get(), new net.minecraft.world.item.Item.Properties())); ITEMS.register(STORM_BATTERY.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(STORM_BATTERY.get(), new net.minecraft.world.item.Item.Properties()));
        ITEMS.register("lab_machinist_spawn_egg", () -> new ForgeSpawnEggItem(LAB_MACHINIST, -1, -1, new Item.Properties()));
        for (var page : LabPage.values()) PAGES.put(page, MENUS.register(page.id, () -> IForgeMenuType.create((id, inventory, data) -> new LabMenu(page, id, inventory, data.readVarInt(), data.readUUID(), data.readBlockPos(), data.readUtf(), data.readUtf(), data.readVarInt()))));
    }
    private LabContent() { }
    public static ResourceLocation id(String path) { return new ResourceLocation(ThermalShockReforged.MOD_ID, path); }
    public static MenuType<LabMenu> menu(LabPage page) { return PAGES.get(page).get(); }
    public static boolean open(ServerPlayer player, LabMachinistEntity npc, BlockPos anchor, LabPage page) {
        if (npc == null || !npc.isAlive() || npc.getLevel() != player.getLevel() || player.distanceToSqr(npc) > 64) return false;
        return open(player, npc.getId(), npc.getUUID(), anchor, "", page);
    }
    public static boolean openBlock(ServerPlayer player, BlockPos anchor, LabPage page) {
        if (!player.getLevel().hasChunkAt(anchor) || player.distanceToSqr(anchor.getX() + .5, anchor.getY() + .5, anchor.getZ() + .5) > 64) return false;
        var block = player.getLevel().getBlockState(anchor).getBlock();
        if (!(block == ASSEMBLER.get() && (page == LabPage.ASSEMBLY && QoMenu.completed(player, "icebreaker_1") || page == LabPage.ASSEMBLER_TOUCH)) && !(block == SUSPICIOUS_SAFE.get() && page == LabPage.SAFE_1) && !(block == STORM_BATTERY.get() && page == LabPage.SAFE_2)) return false;
        return open(player, -1, new UUID(0, 0), anchor, net.minecraft.core.Registry.BLOCK.getKey(block).toString(), page);
    }
    private static boolean open(ServerPlayer player, int npcId, UUID npcUuid, BlockPos anchor, String blockId, LabPage page) {
        var fixed = anchor.immutable();
        boolean continuing = player.containerMenu instanceof LabMenu old && (npcId >= 0 ? old.npcUuid.equals(npcUuid) : old.npcId < 0 && old.anchor.equals(fixed));
        String sound = player.containerMenu instanceof LabMenu old ? old.page.sound : player.containerMenu instanceof QoMenu previousQo ? previousQo.page.sound : "qo_main_speak";
        int intro = page == LabPage.MAIN ? 1 + player.getRandom().nextInt(2) : 0;
        var provider = new com.hp.thermalshockreforged.backport.MenuOpener.Dialogue() {
            @Override public Component getDisplayName() { return Component.literal(page.title); }
            @Override public AbstractContainerMenu createMenu(int id, Inventory inventory, Player owner) { return new LabMenu(page, id, inventory, npcId, npcUuid, fixed, blockId, sound, intro); }
            @Override public boolean shouldTriggerClientSideContainerClosingOnOpen() { return !continuing; }
        };
        return com.hp.thermalshockreforged.backport.MenuOpener.open(player, provider, data -> { data.writeVarInt(npcId); data.writeUUID(npcUuid); data.writeBlockPos(fixed); data.writeUtf(blockId); data.writeUtf(sound); data.writeVarInt(intro); }).isPresent();
    }
    public static void register(IEventBus bus) { TYPES.register(bus); ITEMS.register(bus); BLOCKS.register(bus); ENTITIES.register(bus); MENUS.register(bus); bus.addListener(LabContent::attributes);  }
    private static void attributes(EntityAttributeCreationEvent event) { event.put(LAB_MACHINIST.get(), LabMachinistEntity.createAttributes().build()); }

}
