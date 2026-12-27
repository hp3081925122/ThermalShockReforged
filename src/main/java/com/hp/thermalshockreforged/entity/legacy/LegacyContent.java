package com.hp.thermalshockreforged.entity.legacy;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.core.Registry;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.resources.ResourceLocation;
import com.hp.thermalshockreforged.world.WorldProgressData;
import com.hp.thermalshockreforged.combat.AttackAttemptEvent;
import com.hp.thermalshockreforged.entity.orb.WhistlerNoteEntity;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Monster;
import net.minecraftforge.common.MinecraftForge;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public final class LegacyContent {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    private static final ResourceLocation MANTLESTONE = new ResourceLocation(ThermalShockReforged.MOD_ID, "mantlestone");
    public static final RegistryObject<EntityType<SolaEntity>> SOLA = TYPES.register("sola", () -> EntityType.Builder.of(SolaEntity::new, MobCategory.MONSTER).sized(.9F, .9F).setShouldReceiveVelocityUpdates(true).clientTrackingRange(16).updateInterval(3).fireImmune().build("thermal_shock_reforged:sola"));
    public static final RegistryObject<Item> SOLA_EGG = ITEMS.register("sola_spawn_egg", () -> new ForgeSpawnEggItem(SOLA, -1, -1, new Item.Properties()));
    public static final RegistryObject<EntityType<SpectreEntity>> SPECTRE = TYPES.register("spectre", () -> EntityType.Builder.of(SpectreEntity::new, MobCategory.MONSTER).sized(.8F, 1.7F).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build(ThermalShockReforged.MOD_ID + ":spectre"));
    public static final RegistryObject<Item> SPECTRE_EGG = ITEMS.register("spectre_spawn_egg", () -> new ForgeSpawnEggItem(SPECTRE, -1, -1, new Item.Properties()));
    public static final RegistryObject<EntityType<LilJellyEntity>> LIL_JELLY = TYPES.register("lil_jelly", () -> EntityType.Builder.of(LilJellyEntity::new, MobCategory.MONSTER).sized(.9F, 1.6F).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).fireImmune().build(ThermalShockReforged.MOD_ID + ":lil_jelly"));
    public static final RegistryObject<Item> AMALJELLY_CANISTER = ITEMS.register("amaljelly_canister", AmaljellyCanisterItem::new);
    private LegacyContent() { }
    public static void register(IEventBus bus) { TYPES.register(bus); ITEMS.register(bus); bus.addListener(LegacyContent::attributes); bus.addListener(LegacyContent::placements); MinecraftForge.EVENT_BUS.addListener(LegacyContent::attack); }
    private static void placements(SpawnPlacementRegisterEvent event) {
        event.register(SOLA.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (type, level, reason, pos, random) -> Registry.BLOCK.getKey(level.getBlockState(pos.below()).getBlock()).equals(MANTLESTONE) && WorldProgressData.forGeneration(level.getLevel()).altarUnlocked(), SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(SPECTRE.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (type, level, reason, pos, random) -> level.getDifficulty() != Difficulty.PEACEFUL && Monster.isDarkEnoughToSpawn(level, pos, random) && Mob.checkMobSpawnRules(type, level, reason, pos, random), SpawnPlacementRegisterEvent.Operation.REPLACE);
    }
    private static void attack(AttackAttemptEvent event) {
        if (event.getSource().getEntity() instanceof SpectreEntity spectre && !(event.getSource().getDirectEntity() instanceof WhistlerNoteEntity)) {
            event.setCanceled(true);
            spectre.beginAttack(event.getEntity());
        }
    }
    private static void attributes(EntityAttributeCreationEvent event) { event.put(SOLA.get(), SolaEntity.createAttributes().build()); event.put(SPECTRE.get(), SpectreEntity.createAttributes().build()); event.put(LIL_JELLY.get(), LilJellyEntity.createAttributes().build()); }
}
