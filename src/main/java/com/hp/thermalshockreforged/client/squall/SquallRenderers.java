package com.hp.thermalshockreforged.client.squall;

import com.hp.thermalshockreforged.entity.squall.SquallContent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;

public final class SquallRenderers {
    public static void register(EntityRenderersEvent.RegisterRenderers event) { event.registerEntityRenderer(SquallContent.SQUALL.get(), SquallRenderer::new); }
    public static void particles(RegisterParticleProvidersEvent event) {
        event.register(SquallContent.SMOKE.get(), sprites -> new com.hp.thermalshockreforged.client.particle.AaaStationaryParticle.Provider(sprites, "squallsmoke", 1, net.minecraft.client.particle.ParticleRenderType.PARTICLE_SHEET_OPAQUE, false, false, 0));
        event.register(SquallContent.WISP.get(), SquallParticles.WispProvider::new);
        event.register(SquallContent.MARK.get(), SquallParticles.MarkProvider::new);
        event.register(SquallContent.BURST.get(), SquallParticles.BurstProvider::new);
        event.register(SquallContent.BOLT.get(), SquallParticles.BoltProvider::new);
    }
    private SquallRenderers() { }
}
