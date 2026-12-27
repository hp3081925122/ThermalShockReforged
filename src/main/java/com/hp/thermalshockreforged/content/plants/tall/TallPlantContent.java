package com.hp.thermalshockreforged.content.plants.tall;
import com.hp.thermalshockreforged.backport.LegacyMaterial;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;

import com.hp.thermalshockreforged.ThermalShockReforged;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.core.Registry;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MaterialColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public final class TallPlantContent {
    private static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.BLOCKS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<Block> TALL_ANGLER_BULB = BLOCKS.register("tall_angler_bulb", () -> new TallPlant(properties().lightLevel(state -> 5)));
    public static final RegistryObject<Block> TALL_LOQUE_FERN = BLOCKS.register("tall_loque_fern", () -> new TallPlant(properties()));
    public static final RegistryObject<Block> TALL_VERMILLION_FERN = BLOCKS.register("tall_vermillion_fern", () -> new TallPlant(properties()));
    public static final RegistryObject<Block> TRIDENT_FLOWER = BLOCKS.register("trident_flower", () -> new TallPlant(glowing(7)));
    public static final RegistryObject<Block> VOLT_FLOWER = BLOCKS.register("volt_flower", () -> new TallPlant(glowing(9)));
    public static final RegistryObject<Block> WILDGRASS = BLOCKS.register("wildgrass", () -> new TallPlant(properties().speedFactor(0.8F).jumpFactor(0.8F)));
    public static final RegistryObject<Block> SPIREROOT_THORNS = BLOCKS.register("spireroot_thorns", () -> new Thorns(properties(true)));
    public static final RegistryObject<Block> SPRINTWEED = BLOCKS.register("sprintweed", () -> new Sprintweed(glowing(9)));

    static {
        for (var block : List.of(TALL_ANGLER_BULB, TALL_LOQUE_FERN, TALL_VERMILLION_FERN, TRIDENT_FLOWER, VOLT_FLOWER, WILDGRASS, SPIREROOT_THORNS, SPRINTWEED)) ITEMS.register(block.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(block.get(), new net.minecraft.world.item.Item.Properties()));
    }

    public static void register(IEventBus bus) { BLOCKS.register(bus); ITEMS.register(bus); }

    private static BlockBehaviour.Properties properties() { return properties(false); }
    private static BlockBehaviour.Properties properties(boolean replaceable) {
        return BlockBehaviour.Properties.of(LegacyMaterial.of(NoteBlockInstrument.HARP, PushReaction.DESTROY, false, replaceable, true, false, false)).color(MaterialColor.PLANT).sound(SoundType.GRASS).instabreak().noCollission()
                .offsetType(BlockBehaviour.OffsetType.XZ);
    }

    private static BlockBehaviour.Properties glowing(int light) {
        return properties().lightLevel(state -> light).hasPostProcess((state, level, pos) -> true).emissiveRendering((state, level, pos) -> true);
    }

    private static class TallPlant extends DoublePlantBlock {
        private TallPlant(Properties properties) { super(properties); }
        @Override public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction face) { return 100; }
        @Override public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction face) { return 60; }
    }

    private static final class Thorns extends TallPlant {
        private Thorns(Properties properties) { super(properties); }
        @Override public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
            super.entityInside(state, level, pos, entity);
            if (!level.isClientSide && (!(entity instanceof LivingEntity living) || living.getMobType() != net.minecraft.world.entity.MobType.UNDEAD && !(living instanceof com.hp.thermalshockreforged.entity.effigy.EffigyEntity))) entity.hurt(net.minecraft.world.damagesource.DamageSource.CACTUS, 1);
        }
    }

    private static final class Sprintweed extends TallPlant {
        private static final TagKey<EntityType<?>> BLACKLIST = TagKey.create(Registry.ENTITY_TYPE_REGISTRY, new ResourceLocation(ThermalShockReforged.MOD_ID, "sprintweed_blacklist"));
        private Sprintweed(Properties properties) { super(properties); }
        @Override public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
            super.entityInside(state, level, pos, entity);
            if (!level.isClientSide && entity instanceof LivingEntity living && !entity.getType().is(BLACKLIST)) living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 220, 1, true, true));
        }
    }
}
