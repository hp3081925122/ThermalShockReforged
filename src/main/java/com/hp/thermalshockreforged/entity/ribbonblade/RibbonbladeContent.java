package com.hp.thermalshockreforged.entity.ribbonblade;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.combat.AttackAttemptEvent;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.*;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.registries.*;

public final class RibbonbladeContent {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<EntityType<RibbonbladeGalvaniteEntity>> RIBBONBLADE = TYPES.register("ribbonblade_galvanite", () -> EntityType.Builder.of(RibbonbladeGalvaniteEntity::new, MobCategory.MONSTER).sized(.6F, 2F).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build(ThermalShockReforged.MOD_ID + ":ribbonblade_galvanite"));
    public static final RegistryObject<EntityType<RibbonbladeActionEntity>> ACTION = TYPES.register("ribbonblade_action_task", () -> EntityType.Builder.<RibbonbladeActionEntity>of(RibbonbladeActionEntity::new, MobCategory.MISC).noSummon().sized(.01F, .01F).clientTrackingRange(0).updateInterval(20).build(ThermalShockReforged.MOD_ID + ":ribbonblade_action_task"));
    public static ResourceLocation id(String path) { return new ResourceLocation(ThermalShockReforged.MOD_ID, path); }
    public static void register(IEventBus bus) { TYPES.register(bus); bus.addListener(RibbonbladeContent::attributes); MinecraftForge.EVENT_BUS.addListener(RibbonbladeContent::attack); MinecraftForge.EVENT_BUS.addListener(RibbonbladeContent::join); MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, RibbonbladeContent::damage); }
    private static void attributes(EntityAttributeCreationEvent event) { event.put(RIBBONBLADE.get(), RibbonbladeGalvaniteEntity.attributes().build()); }
    private static void join(EntityJoinLevelEvent event) { if (event.getLevel() instanceof ServerLevel && event.getEntity() instanceof RibbonbladeGalvaniteEntity entity) entity.applyConfiguredAttributes(); }
    private static void attack(AttackAttemptEvent event) { if (event.getSource().getEntity() instanceof RibbonbladeGalvaniteEntity caster) { event.setCanceled(true); caster.beginAttack(event.getEntity()); } }
    private static void damage(LivingDamageEvent event) { if (event.getEntity() instanceof RibbonbladeGalvaniteEntity caster && Float.isFinite(event.getAmount()) && event.getAmount() > 0) caster.reactToHit(); }
    private RibbonbladeContent() { }
}
