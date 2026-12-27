package com.hp.thermalshockreforged.entity.springslime;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.core.Registry;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.registries.*;

public final class SpringslimeContent {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<EntityType<SpringslimeEntity>> SPRING = TYPES.register("springslime", () -> EntityType.Builder.of(SpringslimeEntity::new, MobCategory.AMBIENT).sized(2.5F, 1).clientTrackingRange(64).updateInterval(3).build(ThermalShockReforged.MOD_ID + ":springslime"));
    public static final RegistryObject<EntityType<SpringslimeProjectile>> PROJECTILE = TYPES.register("springslime_projectile", () -> EntityType.Builder.<SpringslimeProjectile>of(SpringslimeProjectile::new, MobCategory.MISC).sized(.5F, .5F).clientTrackingRange(64).updateInterval(1).build(ThermalShockReforged.MOD_ID + ":springslime_projectile"));
    public static final RegistryObject<EntityType<SpringFadeEntity>> FADE = TYPES.register("springslime_fade", () -> EntityType.Builder.of(SpringFadeEntity::new, MobCategory.MISC).sized(.01F, .01F).noSummon().fireImmune().clientTrackingRange(0).updateInterval(20).build(ThermalShockReforged.MOD_ID + ":springslime_fade"));
    public static final RegistryObject<Item> COMPRESSED = ITEMS.register("compressed_springslime", CompressedSpringslimeItem::new);
    public static void register(IEventBus bus) { TYPES.register(bus); ITEMS.register(bus); bus.addListener(SpringslimeContent::attributes); }
    private static void attributes(EntityAttributeCreationEvent event) { event.put(SPRING.get(), SpringslimeEntity.createAttributes().build()); }
}
