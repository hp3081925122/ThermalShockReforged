package com.hp.thermalshockreforged.entity.maiden;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.combat.AttackAttemptEvent;
import com.hp.thermalshockreforged.content.status.StatusContent;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.*;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.*;
import net.minecraftforge.event.entity.*;
import net.minecraftforge.registries.*;

public final class MaidenContent {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<EntityType<MaidenEntity>> MAIDEN = TYPES.register("maiden", () -> EntityType.Builder.of(MaidenEntity::new, MobCategory.MONSTER).sized(1.2F, 3.1F).fireImmune().setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build(id("maiden").toString()));
    public static final RegistryObject<EntityType<MaidenVolleyEntity>> VOLLEY = TYPES.register("maiden_volley", () -> EntityType.Builder.<MaidenVolleyEntity>of(MaidenVolleyEntity::new, MobCategory.MISC).sized(.01F, .01F).noSummon().fireImmune().clientTrackingRange(0).updateInterval(20).build(id("maiden_volley").toString()));
    static { ITEMS.register("maiden_spawn_egg", () -> new ForgeSpawnEggItem(MAIDEN, -1, -1, new Item.Properties())); }
    public static ResourceLocation id(String path) { return new ResourceLocation(ThermalShockReforged.MOD_ID, path); }
    public static void register(IEventBus bus) { TYPES.register(bus); ITEMS.register(bus); bus.addListener(MaidenContent::attributes); bus.addListener(MaidenContent::placements); MinecraftForge.EVENT_BUS.addListener(MaidenContent::attack); MinecraftForge.EVENT_BUS.addListener(MaidenContent::shield); }
    private static void attributes(EntityAttributeCreationEvent event) { event.put(MAIDEN.get(), MaidenEntity.createAttributes().build()); }
    private static void placements(SpawnPlacementRegisterEvent event) { event.register(MAIDEN.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (type, level, reason, pos, random) -> level.getDifficulty() != Difficulty.PEACEFUL && Monster.isDarkEnoughToSpawn(level, pos, random) && Mob.checkMobSpawnRules(type, level, reason, pos, random), SpawnPlacementRegisterEvent.Operation.REPLACE); }
    private static void attack(AttackAttemptEvent event) { if (!event.getEntity().getLevel().isClientSide && event.getSource().getEntity() instanceof MaidenEntity owner && owner.canBeginAttack()) { event.setCanceled(true); owner.beginAttack(event.getEntity()); } }
    private static void shield(AttackAttemptEvent event) {
        if (event.getEntity() instanceof MaidenEntity maiden && !maiden.hasEffect(StatusContent.STUNNED.get())) {
            event.setCanceled(true); var level = maiden.getLevel();
            if (level.isClientSide) level.playLocalSound(maiden.getX(), maiden.getY(), maiden.getZ(), SoundEvents.SHIELD_BLOCK, SoundSource.NEUTRAL, 1, 2, false); else level.playSound(null, maiden.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.NEUTRAL, 1, 2);
        }
    }
    private MaidenContent() { }
}
