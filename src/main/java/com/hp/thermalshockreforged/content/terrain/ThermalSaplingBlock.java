package com.hp.thermalshockreforged.content.terrain;
import com.hp.thermalshockreforged.backport.LegacyMaterial;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;

import com.hp.thermalshockreforged.ThermalShockReforged;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.grower.AbstractTreeGrower;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.core.Holder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MaterialColor;

public final class ThermalSaplingBlock extends SaplingBlock {
    public ThermalSaplingBlock(String name, String feature) {
        super(new AbstractTreeGrower() {
                    @Override protected Holder<? extends ConfiguredFeature<?, ?>> getConfiguredFeature(RandomSource random, boolean flowers) {
                        return net.minecraft.data.BuiltinRegistries.CONFIGURED_FEATURE.getHolderOrThrow(key());
                    }
                    private ResourceKey<ConfiguredFeature<?, ?>> key() {
                        return ResourceKey.create(Registry.CONFIGURED_FEATURE_REGISTRY, new ResourceLocation(ThermalShockReforged.MOD_ID, feature));
                    }
                    @Override protected Holder<? extends ConfiguredFeature<?, ?>> getConfiguredFeature(net.minecraft.server.level.ServerLevel level,
                            net.minecraft.world.level.chunk.ChunkGenerator generator, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state,
                            RandomSource random, boolean flowers) {
                        return level.registryAccess().registryOrThrow(Registry.CONFIGURED_FEATURE_REGISTRY).getHolderOrThrow(key());
                    }
                },
                Properties.of(LegacyMaterial.of(NoteBlockInstrument.HARP, PushReaction.DESTROY, false, false, true, false, false)).color(MaterialColor.PLANT).randomTicks().sound(SoundType.GRASS).instabreak().noCollission()
                        .offsetType(BlockBehaviour.OffsetType.NONE));
    }

    @Override
    public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction face) { return 100; }

    @Override
    public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction face) { return 60; }
}
