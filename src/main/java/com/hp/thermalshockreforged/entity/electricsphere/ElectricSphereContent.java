package com.hp.thermalshockreforged.entity.electricsphere;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.core.particles.*;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.registries.*;

public final class ElectricSphereContent {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.BLOCKS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registry.PARTICLE_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<EntityType<ElectricSphereEntity>> ELECTRIC_SPHERE = TYPES.register("electric_sphere", () -> EntityType.Builder.of(ElectricSphereEntity::new, MobCategory.MONSTER).sized(.7F, .7F).fireImmune().setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build(ThermalShockReforged.MOD_ID + ":electric_sphere"));
    public static final RegistryObject<Block> CONSTRUCTOR = BLOCKS.register("electric_sphere_constructor", ElectricSphereConstructorBlock::new);
    public static final RegistryObject<SimpleParticleType> ELECTRIC_GLOW = PARTICLES.register("electric_glow", () -> new SimpleParticleType(true));
    static { ITEMS.register("electric_sphere_constructor", () -> new BlockItem(CONSTRUCTOR.get(), new Item.Properties())); }
    public static ResourceLocation id(String path) { return new ResourceLocation(ThermalShockReforged.MOD_ID, path); }
    public static void register(IEventBus bus) { TYPES.register(bus); BLOCKS.register(bus); ITEMS.register(bus); PARTICLES.register(bus); bus.addListener(ElectricSphereContent::attributes); MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, ElectricSphereContent::damage); }
    private static void attributes(EntityAttributeCreationEvent event) { event.put(ELECTRIC_SPHERE.get(), ElectricSphereEntity.attributes().build()); }
    private static void damage(LivingDamageEvent event) { if (event.getEntity() instanceof ElectricSphereEntity sphere && Float.isFinite(event.getAmount()) && event.getAmount() > 0) sphere.rebound(event.getSource().getEntity()); }
    private ElectricSphereContent() { }
}
