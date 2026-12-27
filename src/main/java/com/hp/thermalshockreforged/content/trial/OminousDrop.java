package com.hp.thermalshockreforged.content.trial;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.network.NetworkHooks;

public final class OminousDrop extends Entity implements ItemSupplier {
    private static final EntityDataAccessor<ItemStack> STACK = SynchedEntityData.defineId(OminousDrop.class, EntityDataSerializers.ITEM_STACK);
    private int remaining;

    public OminousDrop(EntityType<? extends OminousDrop> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    void prepare(ItemStack item) {
        entityData.set(STACK, item);
        remaining = 60 + random.nextInt(61);
    }

    @Override protected void defineSynchedData() { entityData.define(STACK, ItemStack.EMPTY); }
    @Override public ItemStack getItem() { return entityData.get(STACK); }
    @Override public Packet<?> getAddEntityPacket() { return NetworkHooks.getEntitySpawningPacket(this); }
    @Override public PushReaction getPistonPushReaction() { return PushReaction.IGNORE; }

    @Override protected void addAdditionalSaveData(CompoundTag tag) {
        tag.put("item", getItem().save(new CompoundTag()));
        tag.putInt("spawn_item_after_ticks", remaining);
    }

    @Override protected void readAdditionalSaveData(CompoundTag tag) {
        entityData.set(STACK, ItemStack.of(tag.getCompound("item")));
        remaining = tag.getInt("spawn_item_after_ticks");
    }

    @Override public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel server)) {
            if (tickCount % 5 == 0) {
                for (int n = 1 + random.nextInt(3); n > 0; n--)
                    level.addParticle(ParticleTypes.REVERSE_PORTAL, getX(), getY(), getZ(),
                            random.nextGaussian() * .5, random.nextGaussian() * .5, random.nextGaussian() * .5);
            }
            return;
        }
        if (--remaining == 36)
            server.playSound(null, blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 1, .6F);
        if (remaining > 0) return;
        var stack = getItem();
        if (!stack.isEmpty()) {
            Entity shot = release(server, stack);
            server.addFreshEntity(shot);
            server.gameEvent(shot, GameEvent.ENTITY_PLACE, blockPosition());
            server.playSound(null, blockPosition(), SoundEvents.DISPENSER_LAUNCH, SoundSource.NEUTRAL, 1, 1);
            server.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY(), getZ(), 18, .2, .2, .2, .05);
        }
        discard();
    }

    private Entity release(ServerLevel server, ItemStack stack) {
        if (stack.getItem() instanceof ThrowablePotionItem) {
            var potion = new ThrownPotion(server, getX(), getY(), getZ());
            potion.setItem(stack);
            potion.shoot(0, -1, 0, 1.375F, 3);
            return potion;
        }
        if (stack.getItem() instanceof ArrowItem) {
            AbstractArrow arrow;
            if (stack.is(Items.SPECTRAL_ARROW)) arrow = new SpectralArrow(server, getX(), getY(), getZ());
            else {
                var shot = new Arrow(server, getX(), getY(), getZ());
                shot.setEffectsFromItem(stack);
                arrow = shot;
            }
            arrow.pickup = AbstractArrow.Pickup.ALLOWED;
            arrow.shoot(0, -1, 0, 1.1F, 6);
            return arrow;
        }
        if (stack.is(Items.FIRE_CHARGE)) return new SmallFireball(server, getX(), getY(), getZ(), 0, -1, 0);
        return new ItemEntity(server, getX(), getY(), getZ(), stack.copy());
    }
}
