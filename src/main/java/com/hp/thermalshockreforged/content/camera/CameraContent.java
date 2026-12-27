package com.hp.thermalshockreforged.content.camera;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.core.particles.*;
import net.minecraft.core.Registry;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.*;

public final class CameraContent {
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registry.PARTICLE_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<CameraItem> CAMERA = ITEMS.register("e_xpolar_camera", () -> new CameraItem(true));
    public static final RegistryObject<CameraItem> WIDE_ANGLE = ITEMS.register("wide_angle", () -> new CameraItem(false));
    public static final RegistryObject<QuestLootBundleItem> BUNDLE = ITEMS.register("leaf_it_to_me_loot_bundle", QuestLootBundleItem::new);
    public static final RegistryObject<SimpleParticleType> CAM_PHOTO = PARTICLES.register("cam_photo", () -> new SimpleParticleType(true));
    public static void register(IEventBus bus) { ITEMS.register(bus); PARTICLES.register(bus); }
}
