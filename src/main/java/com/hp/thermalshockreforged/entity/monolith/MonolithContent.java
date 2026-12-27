package com.hp.thermalshockreforged.entity.monolith;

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

public final class MonolithContent {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<EntityType<MonolithEntity>> ACTIVE = TYPES.register("monolith", () -> EntityType.Builder.of(MonolithEntity::new, MobCategory.MONSTER).sized(1.2F, 7.6F).fireImmune().setShouldReceiveVelocityUpdates(true).clientTrackingRange(128).updateInterval(3).build(id("monolith").toString()));
    public static final RegistryObject<EntityType<DormantMonolithEntity>> DORMANT = TYPES.register("dormant_monolith", () -> EntityType.Builder.of(DormantMonolithEntity::new, MobCategory.AMBIENT).sized(.8F, 7.6F).fireImmune().setShouldReceiveVelocityUpdates(true).clientTrackingRange(128).updateInterval(3).build(id("dormant_monolith").toString()));
    public static final RegistryObject<EntityType<MonolithTaskEntity>> TASK = TYPES.register("monolith_task", () -> EntityType.Builder.<MonolithTaskEntity>of(MonolithTaskEntity::new, MobCategory.MISC).sized(.01F, .01F).noSummon().fireImmune().clientTrackingRange(0).updateInterval(20).build(id("monolith_task").toString()));
    static { ITEMS.register("dormant_monolith_spawn_egg", () -> new ForgeSpawnEggItem(DORMANT, -1, -1, new Item.Properties())); }
    public static ResourceLocation id(String path) { return new ResourceLocation(ThermalShockReforged.MOD_ID, path); }
    public static void register(IEventBus bus) { TYPES.register(bus); ITEMS.register(bus); bus.addListener(MonolithContent::attributes); MinecraftForge.EVENT_BUS.addListener(MonolithContent::attack); }
    private static void attributes(EntityAttributeCreationEvent event) { event.put(ACTIVE.get(), MonolithBaseEntity.createAttributes(false).build()); event.put(DORMANT.get(), MonolithBaseEntity.createAttributes(true).build()); }
    private static void attack(AttackAttemptEvent event) { if (!event.getEntity().getLevel().isClientSide && event.getSource().getEntity() instanceof MonolithEntity owner) { event.setCanceled(true); owner.beginAttack(event.getEntity()); } }
    private MonolithContent() { }
}
