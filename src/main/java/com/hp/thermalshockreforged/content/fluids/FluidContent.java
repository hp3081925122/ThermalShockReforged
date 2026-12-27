package com.hp.thermalshockreforged.content.fluids;
import com.hp.thermalshockreforged.backport.LegacyMaterial;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.core.Registry;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.MaterialColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.SoundActions;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.registries.*;

public final class FluidContent {
    private static final DeferredRegister<FluidType> TYPES = DeferredRegister.create(ForgeRegistries.Keys.FLUID_TYPES, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(Registry.FLUID_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.BLOCKS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<FluidType> SPRINGELATIN_TYPE = TYPES.register("springelatin", () -> new FluidType(
            typeProperties("springelatin").motionScale(0.007).lightLevel(1).temperature(350).sound(SoundActions.BUCKET_EMPTY, SoundEvents.SLIME_BLOCK_PLACE)));
    public static final RegistryObject<FluidType> BLOOD_TYPE = TYPES.register("blood", () -> new FluidType(
            typeProperties("blood").motionScale(0.0035).canConvertToSource(true).sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY_LAVA)));
    public static final RegistryObject<ForgeFlowingFluid.Source> SPRINGELATIN = FLUIDS.register("springelatin", () -> new ForgeFlowingFluid.Source(flowProperties(true)));
    public static final RegistryObject<ForgeFlowingFluid.Flowing> FLOWING_SPRINGELATIN = FLUIDS.register("flowing_springelatin", () -> new ForgeFlowingFluid.Flowing(flowProperties(true)));
    public static final RegistryObject<ForgeFlowingFluid.Source> BLOOD = FLUIDS.register("blood", () -> new ForgeFlowingFluid.Source(flowProperties(false)));
    public static final RegistryObject<ForgeFlowingFluid.Flowing> FLOWING_BLOOD = FLUIDS.register("flowing_blood", () -> new ForgeFlowingFluid.Flowing(flowProperties(false)));
    public static final RegistryObject<ReactiveFluidBlock> SPRINGELATIN_BLOCK = BLOCKS.register("springelatin", () -> new ReactiveFluidBlock(SPRINGELATIN, true, blockProperties().lightLevel(state -> 1)));
    public static final RegistryObject<ReactiveFluidBlock> BLOOD_BLOCK = BLOCKS.register("blood", () -> new ReactiveFluidBlock(BLOOD, false, blockProperties()));
    public static final RegistryObject<BucketItem> SPRINGELATIN_BUCKET = ITEMS.register("springelatin_bucket", () -> new BucketItem(SPRINGELATIN, new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
    public static final RegistryObject<BucketItem> BLOOD_BUCKET = ITEMS.register("blood_bucket", () -> new BucketItem(BLOOD, new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));

    private FluidContent() { }
    private static FluidType.Properties typeProperties(String id) {
        return FluidType.Properties.create().descriptionId("fluid." + ThermalShockReforged.MOD_ID + "." + id)
                .fallDistanceModifier(0).canExtinguish(true).supportsBoating(true).canHydrate(true)
                .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL).sound(SoundActions.FLUID_VAPORIZE, SoundEvents.FIRE_EXTINGUISH);
    }
    private static ForgeFlowingFluid.Properties flowProperties(boolean springelatin) {
        return new ForgeFlowingFluid.Properties(springelatin ? SPRINGELATIN_TYPE : BLOOD_TYPE,
                springelatin ? SPRINGELATIN : BLOOD, springelatin ? FLOWING_SPRINGELATIN : FLOWING_BLOOD)
                .slopeFindDistance(4).levelDecreasePerBlock(2).explosionResistance(100).tickRate(springelatin ? 40 : 15)
                .bucket(springelatin ? SPRINGELATIN_BUCKET : BLOOD_BUCKET).block(springelatin ? SPRINGELATIN_BLOCK : BLOOD_BLOCK);
    }
    private static BlockBehaviour.Properties blockProperties() {
        return BlockBehaviour.Properties.of(net.minecraft.world.level.material.Material.WATER).color(MaterialColor.WATER).strength(100).noCollission().noLootTable()
                .sound(com.hp.thermalshockreforged.backport.BackportSounds.EMPTY);
    }
    public static void register(IEventBus bus) {
        TYPES.register(bus); FLUIDS.register(bus); BLOCKS.register(bus); ITEMS.register(bus);
    }
}
