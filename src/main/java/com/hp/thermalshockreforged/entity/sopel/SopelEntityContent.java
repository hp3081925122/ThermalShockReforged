package com.hp.thermalshockreforged.entity.sopel;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.combat.AttackAttemptEvent;
import net.minecraft.core.particles.*;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.*;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.registries.*;
import java.util.Set;
import com.hp.thermalshockreforged.world.WorldProgressData;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;

public final class SopelEntityContent {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registry.PARTICLE_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registry.MOB_EFFECT_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<MobEffect> VULNER = EFFECTS.register("vulner", () -> new MobEffect(MobEffectCategory.NEUTRAL, -1) {
        @Override public java.util.List<net.minecraft.world.item.ItemStack> getCurativeItems() { return new java.util.ArrayList<>(); }
    });

    public static final RegistryObject<EntityType<HighDirectorSopelEntity>> SOPEL = type("high_director_sopel", HighDirectorSopelEntity::new, .7F, 3, false);
    public static final RegistryObject<EntityType<HighDirectorSopelEntity>> DORMANT = type("dormant_sopel", HighDirectorSopelEntity::new, .7F, 3, true);
    public static final RegistryObject<EntityType<HighDirectorSopelEntity>> DOWNED = type("downed_sopel", HighDirectorSopelEntity::new, .7F, 3, true);
    public static final RegistryObject<EntityType<ServitorEntity>> SERVITOR = type("protoi_servitor", ServitorEntity::new, 2, 2, true);
    public static final RegistryObject<EntityType<ServitorEntity>> SUMMONED = type("summoned_servitor", ServitorEntity::new, 2, 2, true);
    public static final RegistryObject<EntityType<TracerOrbEntity>> TRACER = type("tracer_orb", TracerOrbEntity::new, .56F, .56F, true);
    public static final RegistryObject<EntityType<TracerOrbEntity>> SPEEDY = type("speedy_tracer_orb", TracerOrbEntity::new, .56F, .56F, true);
    public static final RegistryObject<EntityType<DownstrikeEntity>> BLUE = type("blue_downstrike_attack_entity", DownstrikeEntity::new, 1, 1, true);
    public static final RegistryObject<EntityType<DownstrikeEntity>> RED = type("red_downstrike_attack_entity", DownstrikeEntity::new, 1, 1, true);
    public static final RegistryObject<EntityType<DownstrikeEntity>> BIG = type("big_downstrike_attack_entity", DownstrikeEntity::new, 1, 1, true);
    public static final RegistryObject<SopelBossBoxItem> BOX = ITEMS.register("high_director_boss_box", SopelBossBoxItem::new);
    static {
        ITEMS.register("high_director_sopel_spawn_egg", () -> new ForgeSpawnEggItem(SOPEL, -1, -1, new Item.Properties()));
        ITEMS.register("protoi_servitor_spawn_egg", () -> new ForgeSpawnEggItem(SERVITOR, -1, -1, new Item.Properties()));
        ITEMS.register("summoned_servitor_spawn_egg", () -> new ForgeSpawnEggItem(SUMMONED, -10040065, -10040065, new Item.Properties()));
    }
    public static final RegistryObject<SimpleParticleType> FLAME = particle("sopel_flame", true);
    public static final RegistryObject<SimpleParticleType> WARNING = particle("vulner_sparkle", true);
    public static final RegistryObject<SimpleParticleType> BLUE_STRIKE = particle("blue_downstrike", true);
    public static final RegistryObject<SimpleParticleType> RED_STRIKE = particle("red_downstrike", true);
    public static final RegistryObject<SimpleParticleType> BIG_STRIKE = particle("big_downstrike", true);
    public static final RegistryObject<SimpleParticleType> FROST_SPIN = particle("frost_spin", false);
    public static final RegistryObject<SimpleParticleType> RED_SPIN = particle("red_spin", false);
    public static final RegistryObject<SimpleParticleType> BALL_BUST = particle("ball_bust", false);
    public static final RegistryObject<SimpleParticleType> SERVITOR_SPAWN = particle("servitor_spawn", false);
    public static final RegistryObject<SimpleParticleType> SERVITOR_DEATH = particle("servitor_death", false);
    public static final RegistryObject<SimpleParticleType> SERVITOR_DESPAWN = particle("servitor_despawn", false);

    private static RegistryObject<SimpleParticleType> particle(String path, boolean always) {
        return PARTICLES.register(path, () -> new SimpleParticleType(always));
    }
    private static <T extends Entity> RegistryObject<EntityType<T>> type(String path, EntityType.EntityFactory<T> factory, float width, float height, boolean fireproof) {
        boolean drone = path.endsWith("servitor");
        return TYPES.register(path, () -> {
            var builder = EntityType.Builder.of(factory, drone ? MobCategory.AMBIENT : MobCategory.MONSTER)
                    .sized(width, height).setShouldReceiveVelocityUpdates(true).clientTrackingRange(drone ? 32 : 64).updateInterval(3);
            if (fireproof) builder.fireImmune();
            return builder.build(id(path).toString());
        });
    }
    public static ResourceLocation id(String path) { return new ResourceLocation(ThermalShockReforged.MOD_ID, path); }
    public static void register(IEventBus bus) {
        TYPES.register(bus);
        ITEMS.register(bus);
        PARTICLES.register(bus);
        EFFECTS.register(bus);
        bus.addListener(SopelEntityContent::attributes);
        bus.addListener(SopelEntityContent::placements);
        MinecraftForge.EVENT_BUS.addListener(SopelEntityContent::attack);
        MinecraftForge.EVENT_BUS.addListener(SopelProgress::drops);
    }
    private static void attributes(EntityAttributeCreationEvent event) {
        var boss = HighDirectorSopelEntity.createAttributes().build();
        event.put(SOPEL.get(), boss);
        event.put(DOWNED.get(), boss);
        event.put(DORMANT.get(), boss);
        var drone = ServitorEntity.createAttributes().build();
        event.put(SERVITOR.get(), drone);
        event.put(SUMMONED.get(), drone);
        var orb = TracerOrbEntity.createAttributes().build();
        event.put(TRACER.get(), orb);
        event.put(SPEEDY.get(), orb);
        var strike = DownstrikeEntity.createAttributes().build();
        event.put(BLUE.get(), strike);
        event.put(RED.get(), strike);
        event.put(BIG.get(), strike);
    }
    private static void placements(SpawnPlacementRegisterEvent event) {
        for (var orb : java.util.List.of(TRACER, SPEEDY)) {
            event.register(orb.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    (type, level, reason, pos, random) -> pos.getY() >= 70 && level.getLevelData().isThundering()
                            && WorldProgressData.forGeneration(level.getLevel()).squallSpawn(),
                    SpawnPlacementRegisterEvent.Operation.REPLACE);
        }
        ThermalShockReforged.LOGGER.debug("Registered thunderstorm spawn rules for both tracer orb types");
    }
    private static void attack(AttackAttemptEvent event) {
        if (event.getSource().getDirectEntity() instanceof HighDirectorSopelEntity boss) {
            event.setCanceled(true);
            boss.startAttack(event.getEntity());
        } else if (event.getSource().getDirectEntity() instanceof ServitorEntity drone) {
            event.setCanceled(true);
            drone.startVolley(event.getEntity());
        }
    }
    public static boolean clearOwnerCooldown(LivingEntity living) {
        var data = living.getPersistentData();
        String key = "thermal_shock_reforged:SopelOwnerCooldown";
        if (living.getLevel().isClientSide || !data.contains(key)) return false;
        data.remove(key);
        return true;
    }
    private SopelEntityContent() { }
}
