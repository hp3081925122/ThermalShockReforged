package com.hp.thermalshockreforged.content.weapons;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraft.core.Registry;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.*;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent.ServerTickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.registries.*;

public final class WeaponContent {
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.core.particles.ParticleType<?>> PARTICLES = DeferredRegister.create(Registry.PARTICLE_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<net.minecraft.core.particles.SimpleParticleType> HIT_FERRO = PARTICLES.register("hit_ferro", () -> new net.minecraft.core.particles.SimpleParticleType(true));
    public static final RegistryObject<net.minecraft.core.particles.SimpleParticleType> HIT_CLORO = PARTICLES.register("hit_cloro", () -> new net.minecraft.core.particles.SimpleParticleType(true));
    public static final RegistryObject<net.minecraft.core.particles.SimpleParticleType> BLUE_PLUS_BLAST = PARTICLES.register("blue_plus_blast", () -> new net.minecraft.core.particles.SimpleParticleType(false));
    public static final RegistryObject<net.minecraft.core.particles.SimpleParticleType> BLOOD_SPLATTER = PARTICLES.register("blood_splatter", () -> new net.minecraft.core.particles.SimpleParticleType(true));
    public static final RegistryObject<net.minecraft.core.particles.SimpleParticleType> PRISM_CLUSTER = PARTICLES.register("prism_cluster", () -> new net.minecraft.core.particles.SimpleParticleType(true));
    public static final RegistryObject<net.minecraft.core.particles.SimpleParticleType> LITEPRISM_BEAM = PARTICLES.register("liteprism_beam", () -> new net.minecraft.core.particles.SimpleParticleType(true));
    public static final RegistryObject<net.minecraft.core.particles.SimpleParticleType> LITEPRISM_FLARE = PARTICLES.register("liteprism_flare", () -> new net.minecraft.core.particles.SimpleParticleType(true));
    public static final RegistryObject<net.minecraft.core.particles.SimpleParticleType> LITEPRISM_SPARK = PARTICLES.register("liteprism_spark", () -> new net.minecraft.core.particles.SimpleParticleType(true));
    public static final RegistryObject<LiteprismDiskItem> LITEPRISM_DISK = ITEMS.register("liteprism_disk", LiteprismDiskItem::new);
    public static final RegistryObject<LiteprismSwordItem> LITEPRISM_SWORD = ITEMS.register("liteprism_sword", LiteprismSwordItem::new);
    public static final RegistryObject<EntityType<com.hp.thermalshockreforged.entity.weaponcore.PrismaticSupernovaEntity>> PRISMATIC_SUPERNOVA = TYPES.register("prismatic_supernova", () -> EntityType.Builder.<com.hp.thermalshockreforged.entity.weaponcore.PrismaticSupernovaEntity>of(com.hp.thermalshockreforged.entity.weaponcore.PrismaticSupernovaEntity::new, MobCategory.MONSTER).sized(.8F, .8F).fireImmune().setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build(ThermalShockReforged.MOD_ID + ":prismatic_supernova"));
    public static final RegistryObject<EntityType<com.hp.thermalshockreforged.entity.weaponcore.SupernovaBlastEntity>> SUPERNOVA_BLAST = TYPES.register("supernova_blast_task", () -> EntityType.Builder.<com.hp.thermalshockreforged.entity.weaponcore.SupernovaBlastEntity>of(com.hp.thermalshockreforged.entity.weaponcore.SupernovaBlastEntity::new, MobCategory.MISC).noSummon().sized(.01F, .01F).clientTrackingRange(0).updateInterval(20).build(ThermalShockReforged.MOD_ID + ":supernova_blast_task"));
    public static final RegistryObject<EntityType<com.hp.thermalshockreforged.entity.projectile.LiteprismDiskProjectileEntity>> LITEPRISM_DISK_PROJECTILE = TYPES.register("liteprism_disk_projectile", () -> EntityType.Builder.<com.hp.thermalshockreforged.entity.projectile.LiteprismDiskProjectileEntity>of(com.hp.thermalshockreforged.entity.projectile.LiteprismDiskProjectileEntity::new, MobCategory.MISC).sized(.5F, .5F).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(1).build(ThermalShockReforged.MOD_ID + ":liteprism_disk_projectile"));
    public static final RegistryObject<EntityType<DiskResonanceEntity>> DISK_RESONANCE = TYPES.register("disk_resonance_task", () -> EntityType.Builder.<DiskResonanceEntity>of(DiskResonanceEntity::new, MobCategory.MISC).noSummon().sized(.01F, .01F).clientTrackingRange(0).updateInterval(20).build(ThermalShockReforged.MOD_ID + ":disk_resonance_task"));
    public static final RegistryObject<BuzzsawItem> BUZZSAW = ITEMS.register("buzzsaw", BuzzsawItem::new);
    public static final RegistryObject<LiteprismLaserItem> LITEPRISM_LASER = ITEMS.register("liteprism_laser", LiteprismLaserItem::new);
    public static final RegistryObject<CoreEjectFlareGunItem> CORE_EJECT_FLARE_GUN = ITEMS.register("core_eject_flare_gun", CoreEjectFlareGunItem::new);
    public static final RegistryObject<EntityType<com.hp.thermalshockreforged.entity.weaponcore.FlareGunCoreEntity>> FLARE_GUN_CORE = TYPES.register("flare_gun_core", () -> EntityType.Builder.<com.hp.thermalshockreforged.entity.weaponcore.FlareGunCoreEntity>of(com.hp.thermalshockreforged.entity.weaponcore.FlareGunCoreEntity::new, MobCategory.MONSTER).sized(.6F, .6F).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build(ThermalShockReforged.MOD_ID + ":flare_gun_core"));
    public static final RegistryObject<EntityType<FlareGunCycleEntity>> FLARE_GUN_CYCLE = TYPES.register("flare_gun_cycle_task", () -> EntityType.Builder.<FlareGunCycleEntity>of(FlareGunCycleEntity::new, MobCategory.MISC).noSummon().sized(.01F, .01F).clientTrackingRange(0).updateInterval(20).build(ThermalShockReforged.MOD_ID + ":flare_gun_cycle_task"));
    public static final RegistryObject<EntityType<BuzzsawSweepEntity>> BUZZSAW_SWEEP = TYPES.register("buzzsaw_sweep_task", () -> EntityType.Builder.<BuzzsawSweepEntity>of(BuzzsawSweepEntity::new, MobCategory.MISC).noSummon().sized(.01F, .01F).clientTrackingRange(0).updateInterval(20).build(ThermalShockReforged.MOD_ID + ":buzzsaw_sweep_task"));
    public static final RegistryObject<EntityType<BladeImpactEntity>> BLADE_IMPACT = TYPES.register("blade_impact_task", () -> EntityType.Builder.<BladeImpactEntity>of(BladeImpactEntity::new, MobCategory.MISC).noSummon().sized(.01F, .01F).clientTrackingRange(0).updateInterval(20).build(ThermalShockReforged.MOD_ID + ":blade_impact_task"));
    public static final RegistryObject<ZerkerGauntletItem> TITANIUM_MACE = ITEMS.register("titanium_mace", ZerkerGauntletItem::new);
    public static final RegistryObject<CarborGlItem> CARBOR_GL = ITEMS.register("carbor_gl", CarborGlItem::new);
    public static final RegistryObject<VolcanoItem> VOLCANO = ITEMS.register("volcano", VolcanoItem::new);
    public static final RegistryObject<ThermoblasterItem> COBALT_THERMOBLASTER = ITEMS.register("cobalt_thermoblaster", () -> new ThermoblasterItem(false));
    public static final RegistryObject<ThermoblasterItem> ZENITH_THERMOBLASTER = ITEMS.register("zenith_thermoblaster", () -> new ThermoblasterItem(true));
    public static final RegistryObject<EntityType<ThermoblasterBurstEntity>> THERMOBLASTER_BURST = TYPES.register("thermoblaster_burst_task", () -> EntityType.Builder.<ThermoblasterBurstEntity>of(ThermoblasterBurstEntity::new, MobCategory.MISC).noSummon().sized(.01F, .01F).clientTrackingRange(0).updateInterval(20).build(ThermalShockReforged.MOD_ID + ":thermoblaster_burst_task"));
    public static final RegistryObject<EntityType<VolcanoBurstEntity>> VOLCANO_BURST = TYPES.register("volcano_burst_task", () -> EntityType.Builder.<VolcanoBurstEntity>of(VolcanoBurstEntity::new, MobCategory.MISC).noSummon().sized(.01F, .01F).clientTrackingRange(0).updateInterval(20).build(ThermalShockReforged.MOD_ID + ":volcano_burst_task"));
    public static final RegistryObject<ElementalBladeItem> SHOCK_STICK = ITEMS.register("shock_stick", () -> new ElementalBladeItem(ElementalBladeItem.Kind.SHOCK_STICK));
    public static final RegistryObject<ElementalBladeItem> KNIGHTS_EDGE = ITEMS.register("knights_edge", () -> new ElementalBladeItem(ElementalBladeItem.Kind.KNIGHTS_EDGE));
    public static final RegistryObject<EntityType<MagneticCycleSoundEntity>> MAGNETIC_CYCLE_SOUND = TYPES.register("magnetic_cycle_sound_task", () -> EntityType.Builder.<MagneticCycleSoundEntity>of(MagneticCycleSoundEntity::new, MobCategory.MISC).noSummon().sized(.01F, .01F).clientTrackingRange(0).updateInterval(20).build(ThermalShockReforged.MOD_ID + ":magnetic_cycle_sound_task"));
    public static final RegistryObject<MagneticCrossbowItem> MAGNETIC_CROSSBOW = ITEMS.register("magnetic_crossbow", () -> new MagneticCrossbowItem());
    public static final RegistryObject<MagneticCrossbowItem> ZENITH_CROSSBOW = ITEMS.register("zenith_crossbow", () -> new MagneticCrossbowItem(true));
    public static final RegistryObject<EntityType<FirearmBulletEntity>> FLINTSTEEL_RIFLE_BULLET = bullet("flintsteel_rifle_bullet");
    public static final RegistryObject<EntityType<FirearmBulletEntity>> HAILFALL_BULLET = bullet("hailfall_bullet");
    public static final RegistryObject<EntityType<RifleCycleSoundEntity>> RIFLE_CYCLE_SOUND = TYPES.register("rifle_cycle_sound_task", () -> EntityType.Builder.<RifleCycleSoundEntity>of(RifleCycleSoundEntity::new, MobCategory.MISC).noSummon().sized(.01F, .01F).clientTrackingRange(0).updateInterval(20).build(ThermalShockReforged.MOD_ID + ":rifle_cycle_sound_task"));
    public static final RegistryObject<EntityType<SpeleothemSoundEntity>> SPELEOTHEM_SOUND = TYPES.register("speleothem_sound_task", () -> EntityType.Builder.<SpeleothemSoundEntity>of(SpeleothemSoundEntity::new, MobCategory.MISC).noSummon().sized(.01F, .01F).clientTrackingRange(0).updateInterval(20).build(ThermalShockReforged.MOD_ID + ":speleothem_sound_task"));
    public static final RegistryObject<FirearmItem> FLINTSTEEL_RIFLE = ITEMS.register("flintsteel_rifle", () -> new FirearmItem(false));
    public static final RegistryObject<FirearmItem> HAILFALL = ITEMS.register("hailfall", () -> new FirearmItem(true));
    public static final RegistryObject<SpearItem> SPELEOTHEM = ITEMS.register("speleothem", () -> new SpearItem(SpearItem.Kind.SPELEOTHEM));
    public static final RegistryObject<SpearItem> RUBY_SPEAR = ITEMS.register("ruby_spear", () -> new SpearItem(SpearItem.Kind.RUBY));
    public static final RegistryObject<SpearItem> CARBORUNDUM_SPEAR = ITEMS.register("carborundum_spear", () -> new SpearItem(SpearItem.Kind.CARBORUNDUM));
    public static final RegistryObject<SpearItem> BLOODSTONE_HALBERD = ITEMS.register("bloodstone_halberd", () -> new SpearItem(SpearItem.Kind.BLOODSTONE_HALBERD));
    public static final RegistryObject<SpearItem> CARBORUNDUM_HALBERD = ITEMS.register("carborundum_halberd", () -> new SpearItem(SpearItem.Kind.CARBORUNDUM_HALBERD));
    public static final RegistryObject<SpearItem> HI_VOLT_LANCE = ITEMS.register("hi_volt_lance", () -> new SpearItem(SpearItem.Kind.HI_VOLT));
    public static final RegistryObject<EntityType<HiVoltPulseEntity>> HI_VOLT_PULSE = TYPES.register("hi_volt_pulse_task", () -> EntityType.Builder.<HiVoltPulseEntity>of(HiVoltPulseEntity::new, MobCategory.MISC).noSummon().sized(.01F, .01F).clientTrackingRange(0).updateInterval(20).build(ThermalShockReforged.MOD_ID + ":hi_volt_pulse_task"));
    public static final RegistryObject<ZapGauntletItem> ZAP_GAUNTLET = ITEMS.register("zap_gauntlet", ZapGauntletItem::new);
    public static final RegistryObject<RustyEdgeItem> RUSTY_EDGE = ITEMS.register("rusty_edge", RustyEdgeItem::new);
    public static final RegistryObject<BlindingLanternItem> BLINDING_LANTERN = ITEMS.register("blinding_lantern", BlindingLanternItem::new);
    public static final RegistryObject<ThistleBowItem> THISTLE_BOW = ITEMS.register("thistle_bow", ThistleBowItem::new);
    public static final RegistryObject<SimpleElementalWeaponItem> FROZEN_BLADE = ITEMS.register("frozen_blade", () -> new SimpleElementalWeaponItem("frozen_blade"));
    public static final RegistryObject<SimpleElementalWeaponItem> MOLTEN_BAT = ITEMS.register("molten_bat", () -> new SimpleElementalWeaponItem("molten_bat"));
    public static final RegistryObject<SickleItem> STRATOSILVER_SICKLE = ITEMS.register("stratosilver_sickle", () -> new SickleItem("stratosilver_sickle", 5800, 50, "stratus_alloy", 4, 8));

    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registry.MOB_EFFECT_REGISTRY, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<MobEffect> SICKLE_WOUND = EFFECTS.register("sickle_wound_buildup", SickleItem.WoundEffect::new);
    public static final RegistryObject<MobEffect> LITEPRISM_BUILDUP = EFFECTS.register("liteprism_buildup", LiteprismBuildupEffect::new);
    public static final RegistryObject<SickleItem> RUBY_SICKLE = ITEMS.register("ruby_sickle", () -> new SickleItem("ruby_sickle", 1200, 10, "ruby"));
    public static final RegistryObject<SickleItem> BLOODSTONE_SICKLE = ITEMS.register("bloodstone_sickle", () -> new SickleItem("bloodstone_sickle", 1500, 8, "bloodstone"));
    public static final RegistryObject<SickleItem> CARBORUNDUM_SICKLE = ITEMS.register("carborundum_sickle", () -> new SickleItem("carborundum_sickle", 900, 15, "carborundum", 4.5F, 16));
    private WeaponContent() { }
    private static RegistryObject<EntityType<FirearmBulletEntity>> bullet(String id) {
        return TYPES.register(id, () -> EntityType.Builder.<FirearmBulletEntity>of(FirearmBulletEntity::new, MobCategory.MISC).sized(.5F, .5F).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(1).build(ThermalShockReforged.MOD_ID + ":" + id));
    }

    public static void register(IEventBus bus) {
        ITEMS.register(bus); EFFECTS.register(bus); TYPES.register(bus); PARTICLES.register(bus);
        bus.addListener(WeaponContent::coreAttributes);
        MinecraftForge.EVENT_BUS.addListener(HeldWeaponState::tick);
        MinecraftForge.EVENT_BUS.addListener(HeldWeaponState::join);
        MinecraftForge.EVENT_BUS.addListener(HeldWeaponState::attack);
        MinecraftForge.EVENT_BUS.addListener(HeldWeaponState::interact);
        MinecraftForge.EVENT_BUS.addListener(HeldWeaponState::interactSpecific);
        MinecraftForge.EVENT_BUS.addListener(WeaponContent::serverTick);
        MinecraftForge.EVENT_BUS.addListener(WeaponContent::serverStopped);
    }

    public static void pruneAnimations() { THISTLE_BOW.get().pruneAnimations(); CARBOR_GL.get().pruneAnimations(); CORE_EJECT_FLARE_GUN.get().pruneAnimations(); LITEPRISM_LASER.get().pruneAnimations(); BUZZSAW.get().pruneAnimations(); COBALT_THERMOBLASTER.get().pruneAnimations(); ZENITH_THERMOBLASTER.get().pruneAnimations(); HI_VOLT_LANCE.get().pruneAnimations(); TITANIUM_MACE.get().pruneAnimations(); VOLCANO.get().pruneAnimations(); MAGNETIC_CROSSBOW.get().pruneAnimations(); ZENITH_CROSSBOW.get().pruneAnimations(); BLINDING_LANTERN.get().pruneAnimations(); ZAP_GAUNTLET.get().pruneAnimations(); FLINTSTEEL_RIFLE.get().pruneAnimations(); HAILFALL.get().pruneAnimations(); SPELEOTHEM.get().pruneAnimations(); RUBY_SPEAR.get().pruneAnimations(); CARBORUNDUM_SPEAR.get().pruneAnimations(); BLOODSTONE_HALBERD.get().pruneAnimations(); CARBORUNDUM_HALBERD.get().pruneAnimations(); }
    public static void clearAnimations() { THISTLE_BOW.get().clearAnimations(); CARBOR_GL.get().clearAnimations(); CORE_EJECT_FLARE_GUN.get().clearAnimations(); LITEPRISM_LASER.get().clearAnimations(); BUZZSAW.get().clearAnimations(); COBALT_THERMOBLASTER.get().clearAnimations(); ZENITH_THERMOBLASTER.get().clearAnimations(); HI_VOLT_LANCE.get().clearAnimations(); TITANIUM_MACE.get().clearAnimations(); VOLCANO.get().clearAnimations(); MAGNETIC_CROSSBOW.get().clearAnimations(); ZENITH_CROSSBOW.get().clearAnimations(); BLINDING_LANTERN.get().clearAnimations(); ZAP_GAUNTLET.get().clearAnimations(); FLINTSTEEL_RIFLE.get().clearAnimations(); HAILFALL.get().clearAnimations(); SPELEOTHEM.get().clearAnimations(); RUBY_SPEAR.get().clearAnimations(); CARBORUNDUM_SPEAR.get().clearAnimations(); BLOODSTONE_HALBERD.get().clearAnimations(); CARBORUNDUM_HALBERD.get().clearAnimations(); }
    private static void coreAttributes(net.minecraftforge.event.entity.EntityAttributeCreationEvent event) {
        event.put(PRISMATIC_SUPERNOVA.get(), com.hp.thermalshockreforged.entity.weaponcore.PrismaticSupernovaEntity.createAttributes().build());
        event.put(FLARE_GUN_CORE.get(), com.hp.thermalshockreforged.entity.weaponcore.FlareGunCoreEntity.createAttributes().build());
    }
    private static void serverTick(ServerTickEvent event) {
        if (event.phase != net.minecraftforge.event.TickEvent.Phase.END) return; pruneAnimations(); }
    private static void serverStopped(ServerStoppedEvent event) { clearAnimations(); }
}
