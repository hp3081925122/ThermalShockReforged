package com.hp.thermalshockreforged.content.hyper;

import com.hp.thermalshockreforged.content.MaterialContent;
import com.hp.thermalshockreforged.content.status.StatusContent;
import com.hp.thermalshockreforged.entity.projectile.ShortBeamEntity;
import com.hp.thermalshockreforged.mixin.ArrowPiercingAccess;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class BloodysuckleBeam extends ShortBeamEntity {
    public BloodysuckleBeam(EntityType<? extends BloodysuckleBeam> type, Level level) { super(type, level); }

    @Override protected boolean thistle() { return false; }
    @Override protected ItemStack projectileItem() { return new ItemStack(MaterialContent.items().get("blood_vessel").get()); }

    public static void fire(ServerLevel level, LivingEntity owner, int charge) {
        var origin = owner.getEyePosition();
        var direction = owner.getLookAngle();
        for (int segment = 1; segment <= 10; segment++) {
            var point = origin.add(direction.scale(segment));
            BloodysuckleBeam beam = new BloodysuckleBeam(HyperContent.BLOODYSUCKLE_BEAM.get(), level);
            beam.setOwner(owner);
            beam.setPos(point);
            beam.setBaseDamage((float) (10 + .7 * charge));
            beam.setImpactKnockback(2);
            beam.setSilent(true);
            ((ArrowPiercingAccess) (Object) beam).thermalShockReforged$setPierceLevel((byte) 2);
            beam.shoot(direction.x, direction.y, direction.z, 1, 0);
            level.addFreshEntity(beam);
            level.sendParticles(StatusContent.BLOOD_SPIRAL.get(), point.x, point.y, point.z, 1, 0, 0, 0, 0);
        }
    }
}
