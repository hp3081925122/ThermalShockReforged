package com.hp.thermalshockreforged.entity.snobol;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.*;
import net.minecraftforge.event.entity.*;
import com.hp.thermalshockreforged.combat.AttackAttemptEvent;
import net.minecraftforge.registries.*;

public final class SnobolContent {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registry.PARTICLE_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<EntityType<SnobolEntity>> SNOBOL = TYPES.register("snobol", () -> EntityType.Builder.of(SnobolEntity::new, MobCategory.AMBIENT).sized(0.7F, 0.7F).clientTrackingRange(64).updateInterval(3).build("thermal_shock_reforged:snobol"));
    public static final RegistryObject<EntityType<ExplosiveSnobolEntity>> EXPLOSIVE_SNOBOL = TYPES.register("explosive_snobol", () -> EntityType.Builder.of(ExplosiveSnobolEntity::new, MobCategory.AMBIENT).sized(0.7F, 0.7F).clientTrackingRange(64).updateInterval(3).build("thermal_shock_reforged:explosive_snobol"));
    public static final RegistryObject<EntityType<SiibolEntity>> SIIBOL = TYPES.register("siibol", () -> EntityType.Builder.of(SiibolEntity::new, MobCategory.MONSTER).sized(0.7F, 0.7F).clientTrackingRange(64).updateInterval(3).build("thermal_shock_reforged:siibol"));
    public static final RegistryObject<EntityType<SnobolBlastEntity>> BLAST = TYPES.register("snobol_blast", () -> EntityType.Builder.<SnobolBlastEntity>of(SnobolBlastEntity::new, MobCategory.MISC).sized(0.01F, 0.01F).fireImmune().clientTrackingRange(64).updateInterval(3).build("thermal_shock_reforged:snobol_blast"));
    public static final RegistryObject<SimpleParticleType> TOXIC_BUBBLE = PARTICLES.register("toxic_bubble", () -> new SimpleParticleType(false));
    public static final RegistryObject<Item> ANTITOXIN = ITEMS.register("antitoxin", AntitoxinItem::new);
    public static final RegistryObject<Item> BUCKET_OF_SIIBOL = ITEMS.register("bucket_of_siibol", BucketOfSiibolItem::new);

    static {
        ITEMS.register("snobol_spawn_egg", () -> new ForgeSpawnEggItem(SNOBOL, -1, -1, new Item.Properties()));
        ITEMS.register("explosive_snobol_spawn_egg", () -> new ForgeSpawnEggItem(EXPLOSIVE_SNOBOL, -1, -1, new Item.Properties()));
        ITEMS.register("siibol_spawn_egg", () -> new ForgeSpawnEggItem(SIIBOL, -1, -1, new Item.Properties()));
    }

    private SnobolContent() { }

    static void give(Player player, ItemStack stack) { if (!player.getInventory().add(stack)) player.drop(stack, false); }

    static boolean hasType(LivingEntity entity, String path) { return Registry.ENTITY_TYPE.getKey(entity.getType()).equals(new ResourceLocation(ThermalShockReforged.MOD_ID, path)); }

    public static void register(IEventBus bus) {
        TYPES.register(bus);
        ITEMS.register(bus);
        PARTICLES.register(bus);
        bus.addListener(SnobolContent::attributes);
        bus.addListener(SnobolContent::placements);
        MinecraftForge.EVENT_BUS.addListener(SnobolContent::incomingDamage);
    }

    private static void incomingDamage(AttackAttemptEvent event) {
        if (event.getSource().getEntity() instanceof SiibolEntity caster && !(event.getEntity() instanceof SiibolEntity)) {
            event.setCanceled(true);
            caster.beginCast(event.getEntity());
        }
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(SNOBOL.get(), SnobolEntity.createAttributes().build());
        event.put(EXPLOSIVE_SNOBOL.get(), ExplosiveSnobolEntity.createAttributes().build());
        event.put(SIIBOL.get(), SiibolEntity.createAttributes().build());
    }

    private static void placements(SpawnPlacementRegisterEvent event) {
        event.register(SNOBOL.get(), SpawnPlacements.Type.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (type, level, reason, pos, random) -> {
            var id = Registry.BLOCK.getKey(level.getBlockState(pos.below()).getBlock());
            return id.getNamespace().equals(ThermalShockReforged.MOD_ID)
                    && java.util.Set.of("snowy_shale", "grassy_shale", "snowy_cobalt", "snowy_sanctum_bricks").contains(id.getPath())
                    && level.canSeeSkyFromBelowWater(pos);
        }, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(SIIBOL.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (type, level, reason, pos, random) -> {
            var id = Registry.BLOCK.getKey(level.getBlockState(pos.below()).getBlock());
            return id.getNamespace().equals(ThermalShockReforged.MOD_ID) && id.getPath().equals("shale")
                    && level.getDifficulty() != net.minecraft.world.Difficulty.PEACEFUL && net.minecraft.world.entity.monster.Monster.isDarkEnoughToSpawn(level, pos, random);
        }, SpawnPlacementRegisterEvent.Operation.REPLACE);
    }
}
