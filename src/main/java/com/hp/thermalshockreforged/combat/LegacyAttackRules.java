package com.hp.thermalshockreforged.combat;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.ModDamageTypes;
import com.hp.thermalshockreforged.content.status.StatusContent;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

import net.minecraft.tags.TagKey;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.biome.Biome;
import net.minecraftforge.common.MinecraftForge;

public final class LegacyAttackRules {
    private static final TagKey<EntityType<?>> CHARACTERS = entityTag(ThermalShockReforged.MOD_ID, "character_mobs");
    private static final TagKey<EntityType<?>> COLD_REFLECTORS = entityTag("mod", "ice");
    private static final TagKey<EntityType<?>> CRYO_RESIST = entityTag(ThermalShockReforged.MOD_ID, "cryo_resist");
    private static final TagKey<Biome> COLD_BIOMES = TagKey.create(Registry.BIOME_REGISTRY, new ResourceLocation(ThermalShockReforged.MOD_ID, "ignition_-1"));

    private LegacyAttackRules() { }

    private static TagKey<EntityType<?>> entityTag(String namespace, String path) {
        return TagKey.create(Registry.ENTITY_TYPE_REGISTRY, new ResourceLocation(namespace, path));
    }

    public static void register() { MinecraftForge.EVENT_BUS.addListener(LegacyAttackRules::attack); }

    private static void attack(AttackAttemptEvent event) {
        var victim = event.getEntity();
        if (!(victim.getLevel() instanceof ServerLevel level)) return;
        if (victim.getType().is(CHARACTERS) && !event.getSource().isBypassInvul()) {
            event.setCanceled(true);
            ThermalShockReforged.LOGGER.debug("Character attack canceled: victim={}, source={}", victim.getUUID(), event.getSource().getMsgId());
            return;
        }
        if (ModDamageTypes.THERM_IFRAME_BYPASS.equals(event.getSource().getMsgId())) return;
        var attacker = event.getSource().getEntity();
        if (attacker == null) return;
        if (victim instanceof Player && attacker.getType().is(COLD_REFLECTORS) && victim.getRandom().nextDouble() < .2) {
            attacker.hurt(new net.minecraft.world.damagesource.DamageSource("player"), 2);
            level.playSound(null, victim.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.NEUTRAL, .3F, 1);
            ThermalShockReforged.LOGGER.debug("Cold attack reflected: victim={}, attacker={}", victim.getUUID(), attacker.getUUID());
        }
        if (level.getBiome(victim.blockPosition()).is(COLD_BIOMES) && attacker.getType().is(CRYO_RESIST) && victim.getRandom().nextDouble() < .7) {
            victim.addEffect(new MobEffectInstance(StatusContent.FROSTBITE.get(), 120, 0));
            ThermalShockReforged.LOGGER.debug("Cold biome frostbite applied: victim={}, attacker={}", victim.getUUID(), attacker.getUUID());
        }
    }
}
