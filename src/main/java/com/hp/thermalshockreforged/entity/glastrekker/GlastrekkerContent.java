package com.hp.thermalshockreforged.entity.glastrekker;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.combat.AttackAttemptEvent;
import net.minecraft.core.Registry;
import net.minecraft.sounds.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.*;
import net.minecraftforge.event.entity.*;
import net.minecraftforge.registries.*;

public final class GlastrekkerContent {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.BLOCKS, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<EntityType<GlastrekkerEntity>> GLASTREKKER = entity("glastrekker", false);
    public static final RegistryObject<EntityType<GlastrekkerEntity>> ARMOURED_GLASTREKKER = entity("armoured_glastrekker", true);
    public static final RegistryObject<GlastrekkerEggBlock> EGG = BLOCKS.register("glastrekker_egg", GlastrekkerEggBlock::new);
    private static RegistryObject<EntityType<GlastrekkerEntity>> entity(String id, boolean armored) {
        return TYPES.register(id, () -> EntityType.Builder.<GlastrekkerEntity>of((type, level) -> new GlastrekkerEntity(type, level, armored), armored ? MobCategory.MONSTER : MobCategory.WATER_CREATURE)
            .sized(2, 6.2F).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build(ThermalShockReforged.MOD_ID + ":" + id));
    }
    public static void register(IEventBus bus) {
        ITEMS.register(EGG.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(EGG.get(), new net.minecraft.world.item.Item.Properties()));
        ITEMS.register("glastrekker_spawn_egg", () -> new ForgeSpawnEggItem(GLASTREKKER, -1, -1, new Item.Properties()));
        TYPES.register(bus); ITEMS.register(bus); BLOCKS.register(bus);
        bus.addListener(GlastrekkerContent::attributes);
        bus.addListener(GlastrekkerContent::placements);
        MinecraftForge.EVENT_BUS.addListener(GlastrekkerContent::attack);
    }
    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(GLASTREKKER.get(), GlastrekkerEntity.attributes(false).build());
        event.put(ARMOURED_GLASTREKKER.get(), GlastrekkerEntity.attributes(true).build());
    }
    private static void placements(SpawnPlacementRegisterEvent event) {
        event.register(GLASTREKKER.get(), SpawnPlacements.Type.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            (type, level, reason, pos, random) -> level.getBlockState(pos).is(Blocks.WATER) && level.getBlockState(pos.above()).is(Blocks.WATER), SpawnPlacementRegisterEvent.Operation.REPLACE);
    }
    private static void attack(AttackAttemptEvent event) {
        if (event.getEntity() instanceof GlastrekkerEntity entity && !entity.armored() && event.getSource().getDirectEntity() != null && event.getSource().getDirectEntity().getY() < entity.getY() + 4) {
            event.setCanceled(true);
            if (!entity.getLevel().isClientSide) entity.getLevel().playSound(null, entity.blockPosition(), SoundEvents.BASALT_BREAK, SoundSource.NEUTRAL, 1, 1);
        }
    }
    private GlastrekkerContent() { }
}
