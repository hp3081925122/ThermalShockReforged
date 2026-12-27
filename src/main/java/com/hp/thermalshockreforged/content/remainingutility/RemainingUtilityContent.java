package com.hp.thermalshockreforged.content.remainingutility;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public final class RemainingUtilityContent {
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<DevCharacterToolItem> DEV_DELETOR = ITEMS.register("dev_deletor", () -> new DevCharacterToolItem(true));
    public static final RegistryObject<DevCharacterToolItem> DEV_ROTATOR = ITEMS.register("dev_rotator", () -> new DevCharacterToolItem(false));
    public static final RegistryObject<SnowMelterItem> HPSM = ITEMS.register("hpsm", () -> new SnowMelterItem());
    public static final RegistryObject<IgnitionDetectorItem> IGNITION_DETECTOR = ITEMS.register("ignition_detector", IgnitionDetectorItem::new);
    public static final RegistryObject<FixedStructureItem> MICRO_DOME = ITEMS.register("micro_dome", () -> new FixedStructureItem("shalespring_august", true));
    public static final RegistryObject<FixedStructureItem> MODEL_TRAIN = ITEMS.register("model_train", () -> new FixedStructureItem("shalespring_trainstation", false));
    public static final RegistryObject<SprintweedSodaItem> SPRINTWEED_SODA = ITEMS.register("sprintweed_soda", SprintweedSodaItem::new);

    private RemainingUtilityContent() { }

    public static void register(IEventBus bus) { ITEMS.register(bus); }
    static ResourceLocation id(String path) { return new ResourceLocation(ThermalShockReforged.MOD_ID, path); }
    static SoundEvent sound(String path) { return Registry.SOUND_EVENT.get(id(path)); }
}
