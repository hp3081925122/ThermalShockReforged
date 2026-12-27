package com.hp.thermalshockreforged.entity.sootle;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.combat.AttackAttemptEvent;
import net.minecraft.core.Registry;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.*;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.registries.*;

public final class SootleContent {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<EntityType<SootleEntity>> SOOTLE = TYPES.register("sootle", () -> EntityType.Builder.of(SootleEntity::new, MobCategory.MONSTER).fireImmune().sized(0.6F, 1.8F).clientTrackingRange(64).updateInterval(3).build("thermal_shock_reforged:sootle"));
    public static final RegistryObject<EntityType<SootleIdleEntity>> SOOTLE_IDLE = TYPES.register("sootle_idle", () -> EntityType.Builder.of(SootleIdleEntity::new, MobCategory.MONSTER).fireImmune().sized(0.6F, 1.8F).clientTrackingRange(64).updateInterval(3).build("thermal_shock_reforged:sootle_idle"));
    static { ITEMS.register("sootle_spawn_egg", () -> new ForgeSpawnEggItem(SOOTLE, -1, -1, new Item.Properties())); }
    private SootleContent() { }
    public static void register(IEventBus bus) { TYPES.register(bus); ITEMS.register(bus); bus.addListener(SootleContent::attributes); MinecraftForge.EVENT_BUS.addListener(SootleContent::attackAttempt); }
    private static void attributes(EntityAttributeCreationEvent event) { event.put(SOOTLE.get(), AbstractSootleEntity.createAttributes().build()); event.put(SOOTLE_IDLE.get(), AbstractSootleEntity.createAttributes().build()); }
    private static void attackAttempt(AttackAttemptEvent event) {
        if (event.getSource().getEntity() instanceof SootleEntity active) { event.setCanceled(true); active.beginAttack(event.getEntity()); }
        else if (event.getSource().getEntity() instanceof SootleIdleEntity idle) { event.setCanceled(true); idle.beginConversion(10); }
    }
}
