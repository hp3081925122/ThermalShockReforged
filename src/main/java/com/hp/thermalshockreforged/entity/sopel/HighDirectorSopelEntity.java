package com.hp.thermalshockreforged.entity.sopel;

import com.hp.thermalshockreforged.content.ModDamageTypes;
import com.hp.thermalshockreforged.content.npc.sopel.SopelContent;
import com.hp.thermalshockreforged.content.status.StatusContent;
import com.hp.thermalshockreforged.content.status.aura.AuraContent;
import com.hp.thermalshockreforged.entity.base.AnimatedMonsterEntity;
import com.hp.thermalshockreforged.entity.cavebloomer.CavebloomerContent;
import com.hp.thermalshockreforged.entity.squall.SquallContent;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.particles.*;
import net.minecraft.core.registries.*;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.tags.TagKey;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import static com.hp.thermalshockreforged.entity.sopel.SopelEntityContent.*;

public final class HighDirectorSopelEntity extends AnimatedMonsterEntity {
    private static final TagKey<EntityType<?>> RESIST = TagKey.create(Registries.ENTITY_TYPE, id("sopel_frost_twirl_resist"));
    private final ServerBossEvent bossInfo = new ServerBossEvent(getUUID(), getDisplayName(), BossEvent.BossBarColor.PINK, BossEvent.BossBarOverlay.NOTCHED_6);
    private enum Move { NONE, DASH, DOUBLE_DASH, TRIPLE_DASH, TWIRL, BARRAGE, BLUE_STRIKE, SCATTER, RED_STRIKE, SLASH, FAST_SLASH, LEAP, SUMMON }
    private Move move = Move.NONE;
    private int elapsed, duration, side;
    private boolean teleport, loaded, attributesApplied;
    private BlockPos home;
    private UUID victim;
    private Vec3 aim = Vec3.ZERO;
    private BlockPos soundPos = BlockPos.ZERO;

    public HighDirectorSopelEntity(EntityType<? extends HighDirectorSopelEntity> type, Level level) {
        super(type, level, "sopelsuit", 10000);
        setPersistenceRequired();
        if (!active()) setNoGravity(true);
    }
    public boolean active() { return getType() == SOPEL.get(); }
    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 400).add(Attributes.ARMOR, 12)
                .add(Attributes.ATTACK_DAMAGE, 3).add(Attributes.MOVEMENT_SPEED, 0).add(Attributes.FOLLOW_RANGE, 32)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.STEP_HEIGHT, 1);
    }
    @Override protected void registerGoals() {
        if (!active()) return;
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, false, false));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2, false) {
            @Override protected boolean canPerformAttack(LivingEntity target) {
                return isTimeToAttack() && isWithinMeleeAttackRange(target);
            }
        });
    }
    @Override public boolean isWithinMeleeAttackRange(LivingEntity target) { return distanceToSqr(target) <= 256; }
    @Override public boolean doHurtTarget(ServerLevel level, Entity target) {
        if (target instanceof LivingEntity living) startAttack(living);
        return false;
    }

    void startAttack(LivingEntity target) {
        if (!active() || !isAlive() || move != Move.NONE || !target.isAlive() || !(level() instanceof ServerLevel server)) return;
        boolean second = getHealth() < getMaxHealth() * .5F;
        move = switch (random.nextInt(8)) {
            case 0 -> second ? Move.TRIPLE_DASH : Move.DASH;
            case 1 -> second ? Move.DOUBLE_DASH : Move.DASH;
            case 2, 3 -> second ? Move.BARRAGE : Move.TWIRL;
            case 4 -> !second ? Move.BLUE_STRIKE : random.nextBoolean() ? Move.RED_STRIKE : Move.SCATTER;
            case 5 -> second ? Move.FAST_SLASH : Move.SLASH;
            case 6 -> second ? Move.LEAP : Move.SLASH;
            default -> Move.SUMMON;
        };
        duration = switch (move) {
            case DASH -> 20;
            case DOUBLE_DASH -> 34;
            case TRIPLE_DASH -> 48;
            case BLUE_STRIKE, SCATTER -> 100;
            case RED_STRIKE -> 120;
            case TWIRL -> 30;
            case BARRAGE -> 80;
            case SLASH, LEAP -> 47;
            case FAST_SLASH -> 60;
            case SUMMON -> 20;
            default -> 0;
        };
        elapsed = 0;
        victim = target.getUUID();
        aim = target.position();
        soundPos = target.blockPosition();
        attackTick(server);
    }

    private void sound(String name, float volume, float pitch) {
        level().playSound(null, soundPos, BuiltInRegistries.SOUND_EVENT.getValue(id(name)), SoundSource.HOSTILE, volume, pitch);
    }
    private void particle(ServerLevel server, SimpleParticleType type, double height) {
        server.sendParticles(type, getX(), getY() + height, getZ(), 1, 0, 0, 0, 0);
    }
    private void aura() { addEffect(new MobEffectInstance(AuraContent.DAMAGING_AURA, 10, 13, true, false)); }
    private void rush(double speed, double vertical) {
        var look = getLookAngle();
        setDeltaMovement(look.x * speed, vertical, look.z * speed);
        hurtMarked = true;
    }
    private void attackTick(ServerLevel server) {
        var target = victim == null ? null : server.getEntity(victim);
        if (target != null && target.isAlive()) aim = target.position();
        int tick = elapsed;
        switch (move) {
            case DASH, DOUBLE_DASH, TRIPLE_DASH -> {
                if (tick % 14 == 0 && tick <= duration - 20) triggerProcedure("spin");
                if (tick % 14 == 4 && tick <= duration - 16) {
                    rush(2, .2);
                    sound("propulsionbootsactivate", .6F, 3);
                    aura();
                }
            }
            case BLUE_STRIKE, SCATTER, RED_STRIKE -> {
                boolean red = move == Move.RED_STRIKE;
                if (tick <= 60 && tick % 10 == 0) {
                    triggerProcedure(red ? "reddownstrike" : "bluedownstrike");
                    Vec3 place = move == Move.SCATTER ? aim.add(random.nextDouble() * 6 - 3, 0, random.nextDouble() * 6 - 3) : aim;
                    strike(server, red ? RED.get() : BLUE.get(), place);
                }
                if (red && tick == 80) strike(server, BIG.get(), aim);
                if (!red && tick == 90) {
                    triggerProcedure("roll");
                    aura();
                    var closest = server.getNearestPlayer(this, -1);
                    if (closest != null) face(closest.position());
                    rush(3, getLookAngle().z);
                    sound("propulsionbootsactivate", 1, -3);
                }
            }
            case TWIRL, BARRAGE -> {
                if (tick == 0) {
                    triggerProcedure("spin2");
                    sound("protoi_cry", 1, 2);
                    particle(server, WARNING.get(), getEyeHeight());
                }
                if (tick == 15) {
                    if (hasEffect(VULNER)) {
                        stopTriggeredAnim("procedure", "spin2");
                        rush(-1, .1);
                        move = Move.NONE;
                        return;
                    }
                    sound("sopel_main_speak", 1, 2);
                    sound("surge_pylon_pulses", 1, 2);
                    particle(server, FROST_SPIN.get(), 1.23);
                    area(server, 7, true, false, target);
                    if (move == Move.TWIRL) {
                        if (teleport) {
                            teleportTo(aim.x, aim.y, aim.z);
                            server.playSound(null, soundPos, SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 1, 1);
                        }
                        teleport = !teleport;
                    }
                }
                if (move == Move.BARRAGE && tick >= 27 && tick <= 67 && (tick - 27) % 10 == 0) {
                    if (tick == 27) particle(server, RED_SPIN.get(), 1.23);
                    triggerProcedure("spin3");
                    fireOrb(server, random.nextFloat() < .1F, true);
                }
            }
            case SLASH, FAST_SLASH, LEAP -> {
                if (tick == 0) {
                    triggerProcedure("slash");
                    if (move == Move.FAST_SLASH) sound("sopel_hurt", 1.5F, 1);
                    else sound("sopel_main_speak", .7F, move == Move.LEAP ? -2 : 1);
                    rush(1, .1);
                }
                if (tick == 14 || tick == 24) {
                    sound("sickle_slash", .6F, 1);
                    area(server, 2, false, false, target);
                }
                if (tick == 34) {
                    if (move == Move.LEAP) {
                        triggerProcedure("roll");
                        setDeltaMovement(0, 1, 0);
                        area(server, 3, false, true, target);
                        server.playSound(null, soundPos, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1, 1);
                        server.sendParticles(ParticleTypes.EXPLOSION, getX(), getY() + .5, getZ(), 6, .2, .2, .2, 0);
                    } else {
                        triggerProcedure("spin3");
                        sound("sopel_main_speak", .6F, -2);
                        fireOrb(server, move == Move.FAST_SLASH, false);
                    }
                }
                if (move == Move.LEAP && tick == 41) {
                    sound("sopel_main_speak", .6F, -2);
                    triggerProcedure("spin3");
                    if (random.nextBoolean()) fireOrb(server, true, false);
                    else {
                        // 连续落击独立于首领的下一轮攻击冷却。
                        followup = 21;
                        followTarget = victim;
                        followAim = aim;
                    }
                }
            }
            case SUMMON -> {
                if (tick == 0) side = random.nextInt(4);
                Vec3 place = Vec3.atBottomCenterOf(home).add(side == 0 ? 4 : side == 1 ? -4 : 0, 5, side == 2 ? 4 : side == 3 ? -4 : 0);
                if (tick == 0) {
                    server.sendParticles(SERVITOR_SPAWN.get(), place.x, place.y, place.z, 1, 0, 0, 0, 0);
                    sound("surge_pylon_pulses", .5F, -2);
                    server.playSound(null, soundPos, SoundEvents.END_PORTAL_FRAME_FILL, SoundSource.HOSTILE, .5F, -2);
                }
                if (tick == 20) {
                    SUMMONED.get().spawn(server, BlockPos.containing(place), EntitySpawnReason.MOB_SUMMONED);
                    sound("surge_pylon_breaks", .7F, 2);
                }
            }
            default -> { }
        }
        if (elapsed >= duration) move = Move.NONE;
    }

    private int followup;
    private UUID followTarget;
    private Vec3 followAim = Vec3.ZERO;

    private void face(Vec3 point) {
        Vec3 d = point.subtract(position());
        setYRot((float)Math.toDegrees(Math.atan2(-d.x, d.z)));
        setXRot((float)-Math.toDegrees(Math.atan2(d.y, d.horizontalDistance())));
        setYHeadRot(getYRot());
        setYBodyRot(getYRot());
    }
    private void strike(ServerLevel server, EntityType<DownstrikeEntity> type, Vec3 position) {
        var strike = type.spawn(server, BlockPos.containing(position), EntitySpawnReason.MOB_SUMMONED);
        if (strike != null) strike.setDamageBase(getAttributeValue(Attributes.ATTACK_DAMAGE));
    }
    private void fireOrb(ServerLevel server, boolean speedy, boolean barrage) {
        var orb = (speedy ? SPEEDY : TRACER).get().spawn(server, BlockPos.containing(getX(), getY() + 1.5, getZ()), EntitySpawnReason.MOB_SUMMONED);
        if (orb != null) orb.setDamageBase(getAttributeValue(Attributes.ATTACK_DAMAGE));
        particle(server, CavebloomerContent.RED_EXPLODE.get(), 1.5);
        sound(barrage && speedy ? "magnetcrossbowfire" : "volcanofire", 1, barrage && !speedy ? 2 : 1);
    }
    private void area(ServerLevel server, double radius, boolean frost, boolean explosion, Entity target) {
        var key = explosion ? DamageTypes.EXPLOSION : ModDamageTypes.THERM_IFRAME_BYPASS;
        var source = new DamageSource(server.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(key));
        for (var entity : server.getEntities(this, new AABB(position(), position()).inflate(radius))) {
            if (entity instanceof ItemEntity || (frost ? entity.getType().builtInRegistryHolder().is(RESIST) : entity instanceof HighDirectorSopelEntity)) continue;
            boolean defended = entity instanceof LivingEntity living && living.isBlocking()
                    || target instanceof LivingEntity primary && primary.hasEffect(StatusContent.PARRYING);
            if (defended) {
                if (!(entity instanceof LivingEntity living) || !living.getOffhandItem().is(Items.SHIELD)) continue;
                living.getOffhandItem().hurtAndBreak(frost ? 30 : 4, living, EquipmentSlot.OFFHAND);
            }
            if (frost) {
                if (entity instanceof LivingEntity living) {
                    living.addEffect(new MobEffectInstance(StatusContent.STUNNED, defended ? 10 : 45, 15, false, false));
                    if (!defended) living.addEffect(new MobEffectInstance(StatusContent.FROSTBITE, 120, 0));
                }
            } else {
                double damage = (defended ? 10 : 18) + (explosion ? 2 : 0);
                entity.hurt(source, (float)(getAttributeValue(Attributes.ATTACK_DAMAGE) * damage / 3));
            }
        }
    }

    private void applyConfiguration() {
        if (attributesApplied || level().isClientSide() || !SopelConfig.SPEC.isLoaded()) return;
        float previous = getHealth();
        boolean wasFull = previous >= getMaxHealth() - 1.0E-3F;
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(SopelConfig.HEALTH.get());
        getAttribute(Attributes.ARMOR).setBaseValue(SopelConfig.ARMOR.get());
        getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(SopelConfig.DAMAGE.get());
        getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(SopelConfig.SPEED.get());
        getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(SopelConfig.RESISTANCE.get());
        setHealth(!loaded || wasFull ? getMaxHealth() : Math.min(previous, getMaxHealth()));
        attributesApplied = true;
    }
    @Override public void onAddedToLevel() {
        super.onAddedToLevel();
        if (home == null) home = blockPosition();
        applyConfiguration();
    }
    @Override public void tick() {
        applyConfiguration();
        super.tick();
        if (!(level() instanceof ServerLevel server) || !isAlive()) return;
        if (getType() != DORMANT.get()) particle(server, FLAME.get(), getEyeHeight() - .4);
        if (!active()) return;
        if (server.getNearestPlayer(this, 40) == null) {
            if (server.hasChunkAt(home) && DORMANT.get().spawn(server, home, EntitySpawnReason.MOB_SUMMONED) != null) discard();
            return;
        }
        if (move != Move.NONE) {
            elapsed++;
            attackTick(server);
        }
        if (followup > 0) {
            var target = followTarget == null ? null : server.getEntity(followTarget);
            if (target != null && target.isAlive()) followAim = target.position();
            if (--followup % 5 == 0) strike(server, BLUE.get(), followAim);
        }
    }
    @Override protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (active()) return super.mobInteract(player, hand);
        if (isAlive() && player instanceof ServerPlayer server && level() instanceof ServerLevel world) {
            if (getType() == DOWNED.get()) SopelContent.end(server, this);
            else if (SOPEL.get().spawn(world, blockPosition(), EntitySpawnReason.MOB_SUMMONED) != null) {
                discard();
                var line = Component.translatable("message.thermal_shock_reforged.sopel.taunt." + (1 + random.nextInt(20)));
                for (var listener : world.players()) listener.sendSystemMessage(line, false);
            }
        }
        return InteractionResult.SUCCESS;
    }
    @Override public boolean removeWhenFarAway(double distance) { return false; }
    @Override public boolean canTeleport(Level from, Level to) { return !active() && super.canTeleport(from, to); }
    @Override public boolean hurtServer(ServerLevel hurtLevel, DamageSource source, float amount) {
        if (!active()) {
            if (ServitorEntity.protectedFrom(source)) return false;
        } else if (!level().isClientSide()) addEffect(new MobEffectInstance(VULNER, 13, 0, true, false));
        return !source.is(DamageTypes.FALL) && !source.is(DamageTypes.DROWN) && super.hurtServer(hurtLevel, source, amount);
    }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return active() ? BuiltInRegistries.SOUND_EVENT.getValue(id("sopel_hurt")) : null; }
    @Override protected SoundEvent getDeathSound() { return getHurtSound(null); }
    @Override public void startSeenByPlayer(ServerPlayer player) { super.startSeenByPlayer(player); if (active()) bossInfo.addPlayer(player); }
    @Override public void stopSeenByPlayer(ServerPlayer player) { super.stopSeenByPlayer(player); bossInfo.removePlayer(player); }
    @Override protected void customServerAiStep(ServerLevel level) { super.customServerAiStep(level); bossInfo.setProgress(getHealth() / getMaxHealth()); }
    @Override protected int deathDuration() { return 60; }
    @Override protected void tickDeath() {
        if (active() && level() instanceof ServerLevel server) {
            if (deathTime == 0) {
                triggerProcedure("kill");
                particle(server, SquallContent.SMOKE.get(), 0);
            }
            if (deathTime == 25) server.playSound(null, blockPosition(), BuiltInRegistries.SOUND_EVENT.getValue(id("ceramicish_place")), SoundSource.NEUTRAL, 1, 1);
            if (deathTime == 59 && (!server.hasChunkAt(home) || DOWNED.get().spawn(server, home, EntitySpawnReason.MOB_SUMMONED) == null)) return;
        }
        super.tickDeath();
    }
    @Override protected String movementAnimation(boolean moving) { return active() ? "idle" : getType() == DOWNED.get() ? "dead" : "dormant"; }
    @Override protected List<String> procedureAnimations() { return List.of("kill", "bluedownstrike", "reddownstrike", "slash", "roll", "spin", "spin2", "spin3"); }

    @Override public void addAdditionalSaveData(ValueOutput tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("AttributesConfigured", attributesApplied);
        if (home != null) tag.putLong("SopelHome", home.asLong());
        tag.putBoolean("TwirlTeleport", teleport);
        tag.putString("SopelMove", move.name());
        tag.putInt("SopelElapsed", elapsed);
        tag.putInt("SopelDuration", duration);
        tag.putInt("ServitorSide", side);
        tag.putLong("SopelSoundPos", soundPos.asLong());
        if (victim != null) tag.store("SopelTarget", net.minecraft.core.UUIDUtil.CODEC, victim);
        tag.putLong("SopelAim", BlockPos.containing(aim).asLong());
        tag.putInt("BlueFollowup", followup);
        if (followTarget != null) tag.store("BlueTarget", net.minecraft.core.UUIDUtil.CODEC, followTarget);
        tag.putLong("BlueAim", BlockPos.containing(followAim).asLong());
    }
    @Override public void readAdditionalSaveData(ValueInput tag) {
        loaded = true;
        super.readAdditionalSaveData(tag);
        if (texture().equals("sopel")) setTexture("sopelsuit");
        attributesApplied = tag.getBooleanOr("AttributesConfigured", false);
        applyConfiguration();
        home = tag.read("SopelHome", com.mojang.serialization.Codec.PASSTHROUGH).isPresent() ? BlockPos.of(tag.getLongOr("SopelHome", 0L)) : null;
        teleport = tag.getBooleanOr("TwirlTeleport", false);
        move = Move.NONE;
        for (var candidate : Move.values()) if (candidate.name().equals(tag.getStringOr("SopelMove", ""))) move = candidate;
        elapsed = Math.clamp(tag.getIntOr("SopelElapsed", 0), 0, 120);
        duration = Math.clamp(tag.getIntOr("SopelDuration", 0), 0, 120);
        side = Math.clamp(tag.getIntOr("ServitorSide", 0), 0, 3);
        soundPos = BlockPos.of(tag.getLongOr("SopelSoundPos", 0L));
        victim = tag.read("SopelTarget", net.minecraft.core.UUIDUtil.CODEC).orElse(null);
        aim = Vec3.atBottomCenterOf(BlockPos.of(tag.getLongOr("SopelAim", 0L)));
        followup = Math.clamp(tag.getIntOr("BlueFollowup", 0), 0, 21);
        followTarget = tag.read("BlueTarget", net.minecraft.core.UUIDUtil.CODEC).orElse(null);
        followAim = Vec3.atBottomCenterOf(BlockPos.of(tag.getLongOr("BlueAim", 0L)));
    }
}
