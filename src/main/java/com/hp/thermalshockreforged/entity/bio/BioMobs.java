package com.hp.thermalshockreforged.entity.bio;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.core.particles.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.*;
import net.neoforged.bus.api.IEventBus;
import net.minecraft.world.item.SpawnEggItem;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.*;
import com.hp.thermalshockreforged.content.bio.BioContent;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.registries.*;

public final class BioMobs {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister.Items ITEMS = com.hp.thermalshockreforged.ModRegistration.items(ThermalShockReforged.MOD_ID);
    public static final DeferredHolder<EntityType<?>, EntityType<SlickpedeEntity>> SLICKPEDE = TYPES.register("slickpede", () ->
            EntityType.Builder.<SlickpedeEntity>of(SlickpedeEntity::new, MobCategory.AMBIENT).sized(1.0f, 1.2f).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build(ThermalShockReforged.entityKey("slickpede")));
    public static final DeferredHolder<EntityType<?>, EntityType<MistakeEntity>> MISTAKE = TYPES.register("mistake", () ->
            EntityType.Builder.<MistakeEntity>of(MistakeEntity::new, MobCategory.MONSTER).sized(0.85f, 0.8f).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build(ThermalShockReforged.entityKey("mistake")));
    public static final DeferredHolder<EntityType<?>, EntityType<ButterbugEntity>> BUTTERBUG = TYPES.register("butterbug", () ->
            EntityType.Builder.<ButterbugEntity>of(ButterbugEntity::new, MobCategory.AMBIENT).sized(2.0f, 2.2f).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build(ThermalShockReforged.entityKey("butterbug")));
    public static final DeferredHolder<EntityType<?>, EntityType<HavenlingEntity>> HAVENLING = TYPES.register("havenling", () ->
            EntityType.Builder.<HavenlingEntity>of((type, level) -> new HavenlingEntity(type, level, false), MobCategory.MONSTER).sized(1.2f, 1.2f).setShouldReceiveVelocityUpdates(true).clientTrackingRange(16).updateInterval(3).build(ThermalShockReforged.entityKey("havenling")));
    public static final DeferredHolder<EntityType<?>, EntityType<SummonedPixieEntity>> SUMMONED_PIXIE = TYPES.register("summoned_pixie", () ->
            EntityType.Builder.<SummonedPixieEntity>of(SummonedPixieEntity::new, MobCategory.AMBIENT).sized(0.7f, 0.7f).fireImmune().setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build(ThermalShockReforged.entityKey("summoned_pixie")));
    public static final DeferredHolder<EntityType<?>, EntityType<HavenlingEntity>> DORMANT_HAVENLING = TYPES.register("dormant_havenling", () ->
            EntityType.Builder.<HavenlingEntity>of((type, level) -> new HavenlingEntity(type, level, true), MobCategory.MONSTER).sized(1.2f, 1.1f).setShouldReceiveVelocityUpdates(true).clientTrackingRange(16).updateInterval(3).build(ThermalShockReforged.entityKey("dormant_havenling")));
    public static final DeferredHolder<EntityType<?>, EntityType<FlytrapEntity>> FLYTRAP = TYPES.register("flytrap", () ->
            EntityType.Builder.<FlytrapEntity>of(FlytrapEntity::new, MobCategory.MONSTER).sized(0.7f, 1.0f).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build(ThermalShockReforged.entityKey("flytrap")));
    static {
        ITEMS.register("slickpede_spawn_egg", () -> new SpawnEggItem(com.hp.thermalshockreforged.ModRegistration.item().spawnEgg(SLICKPEDE.get())));
        ITEMS.register("mistake_spawn_egg", () -> new SpawnEggItem(com.hp.thermalshockreforged.ModRegistration.item().spawnEgg(MISTAKE.get())));
        ITEMS.register("butterbug_spawn_egg", () -> new SpawnEggItem(com.hp.thermalshockreforged.ModRegistration.item().spawnEgg(BUTTERBUG.get())));
        ITEMS.register("summoned_pixie_spawn_egg", () -> new SpawnEggItem(com.hp.thermalshockreforged.ModRegistration.item().spawnEgg(SUMMONED_PIXIE.get())));
    }

    private BioMobs() { }
    public static void register(IEventBus bus) {
        TYPES.register(bus);
        ITEMS.register(bus);
        bus.addListener(BioMobs::attributes);
        NeoForge.EVENT_BUS.addListener(BioMobs::drops);
        NeoForge.EVENT_BUS.addListener(BioMobs::fall);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(SLICKPEDE.get(), Mob.createMobAttributes().add(Attributes.TEMPT_RANGE, 10).add(Attributes.MOVEMENT_SPEED, 0.15).add(Attributes.MAX_HEALTH, 14.0).add(Attributes.ARMOR, 8.0).add(Attributes.ATTACK_DAMAGE, 0.0).add(Attributes.FOLLOW_RANGE, 16.0).add(Attributes.STEP_HEIGHT, 1.0f).build());
        event.put(MISTAKE.get(), Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.MAX_HEALTH, 15.0).add(Attributes.ARMOR, 2.0).add(Attributes.ATTACK_DAMAGE, 2.0).add(Attributes.FOLLOW_RANGE, 16.0).add(Attributes.STEP_HEIGHT, 1.0f).build());
        event.put(BUTTERBUG.get(), Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.25).add(Attributes.MAX_HEALTH, 32.0).add(Attributes.ARMOR, 4.0).add(Attributes.ATTACK_DAMAGE, 0.0).add(Attributes.FOLLOW_RANGE, 16.0).add(Attributes.STEP_HEIGHT, 1.0f).build());
        event.put(HAVENLING.get(), Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.15).add(Attributes.MAX_HEALTH, 10.0).add(Attributes.ARMOR, 0.0).add(Attributes.ATTACK_DAMAGE, 3.0).add(Attributes.FOLLOW_RANGE, 16.0).add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.STEP_HEIGHT, 0.6f).build());
        event.put(SUMMONED_PIXIE.get(), Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 1.0).add(Attributes.MAX_HEALTH, 2.0).add(Attributes.ARMOR, 0.0).add(Attributes.ATTACK_DAMAGE, 0.0).add(Attributes.FOLLOW_RANGE, 16.0).add(Attributes.FLYING_SPEED, 1.0).add(Attributes.STEP_HEIGHT, 0.6f).build());
        event.put(DORMANT_HAVENLING.get(), Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.0).add(Attributes.MAX_HEALTH, 10.0).add(Attributes.ARMOR, 0.0).add(Attributes.ATTACK_DAMAGE, 3.0).add(Attributes.FOLLOW_RANGE, 16.0).add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.STEP_HEIGHT, 0.0f).build());
        event.put(FLYTRAP.get(), Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.0).add(Attributes.MAX_HEALTH, 14.0).add(Attributes.ARMOR, 0.0).add(Attributes.ATTACK_DAMAGE, 10.0).add(Attributes.FOLLOW_RANGE, 16.0).add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.STEP_HEIGHT, 0.0f).build());
    }

    private static void drops(LivingDropsEvent event) {
        var mob = event.getEntity();
        ItemStack stack;
        if (mob instanceof SlickpedeEntity) stack = new ItemStack(BioContent.item("raw_slickpede"));
        else if (mob instanceof MistakeEntity) stack = new ItemStack(BioContent.item("infected_seeds"));
        else if (mob instanceof HavenlingEntity) stack = new ItemStack(BioContent.HAVEN.get());
        else return;
        if (!(mob.level() instanceof net.minecraft.server.level.ServerLevel server) || !server.getGameRules().get(GameRules.MOB_DROPS)) return;
        ItemEntity drop = new ItemEntity(mob.level(), mob.getX(), mob.getY(), mob.getZ(), stack);
        drop.setDefaultPickUpDelay();
        event.getDrops().add(drop);
    }

    private static void fall(LivingFallEvent event) {
        var mob = event.getEntity();
        if (!mob.level().getEntitiesOfClass(ButterbugEntity.class, AABB.ofSize(mob.position(), 1, 1, 1)).isEmpty()) event.setCanceled(true);
    }
}
