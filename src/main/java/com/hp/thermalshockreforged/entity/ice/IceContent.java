package com.hp.thermalshockreforged.entity.ice;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.combat.AttackAttemptEvent;
import net.minecraft.core.Registry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.*;
import net.minecraftforge.event.entity.*;
import net.minecraftforge.registries.*;

public final class IceContent {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<EntityType<IceCreatureEntity>> FROSTILYTE_SOLDIER = creature("frostilyte_soldier", 0.6F, 1.7F);
    public static final RegistryObject<EntityType<IceCreatureEntity>> FROSTILYTE_CRYOMANCER = creature("frostilyte_cryomancer", 0.6F, 1.7F);
    public static final RegistryObject<EntityType<IceCreatureEntity>> ICIDRONE = creature("icidrone", 0.8F, 0.8F);
    public static final RegistryObject<EntityType<IceCreatureEntity>> ICIDROZERK = creature("icidrozerk", 1.8F, 2.2F);
    public static final RegistryObject<EntityType<IceBulletEntity>> ICE_BULLET = TYPES.register("ice_bullet", () -> EntityType.Builder.<IceBulletEntity>of(IceBulletEntity::new, MobCategory.MISC).sized(0.5F, 0.5F).clientTrackingRange(64).updateInterval(1).build(ThermalShockReforged.MOD_ID + ":ice_bullet"));
    public static final RegistryObject<EntityType<SoldierComboEntity>> SOLDIER_COMBO = TYPES.register("soldier_combo_task", () -> EntityType.Builder.<SoldierComboEntity>of(SoldierComboEntity::new, MobCategory.MISC).noSummon().sized(.01F, .01F).clientTrackingRange(0).updateInterval(20).build(ThermalShockReforged.MOD_ID + ":soldier_combo_task"));
    static {
        ITEMS.register("frostilyte_soldier_spawn_egg", () -> new ForgeSpawnEggItem(FROSTILYTE_SOLDIER, -1, -1, new Item.Properties()));
        ITEMS.register("frostilyte_cryomancer_spawn_egg", () -> new ForgeSpawnEggItem(FROSTILYTE_CRYOMANCER, -1, -1, new Item.Properties()));
        ITEMS.register("icidrone_spawn_egg", () -> new ForgeSpawnEggItem(ICIDRONE, -1, -1, new Item.Properties()));
        ITEMS.register("icidrozerk_spawn_egg", () -> new ForgeSpawnEggItem(ICIDROZERK, -1, -1, new Item.Properties()));
    }
    private IceContent() { }
    private static RegistryObject<EntityType<IceCreatureEntity>> creature(String id, float width, float height) {
        return TYPES.register(id, () -> EntityType.Builder.of(IceCreatureEntity::new, MobCategory.MONSTER).sized(width, height).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build(ThermalShockReforged.MOD_ID + ":" + id));
    }
    public static void register(IEventBus bus) { TYPES.register(bus); ITEMS.register(bus); bus.addListener(IceContent::attributes); MinecraftForge.EVENT_BUS.addListener(IceContent::attack); MinecraftForge.EVENT_BUS.addListener(IceContent::join); }
    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(FROSTILYTE_SOLDIER.get(), IceCreatureEntity.createAttributes(0).build());
        event.put(FROSTILYTE_CRYOMANCER.get(), IceCreatureEntity.createAttributes(1).build());
        event.put(ICIDRONE.get(), IceCreatureEntity.createAttributes(2).build());
        event.put(ICIDROZERK.get(), IceCreatureEntity.createAttributes(3).build());
    }
    private static void attack(AttackAttemptEvent event) { if (event.getSource().getEntity() instanceof IceCreatureEntity caster && caster.attackAttempt(event.getEntity())) event.setCanceled(true); }
    private static void join(EntityJoinLevelEvent event) { if (event.getLevel() instanceof ServerLevel && event.getEntity() instanceof IceCreatureEntity creature) creature.applyConfiguredAttributes(); }
}
