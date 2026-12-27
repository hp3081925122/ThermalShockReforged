package com.hp.thermalshockreforged.entity.squall;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.world.WorldProgressData;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public final class SquallContent {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.core.particles.ParticleType<?>> PARTICLES = DeferredRegister.create(Registry.PARTICLE_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<EntityType<SquallEntity>> SQUALL = TYPES.register("squall", () -> EntityType.Builder.of(SquallEntity::new, MobCategory.MONSTER).sized(.6F, 1.8F).fireImmune().setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build(id("squall").toString()));
    public static final RegistryObject<SimpleParticleType> SMOKE = PARTICLES.register("squall_smoke", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> WISP = PARTICLES.register("squall_wisp", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> MARK = PARTICLES.register("squall_mark", () -> new SimpleParticleType(true));
    public static final RegistryObject<SimpleParticleType> BURST = PARTICLES.register("squall_burst", () -> new SimpleParticleType(true));
    public static final RegistryObject<SimpleParticleType> BOLT = PARTICLES.register("squall_bolt", () -> new SimpleParticleType(true));
    static { ITEMS.register("squall_spawn_egg", () -> new ForgeSpawnEggItem(SQUALL, -1, -1, new Item.Properties())); }
    public static ResourceLocation id(String path) { return new ResourceLocation(ThermalShockReforged.MOD_ID, path); }
    public static void register(IEventBus bus) {
        TYPES.register(bus);
        ITEMS.register(bus);
        PARTICLES.register(bus);
        bus.addListener(SquallContent::attributes);
        bus.addListener(SquallContent::placements);
    }
    private static void attributes(EntityAttributeCreationEvent event) { event.put(SQUALL.get(), SquallEntity.createAttributes().build()); }
    private static void placements(SpawnPlacementRegisterEvent event) {
        event.register(SQUALL.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            (type, level, reason, pos, random) -> WorldProgressData.forGeneration(level.getLevel()).squallSpawn() && (level.getLevelData().isThundering() || level.getLevelData().isRaining()) && pos.getY() >= 70,
            SpawnPlacementRegisterEvent.Operation.REPLACE);
    }
    private SquallContent() { }
}
