package com.hp.thermalshockreforged.entity.beetles;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.combat.AttackAttemptEvent;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.*;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.registries.*;

public final class BeetleContent {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<EntityType<BeetleCrasherEntity>> CRASHER = TYPES.register("beetle_crasher", () -> EntityType.Builder.of(BeetleCrasherEntity::new, MobCategory.MONSTER).sized(2, 1.8F).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build(id("beetle_crasher").toString()));
    public static final RegistryObject<EntityType<BeetleThrasherEntity>> THRASHER = TYPES.register("beetle_thrasher", () -> EntityType.Builder.of(BeetleThrasherEntity::new, MobCategory.MONSTER).sized(.8F, 2.3F).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build(id("beetle_thrasher").toString()));
    public static final RegistryObject<EntityType<DormantBeetleCrasherEntity>> DORMANT = TYPES.register("dormant_beetle_crasher", () -> EntityType.Builder.of(DormantBeetleCrasherEntity::new, MobCategory.AMBIENT).sized(0, 0).fireImmune().setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build(id("dormant_beetle_crasher").toString()));
    public static final RegistryObject<EntityType<BeetleAttackEntity>> ATTACK = TYPES.register("beetle_attack", () -> EntityType.Builder.<BeetleAttackEntity>of(BeetleAttackEntity::new, MobCategory.MISC).sized(.01F, .01F).noSummon().fireImmune().clientTrackingRange(0).updateInterval(20).build(id("beetle_attack").toString()));
    static {
        ITEMS.register("beetle_crasher_spawn_egg", () -> new ForgeSpawnEggItem(CRASHER, -1, -1, new Item.Properties()));
        ITEMS.register("beetle_thrasher_spawn_egg", () -> new ForgeSpawnEggItem(THRASHER, -1, -1, new Item.Properties()));
    }
    public static ResourceLocation id(String path) { return new ResourceLocation(ThermalShockReforged.MOD_ID, path); }
    public static void register(IEventBus bus) { TYPES.register(bus); ITEMS.register(bus); bus.addListener(BeetleContent::attributes); MinecraftForge.EVENT_BUS.addListener(BeetleContent::attack); }
    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(CRASHER.get(), BeetleCombatEntity.createAttributes(false).build());
        event.put(THRASHER.get(), BeetleCombatEntity.createAttributes(true).build());
        event.put(DORMANT.get(), DormantBeetleCrasherEntity.createAttributes().build());
    }
    private static void attack(AttackAttemptEvent event) {
        if (!event.getEntity().getLevel().isClientSide && event.getSource().getEntity() instanceof BeetleCombatEntity owner) { event.setCanceled(true); owner.beginAttack(event.getEntity()); }
    }
    private BeetleContent() { }
}
