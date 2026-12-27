package com.hp.thermalshockreforged.world;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.world.loqendiaportal.LoqendiaPortalBlock;
import java.util.Set;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.Registry;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public final class LoqendiaContent {
    public static final net.minecraft.resources.ResourceLocation LOQENDIA_ID = new net.minecraft.resources.ResourceLocation(ThermalShockReforged.MOD_ID, "loqendia");
    public static final net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> DIMENSION = net.minecraft.resources.ResourceKey.create(Registry.DIMENSION_REGISTRY, LOQENDIA_ID);
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registry.BLOCK_REGISTRY, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<LoqendiaPortalBlock> PORTAL = BLOCKS.register("loqendia_portal", () -> new LoqendiaPortalBlock());
    private static final DeferredRegister<PoiType> POI_TYPES = DeferredRegister.create(Registry.POINT_OF_INTEREST_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<PoiType> PORTAL_POI = POI_TYPES.register("loqendia_portal", () -> new PoiType(Set.copyOf(PORTAL.get().getStateDefinition().getPossibleStates()), 0, 1));
    private static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registry.PARTICLE_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<SimpleParticleType> GOLD_GLITTER = PARTICLES.register("gold_glitter", () -> new SimpleParticleType(false));
    private static final DeferredRegister<StructureProcessorType<?>> PROCESSORS = DeferredRegister.create(Registry.STRUCTURE_PROCESSOR_REGISTRY, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<StructureProcessorType<WaterloggingFixProcessor>> WATERLOGGING_FIX = PROCESSORS.register("waterlogging_fix", () -> () -> WaterloggingFixProcessor.CODEC.codec());
    private LoqendiaContent() { }
    public static void register(IEventBus bus) { BLOCKS.register(bus); POI_TYPES.register(bus); PARTICLES.register(bus); PROCESSORS.register(bus); LoqendiaRules.register(); }
}
