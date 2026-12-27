package com.hp.thermalshockreforged.entity.hunters;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.combat.AttackAttemptEvent;
import com.hp.thermalshockreforged.content.terrain.TerrainContent;
import net.minecraft.core.Registry;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.*;
import net.minecraftforge.event.entity.*;
import net.minecraftforge.registries.*;

public final class HuntersContent {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<EntityType<FrostilyteEntity>> FROSTILYTE = TYPES.register("frostilyte", () -> EntityType.Builder.of(FrostilyteEntity::new, MobCategory.MONSTER).sized(0.6F, 1.7F).clientTrackingRange(64).updateInterval(3).build("thermal_shock_reforged:frostilyte"));
    public static final RegistryObject<EntityType<RazorwingEntity>> RAZORWING = razorwing("razorwing");
    public static final RegistryObject<EntityType<RazorwingEntity>> RUBY_ARMOURED_RAZORWING = razorwing("ruby_armoured_razorwing");
    public static final RegistryObject<EntityType<RazorwingEntity>> BLOOD_ARMOURED_RAZORWING = razorwing("blood_armoured_razorwing");
    static {
        ITEMS.register("frostilyte_spawn_egg", () -> new ForgeSpawnEggItem(FROSTILYTE, -1, -1, new Item.Properties()));
        ITEMS.register("razorwing_spawn_egg", () -> new ForgeSpawnEggItem(RAZORWING, -1, -1, new Item.Properties()));
    }
    private HuntersContent() { }
    private static RegistryObject<EntityType<RazorwingEntity>> razorwing(String id) {
        return TYPES.register(id, () -> EntityType.Builder.of(RazorwingEntity::new, MobCategory.AMBIENT).sized(1, 2.2F).clientTrackingRange(64).updateInterval(3).build(ThermalShockReforged.MOD_ID + ":" + id));
    }
    public static void register(IEventBus bus) {
        TYPES.register(bus); ITEMS.register(bus); bus.addListener(HuntersContent::attributes); bus.addListener(HuntersContent::placements);
        MinecraftForge.EVENT_BUS.addListener(HuntersContent::attack);
    }
    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(FROSTILYTE.get(), FrostilyteEntity.createAttributes().build());
        event.put(RAZORWING.get(), RazorwingEntity.createAttributes(false).build());
        event.put(RUBY_ARMOURED_RAZORWING.get(), RazorwingEntity.createAttributes(true).build());
        event.put(BLOOD_ARMOURED_RAZORWING.get(), RazorwingEntity.createAttributes(true).build());
    }
    private static void placements(SpawnPlacementRegisterEvent event) {
        event.register(RAZORWING.get(), SpawnPlacements.Type.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (type, level, reason, pos, random) ->
                (level.getBlockState(pos.below()).is(TerrainContent.GRASSY_SHALE.get()) || level.getBlockState(pos.below()).is(TerrainContent.SNOWY_SHALE.get()))
                && level.canSeeSkyFromBelowWater(pos) && level instanceof Level world && world.isDay(), SpawnPlacementRegisterEvent.Operation.REPLACE);
    }
    private static void attack(AttackAttemptEvent event) {
        if (event.getSource().getEntity() instanceof FrostilyteEntity caster) { event.setCanceled(true); caster.startAttack(event.getEntity()); }
    }
}
