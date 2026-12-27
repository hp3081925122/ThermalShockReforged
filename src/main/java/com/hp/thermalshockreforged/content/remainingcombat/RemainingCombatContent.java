package com.hp.thermalshockreforged.content.remainingcombat;

import com.hp.thermalshockreforged.ThermalShockReforged;
import java.util.List;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.registries.*;

public final class RemainingCombatContent {
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.core.particles.ParticleType<?>> PARTICLES = DeferredRegister.create(Registry.PARTICLE_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.effect.MobEffect> EFFECTS = DeferredRegister.create(Registry.MOB_EFFECT_REGISTRY, ThermalShockReforged.MOD_ID);
    public static final ArmorMaterial ANTENNAE_MATERIAL = new com.hp.thermalshockreforged.content.armor.SuitMaterial(
            Map.of(com.hp.thermalshockreforged.content.armor.SuitMaterial.Part.HELMET, 2), 9, SoundEvents.AMETHYST_BLOCK_PLACE, () -> Ingredient.EMPTY,
            new ResourceLocation(ThermalShockReforged.MOD_ID, "chorusian_antennae"), 0, 0);
    public static final RegistryObject<ChorusianAntennaeItem> ANTENNAE = ITEMS.register("chorusian_antennae_helmet", ChorusianAntennaeItem::new);
    public static final RegistryObject<ClawSickleItem> CLAW_SICKLE = ITEMS.register("claw_sickle", ClawSickleItem::new);
    public static final RegistryObject<BombItem> FLOWER_BOMB = ITEMS.register("flower_bomb", () -> new BombItem(false));
    public static final RegistryObject<BombItem> ICE_BOMB = ITEMS.register("ice_bomb", () -> new BombItem(true));
    public static final RegistryObject<UmbrellaItem> JELLY_UMBRELLA = ITEMS.register("jelly_umbrella", () -> new UmbrellaItem(false));
    public static final RegistryObject<UmbrellaItem> LEGENDARY_JELLY_UMBRELLA = ITEMS.register("legendary_jelly_umbrella", () -> new UmbrellaItem(true));
    public static final RegistryObject<RemainingGunItem> NET_LAUNCHER = ITEMS.register("net_launcher", () -> new RemainingGunItem(false));
    public static final RegistryObject<RemainingGunItem> THE_JUDGE = ITEMS.register("the_judge", () -> new RemainingGunItem(true));
    public static final RegistryObject<BloodysuckleItem> BLOODYSUCKLE = ITEMS.register("bloodysuckle", BloodysuckleItem::new);
    public static final RegistryObject<PistonGauntletItem> CORRIAL_PISTON = ITEMS.register("corrial_piston", () -> new PistonGauntletItem(true));
    public static final RegistryObject<PistonGauntletItem> PISTON_GAUNTLET = ITEMS.register("piston_gauntlet", () -> new PistonGauntletItem());
    public static final RegistryObject<SimpleParticleType> ICE_BOMB_EFFECT = PARTICLES.register("ice_bomb_effect", () -> new SimpleParticleType(false));
    public static final RegistryObject<CryoCooldownVisual> CRYO_VISUAL = EFFECTS.register("ice_bomb_cooldown_visual", CryoCooldownVisual::new);
    public static final RegistryObject<EntityType<CombatItemTaskEntity>> TASK = TYPES.register("combat_item_task", () -> EntityType.Builder.<CombatItemTaskEntity>of(CombatItemTaskEntity::new, MobCategory.MISC)
            .noSummon().sized(.01F, .01F).clientTrackingRange(0).updateInterval(20).build(ThermalShockReforged.MOD_ID + ":combat_item_task"));
    public static final List<RegistryObject<? extends Item>> ALL = List.of(ANTENNAE, CLAW_SICKLE, FLOWER_BOMB, ICE_BOMB, JELLY_UMBRELLA, LEGENDARY_JELLY_UMBRELLA, NET_LAUNCHER, THE_JUDGE, PISTON_GAUNTLET, CORRIAL_PISTON, BLOODYSUCKLE);
    private RemainingCombatContent() { }
    public static void register(IEventBus bus) {
        ITEMS.register(bus); TYPES.register(bus); PARTICLES.register(bus); EFFECTS.register(bus);
        MinecraftForge.EVENT_BUS.addListener(RemainingCombatState::tick);
        MinecraftForge.EVENT_BUS.addListener(RemainingCombatState::join);
        MinecraftForge.EVENT_BUS.addListener(RemainingCombatState::removed);
        MinecraftForge.EVENT_BUS.addListener(RemainingCombatState::serverTick);
        MinecraftForge.EVENT_BUS.addListener(RemainingCombatState::stopped);
    }
    public static void pruneAnimations() {
        for (var item : ALL) {
            if (item.get() instanceof AnimatedCombatItem animated) animated.pruneAnimations();
            if (item.get() instanceof ChorusianAntennaeItem armor) armor.pruneAnimations();
        }
    }
    public static void clearAnimations() {
        for (var item : ALL) {
            if (item.get() instanceof AnimatedCombatItem animated) animated.clearAnimations();
            if (item.get() instanceof ChorusianAntennaeItem armor) armor.clearAnimations();
        }
    }
}
