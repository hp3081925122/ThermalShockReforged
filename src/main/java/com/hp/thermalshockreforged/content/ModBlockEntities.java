package com.hp.thermalshockreforged.content;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.core.Registry;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.items.wrapper.SidedInvWrapper;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public final class ModBlockEntities {
    private static final DeferredRegister<BlockEntityType<?>> TYPES = DeferredRegister.create(Registry.BLOCK_ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<BlockEntityType<PondlerEggBlockEntity>> PONDLER_EGG = TYPES.register("pondler_egg", () -> BlockEntityType.Builder.of(PondlerEggBlockEntity::new, MaterialContent.blocks().get("pondler_egg").get()).build(null));

    public static final RegistryObject<BlockEntityType<com.hp.thermalshockreforged.content.decor.nativeblocks.SpiceGeyserBlockEntity>> SPICE_GEYSER = TYPES.register("spice_geyser", () -> BlockEntityType.Builder.of(com.hp.thermalshockreforged.content.decor.nativeblocks.SpiceGeyserBlockEntity::new, com.hp.thermalshockreforged.content.decor.nativeblocks.NativeDecorContent.SPICE_GEYSER.get()).build(null));

    private ModBlockEntities() { }

    public static void register(IEventBus bus) {
        TYPES.register(bus);

    }


}
