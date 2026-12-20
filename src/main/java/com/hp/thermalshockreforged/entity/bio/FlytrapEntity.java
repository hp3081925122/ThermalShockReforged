package com.hp.thermalshockreforged.entity.bio;

import com.hp.thermalshockreforged.content.status.StatusContent;
import net.minecraft.world.effect.MobEffectInstance;

import com.hp.thermalshockreforged.content.bio.BioContent;
import com.hp.thermalshockreforged.entity.base.AnimatedMonsterEntity;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public final class FlytrapEntity extends AnimatedMonsterEntity {
    private static final ResourceKey<DamageType> ERRANT = ResourceKey.create(Registries.DAMAGE_TYPE, BioContent.id("errant_damage"));
    private static final TagKey<EntityType<?>> PLANTS = TagKey.create(Registries.ENTITY_TYPE, BioContent.id("plant_mobs"));

    public FlytrapEntity(EntityType<? extends FlytrapEntity> type, Level level) {
        super(type, level, "flytrap", 0);
        setPersistenceRequired();
    }
    @Override protected String movementAnimation(boolean moving) { return "idle"; }
    @Override protected List<String> procedureAnimations() { return List.of("bite"); }
    @Override public boolean removeWhenFarAway(double distance) { return false; }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.GENERIC_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.GENERIC_DEATH; }

    @Override public void tick() {
        super.tick();
        if (!isAlive() || !(level() instanceof ServerLevel server) || hasEffect(StatusContent.COOLDOWN)) return;
        // 只检查被咬者的植物标签，排除自身以免先咬到自己。
        var target = server.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(position(), 1, 1, 1),
                other -> other != this && other.isAlive() && !(other instanceof Player) && !other.getType().builtInRegistryHolder().is(PLANTS))
                .stream().min(Comparator.comparingDouble(other -> distanceToSqr(other))).orElse(null);
        if (target == null) return;
        addEffect(new MobEffectInstance(StatusContent.COOLDOWN, 200, 0));
        triggerProcedure("bite");
        var damage = new DamageSource(server.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(ERRANT));
        target.hurtServer(server, damage, (float)getAttributeValue(Attributes.ATTACK_DAMAGE));
        hurtServer(server, damage, 1);
    }
}
