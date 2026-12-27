package com.hp.thermalshockreforged.entity.titans;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.combat.AttackAttemptEvent;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public final class TitanContent {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    private static final TagKey<EntityType<?>> SKELETITAN_TAG = TagKey.create(Registry.ENTITY_TYPE_REGISTRY, new ResourceLocation(ThermalShockReforged.MOD_ID, "skeletitan"));
    public static final RegistryObject<EntityType<SkeletalTitanEntity>> SKELETITAN = titan(SkeletalTitanEntity.Kind.SKELETITAN);
    public static final RegistryObject<EntityType<SkeletalTitanEntity>> FROST_TITAN = titan(SkeletalTitanEntity.Kind.FROST);
    public static final RegistryObject<EntityType<SkeletalTitanEntity>> MANTLETITAN = titan(SkeletalTitanEntity.Kind.MANTLE);
    public static final RegistryObject<EntityType<TitanSwingEntity>> SWING = TYPES.register("titan_swing", () -> EntityType.Builder.<TitanSwingEntity>of(TitanSwingEntity::new, MobCategory.MISC)
        .sized(.01F, .01F).noSummon().clientTrackingRange(0).updateInterval(20).build(ThermalShockReforged.MOD_ID + ":titan_swing"));

    private static RegistryObject<EntityType<SkeletalTitanEntity>> titan(SkeletalTitanEntity.Kind kind) {
        var type = TYPES.register(kind.id(), () -> EntityType.Builder.<SkeletalTitanEntity>of((entityType, level) -> new SkeletalTitanEntity(entityType, level, kind), MobCategory.MONSTER)
            .sized(1, 2.5F).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build(ThermalShockReforged.MOD_ID + ":" + kind.id()));
        ITEMS.register(kind.id() + "_spawn_egg", () -> new ForgeSpawnEggItem(type, -1, -1, new net.minecraft.world.item.Item.Properties()));
        return type;
    }

    public static void register(IEventBus bus) {
        TYPES.register(bus);
        ITEMS.register(bus);
        bus.addListener(TitanContent::attributes);
        bus.addListener(TitanContent::placements);
        MinecraftForge.EVENT_BUS.addListener(TitanContent::attack);
    }

    private static void attack(AttackAttemptEvent event) {
        if (event.getSource().getEntity() instanceof SkeletalTitanEntity titan && titan.getType().is(SKELETITAN_TAG)) {
            event.setCanceled(true);
            titan.beginAttack(event.getEntity());
        }
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(SKELETITAN.get(), SkeletalTitanEntity.createAttributes(SkeletalTitanEntity.Kind.SKELETITAN).build());
        event.put(FROST_TITAN.get(), SkeletalTitanEntity.createAttributes(SkeletalTitanEntity.Kind.FROST).build());
        event.put(MANTLETITAN.get(), SkeletalTitanEntity.createAttributes(SkeletalTitanEntity.Kind.MANTLE).build());
    }

    private static void placements(SpawnPlacementRegisterEvent event) {
        event.register(SKELETITAN.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            (type, level, reason, pos, random) -> level.getDifficulty() != Difficulty.PEACEFUL && Monster.isDarkEnoughToSpawn(level, pos, random) && Mob.checkMobSpawnRules(type, level, reason, pos, random),
            SpawnPlacementRegisterEvent.Operation.REPLACE);
    }

    private TitanContent() { }
}
