package com.hp.thermalshockreforged.entity.weaponcore;

import com.hp.thermalshockreforged.animation.GeoEntity;
import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.util.GeckoLibUtil;

import com.hp.thermalshockreforged.content.weapons.WeaponContent;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.level.*;

public final class PrismaticSupernovaEntity extends PathfinderMob implements GeoEntity {
    private static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(PrismaticSupernovaEntity.class, EntityDataSerializers.STRING);
    private final AnimationFactory animations = GeckoLibUtil.createFactory(this);
    private boolean awaitingTimer;
    private int remainingLifetime = 60;
    public PrismaticSupernovaEntity(EntityType<? extends PrismaticSupernovaEntity> type, Level level) { super(type, level); xpReward = 0; setNoGravity(true); }
    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, .3).add(Attributes.MAX_HEALTH, 900).add(Attributes.ARMOR, 0)
                .add(Attributes.ATTACK_DAMAGE, 0).add(Attributes.FOLLOW_RANGE, 16).add(Attributes.KNOCKBACK_RESISTANCE, 1).add(net.minecraftforge.common.ForgeMod.STEP_HEIGHT_ADDITION.get(), (0) - 0.6F);
    }
    @Override protected void defineSynchedData() { super.defineSynchedData(); entityData.define(TEXTURE, "prism_supernova"); }
    public String texture() { return entityData.get(TEXTURE); }
    @Override public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason, SpawnGroupData group, net.minecraft.nbt.CompoundTag spawnTag) {
        var result = super.finalizeSpawn(level, difficulty, reason, group, spawnTag);
        setNoGravity(true); awaitingTimer = true; remainingLifetime = 60;
        return result;
    }
    @Override public void onAddedToWorld() {
        super.onAddedToWorld();
        setNoGravity(true);
        if (!awaitingTimer || !(getLevel() instanceof ServerLevel server)) return;
        awaitingTimer = false;
        var task = new SupernovaBlastEntity(WeaponContent.SUPERNOVA_BLAST.get(), server);
        task.arm(this);
        if (!server.addFreshEntity(task)) { discard(); return; }
        server.playSound(null, blockPosition(), Registry.SOUND_EVENT.get(new ResourceLocation(ThermalShockReforged.MOD_ID, "supernova_charge")), SoundSource.NEUTRAL, 1, 1);
    }
    @Override public void tick() {
        super.tick();
        if (!getLevel().isClientSide && !isRemoved() && --remainingLifetime <= 0) discard();
    }
    @Override public boolean hurt(DamageSource source, float amount) {
        var direct = source.getDirectEntity();
        if (direct instanceof AbstractArrow || direct instanceof Player || direct instanceof ThrownPotion || direct instanceof AreaEffectCloud
                || "inFire".equals(source.getMsgId()) || "fall".equals(source.getMsgId()) || "cactus".equals(source.getMsgId()) || "drown".equals(source.getMsgId())
                || "lightningBolt".equals(source.getMsgId()) || "explosion".equals(source.getMsgId()) || "trident".equals(source.getMsgId())
                || "anvil".equals(source.getMsgId()) || "dragonBreath".equals(source.getMsgId()) || "wither".equals(source.getMsgId()) || "witherSkull".equals(source.getMsgId())) return false;
        return super.hurt(source, amount);
    }
    @Override public boolean isPushable() { return false; }
    @Override protected void doPush(Entity entity) { }
    @Override protected void pushEntities() { }
    @Override public void aiStep() { super.aiStep(); updateSwingTime(); }
    @Override protected void tickDeath() { if (++deathTime >= 10) remove(RemovalReason.KILLED); }
    @Override public void addAdditionalSaveData(CompoundTag tag) { super.addAdditionalSaveData(tag); tag.putString("Texture", texture()); tag.putBoolean("SupernovaAwaitingTimer", awaitingTimer); tag.putInt("SupernovaRemainingLifetime", remainingLifetime); }
    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Texture") && tag.getString("Texture").matches("[a-z0-9_./-]+")) entityData.set(TEXTURE, tag.getString("Texture"));
        awaitingTimer = tag.getBoolean("SupernovaAwaitingTimer");
        remainingLifetime = tag.contains("SupernovaRemainingLifetime") ? net.minecraft.util.Mth.clamp(tag.getInt("SupernovaRemainingLifetime"), 0, 60) : 60;
    }
    public void setAnimation(String animation) { if (java.util.List.of("idle", "move", "idle3").contains(animation)) triggerAnim("procedure", animation); }
    @Override public void registerControllers(AnimationData controllers) {
        var procedure = new ClipController<>(this, "procedure", 0, state -> PlayState.STOP);
        for (String animation : java.util.List.of("idle", "move", "idle3")) procedure.triggerableAnim(animation, new AnimationBuilder().playOnce(animation));
        controllers.addAnimationController(new ClipController<>(this, "movement", 0, state -> procedure.isPlayingTriggeredAnimation() ? PlayState.STOP : ClipController.play(state, new AnimationBuilder().loop("idle3"))));
        controllers.addAnimationController(procedure);
    }
    @Override public AnimationFactory getFactory() { return animations; }
}
