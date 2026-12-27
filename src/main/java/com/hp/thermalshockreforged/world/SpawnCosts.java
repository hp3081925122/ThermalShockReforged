package com.hp.thermalshockreforged.world;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.common.world.ModifiableBiomeInfo;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public record SpawnCosts(HolderSet<Biome> biomes, HolderSet<EntityType<?>> types, MobSpawnSettings.MobSpawnCost cost) implements BiomeModifier {
    public static final DeferredRegister<Codec<? extends BiomeModifier>> TYPES =
            DeferredRegister.create(ForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, ThermalShockReforged.MOD_ID);
    private static final RegistryObject<Codec<SpawnCosts>> CODEC = TYPES.register("add_spawn_costs", () ->
            RecordCodecBuilder.create(builder -> builder.group(
                    Biome.LIST_CODEC.fieldOf("biomes").forGetter(SpawnCosts::biomes),
                    RegistryCodecs.homogeneousList(ForgeRegistries.Keys.ENTITY_TYPES).fieldOf("entity_types").forGetter(SpawnCosts::types),
                    MobSpawnSettings.MobSpawnCost.CODEC.fieldOf("spawn_cost").forGetter(SpawnCosts::cost)
            ).apply(builder, SpawnCosts::new)));

    @Override public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        if (phase == Phase.ADD && biomes.contains(biome)) {
            for (var type : types) builder.getMobSpawnSettings().addMobCharge(type.value(), cost.getCharge(), cost.getEnergyBudget());
        }
    }

    @Override public Codec<? extends BiomeModifier> codec() { return CODEC.get(); }
}
