package com.hp.thermalshockreforged.client;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.client.fluids.FluidClient;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import com.hp.thermalshockreforged.client.growth.GrowthRenderers;
import com.hp.thermalshockreforged.client.ice.IceRenderers;
import com.hp.thermalshockreforged.client.icesquad.IceSquadRenderers;
import com.hp.thermalshockreforged.client.icesquad.StriderRenderers;
import com.hp.thermalshockreforged.client.icesquad.BastionRenderers;
import com.hp.thermalshockreforged.client.icesquad.PodRenderers;
import com.hp.thermalshockreforged.client.doors.SpecialDoorRenderers;
import com.hp.thermalshockreforged.client.decor.geo.GeoDecorRenderers;
import com.hp.thermalshockreforged.client.hunters.HuntersRenderers;
import com.hp.thermalshockreforged.client.decor.nativeblocks.DeskPhotoScreen;
import com.hp.thermalshockreforged.content.decor.nativeblocks.NativeDecorContent;
import com.hp.thermalshockreforged.entity.ModEntities;
import com.hp.thermalshockreforged.client.attack.AttackCarrierRenderer;
import com.hp.thermalshockreforged.client.particle.ZapAttackParticle;
import com.hp.thermalshockreforged.client.particle.TeleportFlashParticle;
import com.hp.thermalshockreforged.client.particle.AaaStationaryParticle;
import com.hp.thermalshockreforged.world.LoqendiaContent;
import net.minecraft.client.particle.ParticleRenderType;
import com.hp.thermalshockreforged.client.cavebloomer.CavebloomerClient;
import com.hp.thermalshockreforged.client.fauna.FaunaRenderers;
import com.hp.thermalshockreforged.client.status.StatusClient;
import com.hp.thermalshockreforged.client.armor.ArmorClient;
import com.hp.thermalshockreforged.client.infestation.InfestationRenderers;
import com.hp.thermalshockreforged.client.snobol.SnobolRenderers;
import com.hp.thermalshockreforged.client.ecosystem.EcosystemRenderers;
import com.hp.thermalshockreforged.client.ambient.AmbientRenderers;
import com.hp.thermalshockreforged.client.lights.LightsRenderers;
import com.hp.thermalshockreforged.client.spore.SporeRenderers;
import com.hp.thermalshockreforged.client.sootle.SootleRenderers;
import com.hp.thermalshockreforged.client.gardenling.GardenlingRenderers;
import com.hp.thermalshockreforged.client.farming.FarmingRenderers;
import com.hp.thermalshockreforged.client.mangler.ManglerRenderers;
import com.hp.thermalshockreforged.client.weapons.WeaponClient;
import com.hp.thermalshockreforged.client.status.aura.AuraClient;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;

@EventBusSubscriber(modid = ThermalShockReforged.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class ClientEvents {
    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        TrialCageRenderer.register(event);
        com.hp.thermalshockreforged.client.remainingcombat.RemainingCombatClient.renderers(event);
        com.hp.thermalshockreforged.client.outcrops.OutcropRenderers.register(event);
        com.hp.thermalshockreforged.client.gaze.GazeRenderers.register(event);
        com.hp.thermalshockreforged.client.squall.SquallRenderers.register(event);
        com.hp.thermalshockreforged.client.huntress.HuntressRenderers.register(event);
        com.hp.thermalshockreforged.client.benzor.BenzorRenderer.register(event);
        com.hp.thermalshockreforged.client.maiden.MaidenRenderer.register(event);
        com.hp.thermalshockreforged.client.icidroviathan.IcidroviathanRenderer.register(event);
        com.hp.thermalshockreforged.client.effigy.EffigyRenderer.register(event);
        com.hp.thermalshockreforged.client.moonoid.LunarFaunaRenderers.register(event);
        com.hp.thermalshockreforged.client.sopel.HighDirectorSopelRenderer.register(event);
        com.hp.thermalshockreforged.client.sentrarius.SentrariusRenderer.register(event);
        com.hp.thermalshockreforged.client.flashring.BlindingLanternFlashRingRenderer.register(event);
        com.hp.thermalshockreforged.client.giantlaser.GiantLaserTestRenderer.register(event);
        com.hp.thermalshockreforged.client.whisper.PassiveTrioRenderers.register(event);
        com.hp.thermalshockreforged.client.titans.TitanRenderers.register(event);
        com.hp.thermalshockreforged.client.beetles.BeetleRenderers.register(event);
        com.hp.thermalshockreforged.client.monolith.MonolithRenderers.register(event);
        com.hp.thermalshockreforged.client.gravers.GraverRenderers.register(event);
        com.hp.thermalshockreforged.client.glastrekker.GlastrekkerRenderers.register(event);
        event.registerEntityRenderer(com.hp.thermalshockreforged.entity.titans.TitanContent.SWING.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        event.registerEntityRenderer(com.hp.thermalshockreforged.content.weapons.WeaponContent.BLADE_IMPACT.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        event.registerEntityRenderer(com.hp.thermalshockreforged.content.weapons.WeaponContent.PRISMATIC_SUPERNOVA.get(), com.hp.thermalshockreforged.client.weapons.PrismaticSupernovaRenderer::new);
        event.registerEntityRenderer(com.hp.thermalshockreforged.content.weapons.WeaponContent.SUPERNOVA_BLAST.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        event.registerEntityRenderer(com.hp.thermalshockreforged.content.weapons.WeaponContent.VOLCANO_BURST.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        event.registerEntityRenderer(com.hp.thermalshockreforged.content.weapons.WeaponContent.HI_VOLT_PULSE.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        event.registerEntityRenderer(com.hp.thermalshockreforged.content.weapons.WeaponContent.THERMOBLASTER_BURST.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        event.registerEntityRenderer(com.hp.thermalshockreforged.content.weapons.WeaponContent.BUZZSAW_SWEEP.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        event.registerEntityRenderer(com.hp.thermalshockreforged.content.weapons.WeaponContent.FLARE_GUN_CYCLE.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        event.registerEntityRenderer(com.hp.thermalshockreforged.content.weapons.WeaponContent.FLARE_GUN_CORE.get(), com.hp.thermalshockreforged.client.weapons.FlareGunCoreRenderer::new);
        event.registerEntityRenderer(com.hp.thermalshockreforged.content.weapons.WeaponContent.DISK_RESONANCE.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        event.registerEntityRenderer(com.hp.thermalshockreforged.content.weapons.WeaponContent.LITEPRISM_DISK_PROJECTILE.get(), com.hp.thermalshockreforged.client.weapons.LiteprismDiskRenderer::new);
        event.registerEntityRenderer(com.hp.thermalshockreforged.content.machines.MachineContent.BLASPHEMER_PROCESS.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        com.hp.thermalshockreforged.client.weapons.FirearmBulletRenderer.register(event);
        event.registerEntityRenderer(com.hp.thermalshockreforged.entity.sanctum.SanctumContent.CORE_ACTIVATION.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        event.registerEntityRenderer(com.hp.thermalshockreforged.entity.sanctum.SanctumContent.FIRE_BOMB_ACTIVATION.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        event.registerEntityRenderer(com.hp.thermalshockreforged.entity.sanctum.SanctumContent.GUARDIAN_PYLON.get(), com.hp.thermalshockreforged.client.sanctum.GuardianPylonRenderer::new);
        event.registerEntityRenderer(com.hp.thermalshockreforged.entity.sanctum.SanctumContent.PYLON_ACTIVATION.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        event.registerEntityRenderer(com.hp.thermalshockreforged.entity.sanctum.SanctumContent.KILOLYTE.get(), com.hp.thermalshockreforged.client.sanctum.KilolyteRenderer::new);
        event.registerEntityRenderer(com.hp.thermalshockreforged.entity.sanctum.SanctumContent.KILOLYTE_ATTACK.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        event.registerEntityRenderer(com.hp.thermalshockreforged.entity.sanctum.SanctumContent.FROSTILYTE_GUNNER.get(), com.hp.thermalshockreforged.client.sanctum.FrostilyteGunnerRenderer::new);
        event.registerEntityRenderer(com.hp.thermalshockreforged.entity.sanctum.SanctumContent.GUNNER_VOLLEY.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        event.registerEntityRenderer(com.hp.thermalshockreforged.entity.sanctum.SanctumContent.RIPPLE.get(), com.hp.thermalshockreforged.client.sanctum.RippleRenderer::new);
        event.registerEntityRenderer(com.hp.thermalshockreforged.entity.sanctum.SanctumContent.SANCTUM_RIPPLE.get(), com.hp.thermalshockreforged.client.sanctum.RippleRenderer::new);
        event.registerEntityRenderer(com.hp.thermalshockreforged.entity.sanctum.SanctumContent.ERR.get(), com.hp.thermalshockreforged.client.sanctum.ErrFieldRenderer::new);
        event.registerEntityRenderer(com.hp.thermalshockreforged.entity.sanctum.SanctumContent.RIPPLE_CAST.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        event.registerEntityRenderer(com.hp.thermalshockreforged.entity.sanctum.SanctumContent.ERRANT.get(), com.hp.thermalshockreforged.client.sanctum.ErrantRenderer::new);
        event.registerEntityRenderer(com.hp.thermalshockreforged.entity.sanctum.SanctumContent.SANCTUM_ERRANT.get(), com.hp.thermalshockreforged.client.sanctum.ErrantRenderer::new);
        com.hp.thermalshockreforged.client.npc.laut.LautClient.renderers(event);
        com.hp.thermalshockreforged.client.npc.portrait.PortraitClient.renderers(event);
        com.hp.thermalshockreforged.client.npc.ly.LyClient.renderers(event);
        com.hp.thermalshockreforged.client.npc.florist.FloristClient.renderers(event);
        com.hp.thermalshockreforged.client.npc.shutterbug.ShutterbugClient.renderers(event);
        com.hp.thermalshockreforged.client.npc.concierge.ConciergeClient.renderers(event);
        com.hp.thermalshockreforged.client.kofoni.KofoniClient.renderers(event);
        com.hp.thermalshockreforged.client.qo.QoClient.renderers(event);
        com.hp.thermalshockreforged.client.labmachinist.LabClient.renderers(event);
        CavebloomerClient.renderers(event);
        event.registerEntityRenderer(com.hp.thermalshockreforged.entity.cavebloomer.BloomlingBurstEntity.TYPE.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        event.registerEntityRenderer(com.hp.thermalshockreforged.content.atlas.AtlasContent.ACTIVATION.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        event.registerEntityRenderer(com.hp.thermalshockreforged.content.labworldgen.LabWorldgenContent.DISSOLVER_CYCLE.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        event.registerEntityRenderer(com.hp.thermalshockreforged.content.reactor.ReactorContent.SEQUENCE.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        event.registerEntityRenderer(com.hp.thermalshockreforged.content.weatherutility.WeatherUtilityContent.PURIFIER_PULSE.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        event.registerEntityRenderer(com.hp.thermalshockreforged.content.icebreaker.IcebreakerContent.ICEBREAKER_PULSE.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        event.registerEntityRenderer(com.hp.thermalshockreforged.content.weapons.WeaponContent.MAGNETIC_CYCLE_SOUND.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        event.registerEntityRenderer(com.hp.thermalshockreforged.content.food.FerroCakeConsumption.TYPE.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        com.hp.thermalshockreforged.client.springslime.SpringslimeRenderers.register(event);
        event.registerEntityRenderer(com.hp.thermalshockreforged.world.thermite.ThermiteContent.DETONATION.get(), ThermiteDetonationRenderer::new);
        event.registerEntityRenderer(com.hp.thermalshockreforged.entity.pots.PotContent.SKULLSCOR.get(), com.hp.thermalshockreforged.client.pots.SkullscorRenderer::new);
        FaunaRenderers.register(event);
        com.hp.thermalshockreforged.client.jellercel.JellercelRenderers.register(event);
        InfestationRenderers.register(event);
        SnobolRenderers.register(event);
        EcosystemRenderers.register(event);
        AmbientRenderers.register(event);
        LightsRenderers.register(event);
        SporeRenderers.register(event);
        SootleRenderers.register(event);
        GardenlingRenderers.register(event);
        ManglerRenderers.register(event);
        HuntersRenderers.register(event);
        IceRenderers.register(event);
        IceSquadRenderers.register(event);
        com.hp.thermalshockreforged.client.protoi.ProtoiRenderers.register(event);
        com.hp.thermalshockreforged.client.orb.OrbRenderers.register(event);
        com.hp.thermalshockreforged.client.projectile.ProjectileRenderers.register(event);
        StriderRenderers.register(event);
        BastionRenderers.register(event);
        PodRenderers.register(event);
        GeoDecorRenderers.register(event);
        SpecialDoorRenderers.register(event);
        FarmingRenderers.register(event);
        GrowthRenderers.register(event);
        event.registerEntityRenderer(ModEntities.PONDLER.get(), PondlerRenderer::new);
        event.registerEntityRenderer(ModEntities.PROBOSKER.get(), ProboskerRenderer::new);
        event.registerEntityRenderer(ModEntities.SCARLET_RAY.get(), ScarletRayRenderer::new);
        event.registerEntityRenderer(ModEntities.CRYSTAL_KOI.get(), CrystalKoiRenderer::new);
        event.registerEntityRenderer(ModEntities.FORECAST.get(), ForecastRenderer::new);
        event.registerEntityRenderer(ModEntities.GALVANITE.get(), GalvaniteRenderer::new);
        event.registerEntityRenderer(com.hp.thermalshockreforged.entity.teslareed.TeslaReedContent.TESLA_REED.get(), com.hp.thermalshockreforged.client.teslareed.TeslaReedRenderer::new);
        event.registerEntityRenderer(com.hp.thermalshockreforged.entity.teslareed.TeslaReedContent.PULSE.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        event.registerEntityRenderer(com.hp.thermalshockreforged.entity.electricsphere.ElectricSphereContent.ELECTRIC_SPHERE.get(), com.hp.thermalshockreforged.client.electricsphere.ElectricSphereRenderer::new);
        event.registerEntityRenderer(com.hp.thermalshockreforged.entity.ribbonblade.RibbonbladeContent.RIBBONBLADE.get(), com.hp.thermalshockreforged.client.ribbonblade.RibbonbladeRenderer::new);
        event.registerEntityRenderer(com.hp.thermalshockreforged.entity.ribbonblade.RibbonbladeContent.ACTION.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        event.registerEntityRenderer(ModEntities.ZAP.get(), AttackCarrierRenderer::new);
        event.registerEntityRenderer(com.hp.thermalshockreforged.entity.ZapDetonationEntity.TYPE.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
    }
    @SubscribeEvent
    public static void firearmLayers(EntityRenderersEvent.RegisterLayerDefinitions event) { com.hp.thermalshockreforged.client.weapons.FirearmBulletRenderer.layers(event); com.hp.thermalshockreforged.client.weapons.LiteprismDiskRenderer.layers(event); com.hp.thermalshockreforged.client.projectile.NetBulletRenderer.layers(event); }

    @SubscribeEvent
    public static void orbLayers(EntityRenderersEvent.RegisterLayerDefinitions event) { com.hp.thermalshockreforged.client.orb.OrbRenderers.layers(event); }

    @SubscribeEvent
    public static void dimensionEffects(net.minecraftforge.client.event.RegisterDimensionSpecialEffectsEvent event) {
        event.register(com.hp.thermalshockreforged.content.atlas.AtlasContent.PALACE.location(), new net.minecraft.client.renderer.DimensionSpecialEffects(Float.NaN, true, net.minecraft.client.renderer.DimensionSpecialEffects.SkyType.NORMAL, false, false) {
            @Override public net.minecraft.world.phys.Vec3 getBrightnessDependentFogColor(net.minecraft.world.phys.Vec3 color, float sunHeight) { return net.minecraft.world.phys.Vec3.ZERO; }
            @Override public boolean isFoggyAt(int x, int y) { return false; }
        });
        event.register(LoqendiaContent.LOQENDIA_ID, new net.minecraft.client.renderer.DimensionSpecialEffects(150, true, net.minecraft.client.renderer.DimensionSpecialEffects.SkyType.NORMAL, false, false) {
            @Override public net.minecraft.world.phys.Vec3 getBrightnessDependentFogColor(net.minecraft.world.phys.Vec3 color, float sunHeight) {
                return color.multiply(sunHeight * 0.94 + 0.06, sunHeight * 0.94 + 0.06, sunHeight * 0.91 + 0.09);
            }
            @Override public boolean isFoggyAt(int x, int y) { return false; }
        });
    }

    @SubscribeEvent
    public static void screensSetup(net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent setup) {
        setup.enqueueWork(() -> screens(new com.hp.thermalshockreforged.client.ClientBindings()));
    }

    public static void screens(com.hp.thermalshockreforged.client.ClientBindings event) {
        event.register(com.hp.thermalshockreforged.content.winter.CallingCards.WARN.get(), MoveScreen::new);
        event.register(com.hp.thermalshockreforged.content.winter.CallingCards.MOVED.get(), MoveScreen::new);
        event.register(com.hp.thermalshockreforged.content.centrifuge.CentrifugeContent.MENU.get(), com.hp.thermalshockreforged.client.centrifuge.CentrifugeScreen::new);
        com.hp.thermalshockreforged.client.whisper.WhisperScreen.register(event);
        com.hp.thermalshockreforged.client.npc.laut.LautClient.screens(event);
        com.hp.thermalshockreforged.client.npc.portrait.PortraitClient.screens(event);
        com.hp.thermalshockreforged.client.npc.ly.LyClient.screens(event);
        com.hp.thermalshockreforged.client.npc.sopel.SopelScreen.register(event);
        com.hp.thermalshockreforged.client.npc.florist.FloristClient.screens(event);
        com.hp.thermalshockreforged.client.npc.shutterbug.ShutterbugClient.screens(event);
        com.hp.thermalshockreforged.client.npc.concierge.ConciergeClient.screens(event);
        com.hp.thermalshockreforged.client.kofoni.KofoniClient.screens(event);
        com.hp.thermalshockreforged.client.qo.QoClient.screens(event);
        com.hp.thermalshockreforged.client.labmachinist.LabClient.screens(event);
        com.hp.thermalshockreforged.client.npc.huntress.HuntressScreen.register(event);
        com.hp.thermalshockreforged.client.npc.benzor.BenzorScreen.register(event);
        com.hp.thermalshockreforged.client.dialogue.DialogueScreen.register(event);
        com.hp.thermalshockreforged.client.remaininggui.RemainingGuiScreen.register(event);
        event.register(NativeDecorContent.DESK_PHOTO_SCREEN.get(), DeskPhotoScreen::new);
        event.register(com.hp.thermalshockreforged.content.atlas.AtlasContent.MENU.get(), com.hp.thermalshockreforged.client.atlas.AtlasScreen::new);
        event.register(com.hp.thermalshockreforged.content.decor.nativeblocks.NativeDecorContent.FABRICATOR_MENU.get(), com.hp.thermalshockreforged.client.decor.FabricatorScreen::new);
        com.hp.thermalshockreforged.client.legacyfabricator.LegacyFabricatorScreen.register(event);
    }

    @SubscribeEvent
    public static void extensionsSetup(net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent setup) {
        setup.enqueueWork(() -> extensions(new com.hp.thermalshockreforged.client.ClientBindings()));
    }

    public static void extensions(com.hp.thermalshockreforged.client.ClientBindings event) {
        com.hp.thermalshockreforged.client.remainingcombat.RemainingCombatClient.extensions(event);
        com.hp.thermalshockreforged.client.outcrops.OutcropRenderers.extensions(event);
        StatusClient.register(event);
        ArmorClient.extensions(event);
        com.hp.thermalshockreforged.client.armor.fabricated.FabricatedArmorClient.extensions(event);
        LightsRenderers.extensions(event);
        SporeRenderers.extensions(event);
        WeaponClient.extensions(event);
        com.hp.thermalshockreforged.client.labmachinist.LabClient.extensions(event);
        AuraClient.extensions(event);
        FaunaRenderers.extensions(event);
        FarmingRenderers.extensions(event);
        GrowthRenderers.extensions(event);
        FluidClient.extensions(event);
        GeoDecorRenderers.extensions(event);
        SpecialDoorRenderers.extensions(event);
    }

    @SubscribeEvent
    public static void armorKeys(net.minecraftforge.client.event.RegisterKeyMappingsEvent event) {
        com.hp.thermalshockreforged.client.armor.fabricated.FabricatedArmorClient.keys(event);
    }

    @SubscribeEvent
    public static void particles(RegisterParticleProvidersEvent event) {
        com.hp.thermalshockreforged.client.remainingcombat.RemainingCombatClient.particles(event);
        com.hp.thermalshockreforged.client.decor.geo.GeoDecorRenderers.particles(event);
        com.hp.thermalshockreforged.client.gaze.GazeRenderers.particles(event);
        com.hp.thermalshockreforged.client.squall.SquallRenderers.particles(event);
        com.hp.thermalshockreforged.client.icesquad.BastionRenderers.particles(event);
        event.register(com.hp.thermalshockreforged.combat.ElementalCombat.HIT_CRYO.get(), sprites -> new AaaStationaryParticle.Provider(sprites, "hitcryo", 0, ParticleRenderType.PARTICLE_SHEET_LIT, true));
        event.register(com.hp.thermalshockreforged.combat.ElementalCombat.HIT_PYRO.get(), sprites -> new AaaStationaryParticle.Provider(sprites, "hitpyro", 0, ParticleRenderType.PARTICLE_SHEET_LIT, true));
        event.register(com.hp.thermalshockreforged.combat.ElementalCombat.HIT_RESIST.get(), sprites -> new AaaStationaryParticle.Provider(sprites, "hitresist", 0, ParticleRenderType.PARTICLE_SHEET_LIT, true));
        event.register(com.hp.thermalshockreforged.content.weapons.WeaponContent.HIT_FERRO.get(), sprites -> new AaaStationaryParticle.Provider(sprites, "hitferro", 0, ParticleRenderType.PARTICLE_SHEET_LIT, true));
        event.register(com.hp.thermalshockreforged.content.weapons.WeaponContent.HIT_CLORO.get(), sprites -> new AaaStationaryParticle.Provider(sprites, "hitcloro", 0, ParticleRenderType.PARTICLE_SHEET_LIT, true));
        event.register(com.hp.thermalshockreforged.content.weapons.WeaponContent.BLUE_PLUS_BLAST.get(), com.hp.thermalshockreforged.client.particle.BluePlusBlastParticle.Provider::new);
        event.register(com.hp.thermalshockreforged.content.weapons.WeaponContent.BLOOD_SPLATTER.get(), sprites -> new AaaStationaryParticle.Provider(sprites, "bloodsplatter", 0, ParticleRenderType.PARTICLE_SHEET_OPAQUE, false, false, 1));
        event.register(com.hp.thermalshockreforged.content.weapons.WeaponContent.PRISM_CLUSTER.get(), sprites -> new AaaStationaryParticle.Provider(sprites, "prismcluster", 1, ParticleRenderType.PARTICLE_SHEET_OPAQUE, false, false, 1));
        event.register(com.hp.thermalshockreforged.content.armor.ArmorContent.PURPLE_SPARKLE.get(), com.hp.thermalshockreforged.client.armor.PurpleSparkleParticle.Provider::new);
        CavebloomerClient.particles(event);
        event.register(com.hp.thermalshockreforged.content.weapons.WeaponContent.LITEPRISM_BEAM.get(), com.hp.thermalshockreforged.client.weapons.LiteprismParticles.BeamProvider::new);
        event.register(com.hp.thermalshockreforged.content.weapons.WeaponContent.LITEPRISM_FLARE.get(), com.hp.thermalshockreforged.client.weapons.LiteprismParticles.FlareProvider::new);
        event.register(com.hp.thermalshockreforged.content.weapons.WeaponContent.LITEPRISM_SPARK.get(), com.hp.thermalshockreforged.client.weapons.LiteprismParticles.SparkProvider::new);
        event.register(com.hp.thermalshockreforged.entity.sanctum.SanctumContent.TURQ_EXPLODE.get(), sprites -> new AaaStationaryParticle.Provider(sprites, "turqexplode", 0, ParticleRenderType.PARTICLE_SHEET_OPAQUE, false, true, 0));
        event.register(com.hp.thermalshockreforged.entity.sanctum.SanctumContent.FIRE_BOMB_EFFECT.get(), sprites -> new AaaStationaryParticle.Provider(sprites, "firebomb", 0, ParticleRenderType.PARTICLE_SHEET_OPAQUE, false, true, 0));
        event.register(com.hp.thermalshockreforged.entity.sanctum.SanctumContent.FROST_RING.get(), sprites -> new AaaStationaryParticle.Provider(sprites, "frostring", 0, ParticleRenderType.PARTICLE_SHEET_LIT, true, false, 0));
        event.register(com.hp.thermalshockreforged.entity.sanctum.SanctumContent.ERR_EFFECT.get(), sprites -> new AaaStationaryParticle.Provider(sprites, "err", 0, ParticleRenderType.PARTICLE_SHEET_LIT, true, false, 0));
        event.register(ModEntities.ZAP_PARTICLE.get(), ZapAttackParticle.Provider::new);
        event.register(ModEntities.TELEPORT_FLASH.get(), TeleportFlashParticle.Provider::new);
        event.register(ModEntities.ORB_RED_MED.get(), sprites -> new AaaStationaryParticle.Provider(sprites, "redshortorb", 1, ParticleRenderType.PARTICLE_SHEET_OPAQUE, false, false, 0));
        event.register(ModEntities.ORB_RED_SMOL.get(), sprites -> new AaaStationaryParticle.Provider(sprites, "smallredshortorb", 1, ParticleRenderType.PARTICLE_SHEET_OPAQUE, false, true, 0));
        event.register(ModEntities.PROJECTILE_IMPACT.get(), sprites -> new AaaStationaryParticle.Provider(sprites, "crosshair", 0, ParticleRenderType.PARTICLE_SHEET_LIT, true, true, 1));
        event.register(ModEntities.BLOOD_PETAL.get(), com.hp.thermalshockreforged.client.particle.BloodPetalParticle.Provider::new);
        event.register(ModEntities.KILO_ATTACK.get(), sprites -> new AaaStationaryParticle.Provider(sprites, "kiloattack", 0, ParticleRenderType.PARTICLE_SHEET_LIT, true, true, 0));
        event.register(com.hp.thermalshockreforged.entity.electricsphere.ElectricSphereContent.ELECTRIC_GLOW.get(), com.hp.thermalshockreforged.client.electricsphere.ElectricGlowParticle.Provider::new);
        event.register(com.hp.thermalshockreforged.entity.orb.OrbContent.BLUE_X_BLAST.get(), com.hp.thermalshockreforged.client.particle.BlueXBlastParticle.Provider::new);
        event.register(com.hp.thermalshockreforged.entity.projectile.ProjectileContent.GREEN_PARTICLE.get(), com.hp.thermalshockreforged.client.particle.GreenParticle.Provider::new);
        event.register(com.hp.thermalshockreforged.entity.projectile.ProjectileContent.ORANGE_RING_BLAST.get(), com.hp.thermalshockreforged.client.particle.OrangeRingBlastParticle.Provider::new);
        event.register(com.hp.thermalshockreforged.entity.projectile.ProjectileContent.VOLCANO_SPARK.get(), sprites -> new AaaStationaryParticle.Provider(sprites, "volcanospark", 0, ParticleRenderType.PARTICLE_SHEET_LIT, true, false, 0));
        event.register(LoqendiaContent.GOLD_GLITTER.get(), sprites -> new AaaStationaryParticle.Provider(sprites, "goldglitter", 0, ParticleRenderType.PARTICLE_SHEET_LIT, true, false, 0));
        event.register(com.hp.thermalshockreforged.content.camera.CameraContent.CAM_PHOTO.get(), sprites -> new AaaStationaryParticle.Provider(sprites, "camphoto", 0, ParticleRenderType.PARTICLE_SHEET_LIT, true));
        FaunaRenderers.particles(event);
        for (String name : com.hp.thermalshockreforged.content.winter.WinterContent.EFFECTS) {
            var particle = net.minecraft.core.Registry.PARTICLE_TYPE.get(com.hp.thermalshockreforged.content.winter.WinterContent.id(name));
            if (particle instanceof net.minecraft.core.particles.SimpleParticleType type) {
                String effect = name.replace("_flame", "fire").replace("_", "");
                event.register(type, sprites -> new AaaStationaryParticle.Provider(sprites, effect, 0, ParticleRenderType.PARTICLE_SHEET_LIT, true));
            }
        }
        StatusClient.registerParticles(event);
        SnobolRenderers.particles(event);
        AmbientRenderers.particles(event);
        AuraClient.particles(event);
        PodRenderers.particles(event);
        event.register(com.hp.thermalshockreforged.content.reactor.ReactorContent.SHOCKWAVE.get(), sprites -> new AaaStationaryParticle.Provider(sprites, "shockwavereactor", 7, ParticleRenderType.PARTICLE_SHEET_LIT, true, true, 1));
        FarmingRenderers.particles(event);
    }

    @SubscribeEvent
    public static void itemColors(RegisterColorHandlersEvent.Item event) { FluidClient.colors(event); }

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) { event.enqueueWork(() -> {
        FarmingRenderers.layers(); FluidClient.layers();
        // 原版按方块注册渲染层，共用模型时仍需显式启用笼条间的透明区域。
        net.minecraft.client.renderer.ItemBlockRenderTypes.setRenderLayer(
                com.hp.thermalshockreforged.content.trial.TrialContent.BLOCK.get(), net.minecraft.client.renderer.RenderType.cutout());
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(ClientEvents::geoNameTag);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.client.event.ClientPlayerNetworkEvent.LoggingOut logout) -> { com.hp.thermalshockreforged.world.AltarProgressPayload.resetClient(); com.hp.thermalshockreforged.world.OreChoicePayload.resetClient(); com.hp.thermalshockreforged.world.ErrandMarkerPayload.resetClient(); });
    }); }


    // GeckoLib 3 的默认判定仅处理准星指向，补齐常显名称及队伍可见性。
    private static void geoNameTag(net.minecraftforge.client.event.RenderNameTagEvent event) {
        if (event.getResult() != net.minecraftforge.eventbus.api.Event.Result.DEFAULT
                || !(event.getEntityRenderer() instanceof software.bernie.geckolib3.renderers.geo.GeoEntityRenderer<?>)
                || !(event.getEntity() instanceof net.minecraft.world.entity.Mob mob)
                || !ThermalShockReforged.MOD_ID.equals(net.minecraft.core.Registry.ENTITY_TYPE.getKey(mob.getType()).getNamespace())) return;
        var mc = net.minecraft.client.Minecraft.getInstance();
        if (mc.player == null) return;
        var dispatcher = mc.getEntityRenderDispatcher();
        if (!mob.shouldShowName() && !(mob.hasCustomName() && mob == dispatcher.crosshairPickEntity)) return;
        double cutoff = mob.isDiscrete() ? 32 : 64;
        if (dispatcher.distanceToSqr(mob) >= cutoff * cutoff) return;
        boolean visible = !mob.isInvisibleTo(mc.player);
        var team = mob.getTeam();
        var viewer = mc.player.getTeam();
        boolean show = team == null
                ? net.minecraft.client.Minecraft.renderNames() && mob != mc.getCameraEntity() && visible && !mob.isVehicle()
                : switch (team.getNameTagVisibility()) {
                    case ALWAYS -> visible;
                    case NEVER -> false;
                    case HIDE_FOR_OTHER_TEAMS -> viewer == null ? visible : team.isAlliedTo(viewer) && (visible || team.canSeeFriendlyInvisibles());
                    case HIDE_FOR_OWN_TEAM -> visible && (viewer == null || !team.isAlliedTo(viewer));
                };
        event.setResult(show ? net.minecraftforge.eventbus.api.Event.Result.ALLOW : net.minecraftforge.eventbus.api.Event.Result.DENY);
    }
}
