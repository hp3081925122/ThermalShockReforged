package com.hp.thermalshockreforged.entity.cavebloomer;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.entity.attack.AttackCarrierBody;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.Registry;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import com.hp.thermalshockreforged.combat.AttackAttemptEvent;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.registries.DeferredRegister;

public final class CavebloomerContent {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registry.PARTICLE_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<EntityType<CavebloomerBombEntity>> MORTAR_BOMB = TYPES.register("mortar_bomb", () -> EntityType.Builder.<CavebloomerBombEntity>of(CavebloomerBombEntity::new, MobCategory.MISC)
            .sized(0.5F, 0.5F).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(1).build(ThermalShockReforged.MOD_ID + ":mortar_bomb"));
    public static final RegistryObject<EntityType<CavebloomerBombEntity>> POISON_BOMB = TYPES.register("poison_bomb", () -> EntityType.Builder.<CavebloomerBombEntity>of(CavebloomerBombEntity::new, MobCategory.MISC)
            .sized(0.5F, 0.5F).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(1).build(ThermalShockReforged.MOD_ID + ":poison_bomb"));
    public static final RegistryObject<EntityType<CavebloomerImpactEntity>> SHOCK_IMPACT = TYPES.register("shock_attack_entity", () -> EntityType.Builder.of(CavebloomerImpactEntity::new, MobCategory.MONSTER)
            .sized(1, 1).fireImmune().setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build(ThermalShockReforged.MOD_ID + ":shock_attack_entity"));
    public static final RegistryObject<EntityType<CavebloomerImpactEntity>> POISON_IMPACT = TYPES.register("poison_attack_entity", () -> EntityType.Builder.of(CavebloomerImpactEntity::new, MobCategory.MONSTER)
            .sized(1, 1).fireImmune().setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build(ThermalShockReforged.MOD_ID + ":poison_attack_entity"));
    public static final RegistryObject<SimpleParticleType> SHOCK_ATTACK = PARTICLES.register("shock_attack", () -> new SimpleParticleType(true));
    public static final RegistryObject<SimpleParticleType> POISON_CLOUD = PARTICLES.register("poison_cloud", () -> new SimpleParticleType(true));
    public static final RegistryObject<SimpleParticleType> RED_ORB = PARTICLES.register("red_orb", () -> new SimpleParticleType(false));
    public static final RegistryObject<EntityType<BloomlingEntity>> BUDDING = TYPES.register("budding_bloomer", () -> EntityType.Builder.of(BloomlingEntity::new, MobCategory.MONSTER)
            .sized(1, 2.5F).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build(ThermalShockReforged.MOD_ID + ":budding_bloomer"));
    public static final RegistryObject<EntityType<BloomlingEntity>> DANDY = TYPES.register("dandybloomer", () -> EntityType.Builder.of(BloomlingEntity::new, MobCategory.MONSTER)
            .sized(1, 2.5F).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build(ThermalShockReforged.MOD_ID + ":dandybloomer"));
    public static final RegistryObject<EntityType<AngryCavebloomerEntity>> ANGRY = TYPES.register("angry_cavebloomer", () -> EntityType.Builder.of(AngryCavebloomerEntity::new, MobCategory.MONSTER)
            .sized(1, 4.5F).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build(ThermalShockReforged.MOD_ID + ":angry_cavebloomer"));
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<SimpleParticleType> NUKE_CLOUD = PARTICLES.register("nuke_cloud", () -> new SimpleParticleType(true));
    public static final RegistryObject<SimpleParticleType> RED_EXPLODE = PARTICLES.register("red_explode", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> MAGNETIC_BOOM = PARTICLES.register("magnetic_boom", () -> new SimpleParticleType(true));
    public static final RegistryObject<CavebloomerBossBoxItem> BOSS_BOX = ITEMS.register("angry_cavebloomer_boss_box", CavebloomerBossBoxItem::new);
    static {
        ITEMS.register("angry_cavebloomer_spawn_egg", () -> new ForgeSpawnEggItem(ANGRY, -1, -1, new Item.Properties()));
        ITEMS.register("budding_bloomer_spawn_egg", () -> new ForgeSpawnEggItem(BUDDING, -1, -1, new Item.Properties()));
        ITEMS.register("dandybloomer_spawn_egg", () -> new ForgeSpawnEggItem(DANDY, -1, -1, new Item.Properties()));
    }
    public static boolean isBoss(Entity entity) {
        var id = Registry.ENTITY_TYPE.getKey(entity.getType());
        return id.getNamespace().equals(ThermalShockReforged.MOD_ID) && id.getPath().equals("angry_cavebloomer");
    }
    private static void join(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof AngryCavebloomerEntity boss) boss.applyConfiguredAttributes();
        if (event.getEntity() instanceof BloomlingEntity bloom && event.getLevel() instanceof ServerLevel server && bloom.expireIfDue(server)) event.setCanceled(true);
    }
    private static void attack(AttackAttemptEvent event) {
        if (event.getSource().getEntity() instanceof BloomlingEntity bloom && !bloom.dandy() && bloom.getLevel() instanceof ServerLevel level && bloom.getRandom().nextDouble() < .2) {
            event.setCanceled(true);
            var look = bloom.getLookAngle();
            bloom.setDeltaMovement(look.x * 1.3, 1, look.z * 1.3);
            bloom.hasImpulse = true;
            level.playSound(null, bloom.blockPosition(), net.minecraft.sounds.SoundEvents.FIREWORK_ROCKET_LAUNCH, net.minecraft.sounds.SoundSource.HOSTILE, 1, 1);
            ThermalShockReforged.LOGGER.debug("Budding bloomer attack leap: caster={}, victim={}", bloom.getUUID(), event.getEntity().getUUID());
        }
        if (event.getSource().getEntity() != null && event.getSource().getDirectEntity() instanceof AngryCavebloomerEntity boss) {
            event.setCanceled(true); boss.beginAttack(event.getEntity());
        }
        if (event.getSource().getEntity() != null && event.getSource().getDirectEntity() instanceof BloomlingEntity bloom && bloom.dandy()) {
            event.setCanceled(true); bloom.beginVolley(event.getEntity());
        }
    }
    private CavebloomerContent() { }
    public static void register(IEventBus bus) { TYPES.register(bus); PARTICLES.register(bus); ITEMS.register(bus); bus.addListener(CavebloomerContent::attributes); MinecraftForge.EVENT_BUS.addListener(CavebloomerContent::attack); MinecraftForge.EVENT_BUS.addListener(CavebloomerContent::join); }
    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(ANGRY.get(), AngryCavebloomerEntity.createAttributes().build());
        event.put(BUDDING.get(), BloomlingEntity.createAttributes(false).build());
        event.put(DANDY.get(), BloomlingEntity.createAttributes(true).build());
        event.put(SHOCK_IMPACT.get(), AttackCarrierBody.createAttributes().build());
        event.put(POISON_IMPACT.get(), AttackCarrierBody.createAttributes().build());
    }
}
