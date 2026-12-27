package com.hp.thermalshockreforged.entity.icesquad;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.core.Registry;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraft.world.item.BlockItem;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraft.server.level.ServerLevel;

public final class IceSquadContent {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.BLOCKS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registry.PARTICLE_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<SimpleParticleType> FOG_CLOUD = PARTICLES.register("fog_cloud", () -> new SimpleParticleType(true));
    public static final RegistryObject<SimpleParticleType> LOD_TRAIL = PARTICLES.register("lod_trail", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> LOD_MARK = PARTICLES.register("lod_mark", () -> new SimpleParticleType(true));
    public static final RegistryObject<SimpleParticleType> LOD_BURST = PARTICLES.register("lod_burst", () -> new SimpleParticleType(true));
    public static final RegistryObject<SimpleParticleType> LOD_SHELL = PARTICLES.register("lod_shell", () -> new SimpleParticleType(true));
    public static final RegistryObject<SimpleParticleType> LOD_PUFF = PARTICLES.register("lod_puff", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> POZAR_FLAME = PARTICLES.register("pozar_flame", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> POZAR_EMBER = PARTICLES.register("pozar_ember", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> POZAR_MARK = PARTICLES.register("pozar_mark", () -> new SimpleParticleType(true));
    public static final RegistryObject<SimpleParticleType> POZAR_BURST = PARTICLES.register("pozar_burst", () -> new SimpleParticleType(true));
    public static final RegistryObject<SimpleParticleType> LOD_CRACK = PARTICLES.register("lod_crack", () -> new SimpleParticleType(true));
    public static final RegistryObject<SimpleParticleType> LOD_SPIKE = PARTICLES.register("lod_spike", () -> new SimpleParticleType(true));
    public static final RegistryObject<SimpleParticleType> LOD_MINE = PARTICLES.register("lod_mine", () -> new SimpleParticleType(true));
    public static final RegistryObject<SimpleParticleType> POZAR_SHELL = PARTICLES.register("pozar_shell", () -> new SimpleParticleType(true));
    public static final RegistryObject<SimpleParticleType> POZAR_RING = PARTICLES.register("pozar_ring", () -> new SimpleParticleType(true));
    public static final RegistryObject<SimpleParticleType> POZAR_PILLAR = PARTICLES.register("pozar_pillar", () -> new SimpleParticleType(true));
    public static final RegistryObject<SimpleParticleType> THERMAL_BURST = PARTICLES.register("thermal_burst", () -> new SimpleParticleType(true));
    public static final RegistryObject<ThingamabobItem> THINGAMABOB = ITEMS.register("thingamabob", ThingamabobItem::new);
    public static final RegistryObject<EntityType<BlizzardDropPodEntity>> DROP_POD = TYPES.register("blizzard_drop_pod", () -> EntityType.Builder.of(BlizzardDropPodEntity::new, MobCategory.MONSTER).fireImmune().sized(2, 3.5F).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build(ThermalShockReforged.MOD_ID + ":blizzard_drop_pod"));
    public static final RegistryObject<EntityType<DeploymentTaskEntity>> DEPLOYMENT_TASK = TYPES.register("blizzard_deployment_task", () -> EntityType.Builder.of(DeploymentTaskEntity::new, MobCategory.MISC).noSummon().fireImmune().sized(0.01F, 0.01F).clientTrackingRange(0).updateInterval(20).build(ThermalShockReforged.MOD_ID + ":blizzard_deployment_task"));
    public static final RegistryObject<StriderConstructorBlock> STRIDER_CONSTRUCTOR = BLOCKS.register("icidrostrider_constructor", StriderConstructorBlock::new);
    public static final RegistryObject<BlockItem> STRIDER_CONSTRUCTOR_ITEM = ITEMS.register(STRIDER_CONSTRUCTOR.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(STRIDER_CONSTRUCTOR.get(), new net.minecraft.world.item.Item.Properties()));
    public static final RegistryObject<EntityType<BastionEntity>> GUNNER = TYPES.register("icidrogunner", () -> EntityType.Builder.of(BastionEntity::new, MobCategory.MONSTER).sized(2.5F, 3.5F).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build(ThermalShockReforged.MOD_ID + ":icidrogunner"));
    public static final RegistryObject<ForgeSpawnEggItem> GUNNER_EGG = ITEMS.register("icidrogunner_spawn_egg", () -> new ForgeSpawnEggItem(GUNNER, -1, -1, new Item.Properties()));
    public static final RegistryObject<EntityType<BastionEntity>> BURNER = TYPES.register("icidroburner", () -> EntityType.Builder.of(BastionEntity::new, MobCategory.MONSTER).sized(2.5F, 3.5F).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build(ThermalShockReforged.MOD_ID + ":icidroburner"));
    public static final RegistryObject<ForgeSpawnEggItem> BURNER_EGG = ITEMS.register("icidroburner_spawn_egg", () -> new ForgeSpawnEggItem(BURNER, -1, -1, new Item.Properties()));
    public static final RegistryObject<EntityType<IcidrostriderEntity>> STRIDER = TYPES.register("icidrostrider", () -> EntityType.Builder.of(IcidrostriderEntity::new, MobCategory.MONSTER).sized(1, 1.6F).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build(ThermalShockReforged.MOD_ID + ":icidrostrider"));
    public static final RegistryObject<EntityType<IcidrogruntEntity>> GRUNT = TYPES.register("icidrogrunt", () -> EntityType.Builder.of(IcidrogruntEntity::new, MobCategory.MONSTER).sized(0.6F, 1.6F).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build(ThermalShockReforged.MOD_ID + ":icidrogrunt"));
    public static final RegistryObject<ForgeSpawnEggItem> GRUNT_EGG = ITEMS.register("icidrogrunt_spawn_egg", () -> new ForgeSpawnEggItem(GRUNT, -1, -1, new Item.Properties()));
    public static final RegistryObject<EntityType<IceSquadProjectileEntity>> STRIDER_ATTACK = TYPES.register("strider_attack", () -> EntityType.Builder.<IceSquadProjectileEntity>of(IceSquadProjectileEntity::new, MobCategory.MISC).sized(.5F, .5F).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(1).build(ThermalShockReforged.MOD_ID + ":strider_attack"));
    public static final RegistryObject<EntityType<IceSquadProjectileEntity>> CRYONIC_PROJECTILE = TYPES.register("cryonic_projectile", () -> EntityType.Builder.<IceSquadProjectileEntity>of(IceSquadProjectileEntity::new, MobCategory.MISC).sized(.5F, .5F).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(1).build(ThermalShockReforged.MOD_ID + ":cryonic_projectile"));
    public static final RegistryObject<EntityType<IceSquadProjectileEntity>> ALT_CRYONIC_PROJECTILE = TYPES.register("alt_cryonic_projectile", () -> EntityType.Builder.<IceSquadProjectileEntity>of(IceSquadProjectileEntity::new, MobCategory.MISC).sized(.5F, .5F).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(1).build(ThermalShockReforged.MOD_ID + ":alt_cryonic_projectile"));
    public static final RegistryObject<EntityType<IceSquadProjectileEntity>> GUNNER_BULLET = TYPES.register("icidrogunner_bullet", () -> EntityType.Builder.<IceSquadProjectileEntity>of(IceSquadProjectileEntity::new, MobCategory.MISC).sized(.5F, .5F).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(1).build(ThermalShockReforged.MOD_ID + ":icidrogunner_bullet"));
    private IceSquadContent() { }
    public static void register(IEventBus bus) { TYPES.register(bus); BLOCKS.register(bus); ITEMS.register(bus); PARTICLES.register(bus); bus.addListener(IceSquadContent::attributes); bus.addListener(StriderFirePayload::register); MinecraftForge.EVENT_BUS.addListener(IceSquadContent::join); }
    private static void attributes(EntityAttributeCreationEvent event) { event.put(GRUNT.get(), IcidrogruntEntity.createAttributes().build()); event.put(STRIDER.get(), IcidrostriderEntity.createAttributes().build()); event.put(DROP_POD.get(), BlizzardDropPodEntity.createAttributes().build()); event.put(GUNNER.get(), BastionEntity.createAttributes(0).build()); event.put(BURNER.get(), BastionEntity.createAttributes(1).build()); }
    private static void join(EntityJoinLevelEvent event) { if (event.getLevel() instanceof ServerLevel) { if (event.getEntity() instanceof BastionEntity boss) boss.applyConfiguredAttributes(); else if (event.getEntity() instanceof BlizzardDropPodEntity pod) pod.applyConfiguredAttributes(); } }
}
