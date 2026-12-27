package com.hp.thermalshockreforged.entity.huntress;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.combat.AttackAttemptEvent;
import com.hp.thermalshockreforged.content.npc.huntress.*;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.*;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.registries.*;

public final class HuntressContent {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<EntityType<HuntressBossEntity>> BOSS = TYPES.register("huntress_boss", () -> EntityType.Builder.of(HuntressBossEntity::new, MobCategory.MONSTER).sized(1.2F, 4.4F).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build(id("huntress_boss").toString()));
    public static final RegistryObject<EntityType<HuntressEntity>> NPC = TYPES.register("huntress", () -> EntityType.Builder.of(HuntressEntity::new, MobCategory.MONSTER).sized(1.2F, 4.4F).fireImmune().setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build(id("huntress").toString()));
    public static final RegistryObject<EntityType<HuntressTaskEntity>> TASK = TYPES.register("huntress_task", () -> EntityType.Builder.<HuntressTaskEntity>of(HuntressTaskEntity::new, MobCategory.MISC).sized(.01F, .01F).noSummon().fireImmune().clientTrackingRange(0).updateInterval(20).build(id("huntress_task").toString()));
    public static ResourceLocation id(String path) { return new ResourceLocation(ThermalShockReforged.MOD_ID, path); }
    public static void register(IEventBus bus) { TYPES.register(bus); HuntressMenus.register(bus); bus.addListener(HuntressContent::attributes); MinecraftForge.EVENT_BUS.addListener(HuntressContent::attack); }
    private static void attributes(EntityAttributeCreationEvent event) { event.put(BOSS.get(), HuntressBossEntity.createAttributes().build()); event.put(NPC.get(), HuntressEntity.createAttributes().build()); }
    private static void attack(AttackAttemptEvent event) { if (!event.getEntity().getLevel().isClientSide && event.getSource().getEntity() instanceof HuntressBossEntity owner) { event.setCanceled(true); owner.beginAttack(event.getEntity()); } }
    private HuntressContent() { }
}
