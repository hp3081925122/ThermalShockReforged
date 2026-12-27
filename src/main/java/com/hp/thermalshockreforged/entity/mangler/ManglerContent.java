package com.hp.thermalshockreforged.entity.mangler;

import com.hp.thermalshockreforged.entity.attack.BossDeathEffectEntity;

import java.util.Comparator;
import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.combat.AttackAttemptEvent;
import net.minecraft.core.Registry;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.*;
import net.minecraftforge.event.entity.*;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.registries.*;

public final class ManglerContent {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<EntityType<ManglerEntity>> MANGLER = TYPES.register("mangler", () -> EntityType.Builder.of(ManglerEntity::new, MobCategory.AMBIENT).fireImmune().sized(0.9F, 0.8F).clientTrackingRange(64).updateInterval(3).build("thermal_shock_reforged:mangler"));
    public static final RegistryObject<EntityType<SummonedManglerEntity>> SUMMONED_MANGLER = TYPES.register("summoned_mangler", () -> EntityType.Builder.of(SummonedManglerEntity::new, MobCategory.AMBIENT).sized(0.9F, 0.8F).clientTrackingRange(64).updateInterval(3).build("thermal_shock_reforged:summoned_mangler"));
    public static final RegistryObject<EntityType<HeraldEntity>> HERALD = TYPES.register("herald", () -> EntityType.Builder.of(HeraldEntity::new, MobCategory.MONSTER).fireImmune().sized(2.1F, 7.6F).clientTrackingRange(64).updateInterval(3).build("thermal_shock_reforged:herald"));
    public static final RegistryObject<EntityType<BossDeathEffectEntity>> HERALD_DEATH_EFFECT = TYPES.register("herald_death_effect", () -> EntityType.Builder.<BossDeathEffectEntity>of(BossDeathEffectEntity::new, MobCategory.MISC).sized(0.01F, 0.01F).clientTrackingRange(64).updateInterval(20).build("thermal_shock_reforged:herald_death_effect"));
    static {
        ITEMS.register("mangler_spawn_egg", () -> new ForgeSpawnEggItem(MANGLER, -1, -1, new Item.Properties()));
        ITEMS.register("summoned_mangler_spawn_egg", () -> new ForgeSpawnEggItem(SUMMONED_MANGLER, -9632219, -65536, new Item.Properties()));
        ITEMS.register("herald_spawn_egg", () -> new ForgeSpawnEggItem(HERALD, -1, -1, new Item.Properties()));
    }
    private ManglerContent() { }
    public static void register(IEventBus bus) { TYPES.register(bus); ITEMS.register(bus); bus.addListener(ManglerContent::attributes); bus.addListener(ManglerContent::placements); MinecraftForge.EVENT_BUS.addListener(ManglerContent::attack); MinecraftForge.EVENT_BUS.addListener(ManglerContent::damaged); MinecraftForge.EVENT_BUS.addListener(ManglerContent::death); MinecraftForge.EVENT_BUS.addListener(ManglerContent::join); }
    private static void join(EntityJoinLevelEvent event) { if (event.getEntity() instanceof HeraldEntity herald) herald.applyConfiguredAttributes(); if (event.getEntity() instanceof SummonedManglerEntity child && event.getLevel() instanceof net.minecraft.server.level.ServerLevel server && child.expireIfDue(server)) event.setCanceled(true); }
    private static void attributes(EntityAttributeCreationEvent event) { event.put(MANGLER.get(), ManglerEntity.createAttributes(false).build()); event.put(SUMMONED_MANGLER.get(), ManglerEntity.createAttributes(true).build()); event.put(HERALD.get(), HeraldEntity.createAttributes().build()); }
    private static void placements(SpawnPlacementRegisterEvent event) { event.register(MANGLER.get(), SpawnPlacements.Type.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE); }
    private static void attack(AttackAttemptEvent event) { if (event.getSource().getEntity() instanceof ManglerEntity caster) { event.setCanceled(true); caster.boost(event.getEntity()); } }
    private static void damaged(LivingDamageEvent event) { if (event.getEntity() instanceof HeraldEntity herald && event.getAmount() > 0 && herald.isAlive()) herald.acceptedDamage(); }
    private static void death(LivingDeathEvent event) {
        var victim = event.getEntity(); if (victim.getLevel().isClientSide) return;
        var position = victim.position(); var heralds = victim.getLevel().getEntitiesOfClass(HeraldEntity.class, new AABB(position, position).inflate(8), candidate -> candidate.isAlive());
        heralds.sort(Comparator.comparingDouble(candidate -> candidate.distanceToSqr(position))); for (var herald : heralds) herald.siphon(victim);
    }
}
