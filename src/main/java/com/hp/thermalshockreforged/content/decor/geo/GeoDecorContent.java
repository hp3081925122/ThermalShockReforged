package com.hp.thermalshockreforged.content.decor.geo;

import com.hp.thermalshockreforged.ThermalShockReforged;
import java.util.EnumMap;
import java.util.Map;
import java.util.List;
import java.util.stream.IntStream;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.*;
import net.neoforged.neoforge.registries.*;

public final class GeoDecorContent {
    private static final DeferredRegister.Blocks BLOCKS = com.hp.thermalshockreforged.ModRegistration.blocks(ThermalShockReforged.MOD_ID);
    private static final DeferredRegister.Items ITEMS = com.hp.thermalshockreforged.ModRegistration.items(ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registries.PARTICLE_TYPE, ThermalShockReforged.MOD_ID);
    public static final List<DeferredHolder<ParticleType<?>, SimpleParticleType>> HOLOGRAM_PARTICLES = IntStream.rangeClosed(1, 5).mapToObj(index -> PARTICLES.register("holo_" + index, () -> new SimpleParticleType(false))).toList();
    private static final Map<GeoDecorKind, DeferredBlock<GeoDecorBlock>> BLOCK_VALUES = new EnumMap<>(GeoDecorKind.class);
    private static final Map<GeoDecorKind, DeferredItem<GeoDecorItem>> ITEM_VALUES = new EnumMap<>(GeoDecorKind.class);
    private static final Map<GeoDecorKind, DeferredHolder<BlockEntityType<?>, BlockEntityType<GeoDecorBlockEntity>>> ENTITY_VALUES = new EnumMap<>(GeoDecorKind.class);
    public static final DeferredBlock<DecorPartBlock> DECOR_PART = BLOCKS.register("decor_part", DecorPartBlock::new);
    public static final DeferredBlock<JellercelCollisionBlock> JELLERCEL_COLLISION = BLOCKS.register("large_jellercell_collision", JellercelCollisionBlock::new);
    public static final DeferredBlock<HologramConstructorBlock> HOLOGRAM_CONSTRUCTOR = BLOCKS.register("hologram_constructor", HologramConstructorBlock::new);
    static {
        ITEMS.registerSimpleBlockItem(JELLERCEL_COLLISION);
        ITEMS.registerSimpleBlockItem(HOLOGRAM_CONSTRUCTOR);
        for (GeoDecorKind kind : GeoDecorKind.values()) {
            DeferredBlock<GeoDecorBlock> block = BLOCKS.register(kind.id, () -> switch (kind) {
                case SHALE_PILLAR, SHALE_PILLAR_VAR_2, SHALE_PILLAR_VAR_3, SHALE_PILLAR_VAR_4, SHALE_PILLAR_VAR_5, SHALE_PILLAR_VAR_6, SHALE_PILLAR_VAR_7, SHALE_PILLAR_VAR_8 -> new ShalePillarBlock(kind);
                case FRIGID_ALTAR, FERROUS_ALTAR -> new AltarBlock(kind);
                case PHOBOTITE_OUTCROP, PHOBOTITE_MANTLE_OUTCROP -> new PhobotiteOutcropBlock(kind);
                case PYLON_CORE -> new PylonCoreBlock();
                case PYROGENIC_PYLON_CORE -> new PyrogenicPylonCoreBlock();
                case SPIRE_BLOOM, LARGE_SPIDER_LILY -> new GeoFlowerBlock(kind);
                case SPIDER_LILIES -> new SpiderLiliesBlock();
                case JELLERCEL -> new JellercelBlock(kind);
                case LARGE_JELLERCEL -> new LargeJellercelBlock();
                case SURGE_PYLON -> new SurgePylonBlock();
                case THERMA_DEV_PLUSH -> new ThermaDevPlushBlock();
                case FERRO_CAKE -> new FerroCakeBlock();
                case BRIMSTONE_CAKE -> new BrimstoneCakeBlock();
                case LUNAR_PANEL -> new LunarPanelBlock();
                case HOLOGRAM_MONITOR -> new HologramMonitorBlock();
                case ICEBREAKER -> new com.hp.thermalshockreforged.content.icebreaker.IcebreakerBlock();
                case BOTTLE_OF_STARLIGHT, BOTTLE_OF_LUNARLIGHT -> new StarlightBottleBlock(kind);
                case RINTHIUM_BUTTON, RINTHIUM_LEVER -> new KeystonePuzzleBlock.Directional(kind);
                case INACTIVE_KEYSTONE_PEDESTAL -> new KeystonePuzzleBlock(kind);
                case KEYSTONE_PEDESTAL -> new KeystonePuzzleBlock.Pedestal();
                case CIVILIAN -> new DialogueBlock.Civilian();
                case RUSTY_RADIO -> new DialogueBlock(kind);
                case CAPSULE -> new CapsuleBlock();
                case ATLAS -> new com.hp.thermalshockreforged.content.atlas.AtlasBlock();
                case DESK_DIRECTOR -> new DeskDirectorBlock();
                case FABRICATOR -> new FabricatorBlock();
                case EXTRACTOR -> new com.hp.thermalshockreforged.content.machines.ExtractorBlock();
                case GRAND_BLASPHEMER -> new GrandBlasphemerBlock();
                case CRYONIC_CACHE, SUPER_CRYONIC_CACHE -> new CryonicCacheBlock(kind);
                case ENCHANTED_CACHE -> new EnchantedCacheBlock();
                case SHALE_POT -> new ShalePotBlock();
                case PATHIOLITE_OUTCROP -> new PathioliteOutcropBlock();
                case SUSPICIOUS_CAVEBLOOMER -> new SuspiciousCavebloomerBlock();
                case CRYONIC_LAMP, GLAUKO_BLOOM -> new GeoDecorBlock.Waterlogged(kind);
                case STATUE_OF_LITANY, ITTY_BITTY, GUNNER_TROPHY, BURNER_TROPHY, CAVEBLOOMER_TROPHY, SOPEL_TROPHY, CRYSTAL_SOPEL_TROPHY, AMALGEL_TROPHY, WORLD_TOUR_TROPHY -> new GeoDecorBlock.Directional(kind);
                default -> new GeoDecorBlock(kind);
            });
            BLOCK_VALUES.put(kind, block);
            ITEM_VALUES.put(kind, ITEMS.register(kind.id, () -> new GeoDecorItem(block.get(), kind, com.hp.thermalshockreforged.ModRegistration.item())));
            ENTITY_VALUES.put(kind, ENTITIES.register(kind.id, () -> new BlockEntityType<GeoDecorBlockEntity>((pos, state) -> switch (kind) { case GRAND_BLASPHEMER -> new GrandBlasphemerBlockEntity(pos, state); case SUSPICIOUS_CAVEBLOOMER -> new SuspiciousCavebloomerBlockEntity(pos, state); case ENCHANTED_CACHE, CRYONIC_CACHE, SUPER_CRYONIC_CACHE -> new CacheBlockEntity(kind, pos, state); case ICEBREAKER -> new com.hp.thermalshockreforged.content.icebreaker.IcebreakerBlockEntity(pos, state); default -> new GeoDecorBlockEntity(kind, pos, state); }, block.get())));
        }
    }
    public static GeoDecorBlock block(GeoDecorKind kind) { return BLOCK_VALUES.get(kind).get(); }
    public static GeoDecorItem item(GeoDecorKind kind) { return ITEM_VALUES.get(kind).get(); }
    public static BlockEntityType<GeoDecorBlockEntity> entity(GeoDecorKind kind) { return ENTITY_VALUES.get(kind).get(); }
    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        ENTITIES.register(bus);
        PARTICLES.register(bus);
        BrimstoneCakeConsumption.register(bus);
        bus.addListener(GeoDecorContent::capabilities);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(WorldTourRedemption::commands);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(WorldTourRedemption::clonePlayer);
    }
    private static void capabilities(RegisterCapabilitiesEvent event) {
        for (var type : ENTITY_VALUES.values()) event.registerBlockEntity(Capabilities.Item.BLOCK, type.get(), (entity, side) -> entity.itemHandler(side));
    }
}
