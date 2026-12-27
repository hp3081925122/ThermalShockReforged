package com.hp.thermalshockreforged.content.npc.laut;

import com.hp.thermalshockreforged.animation.GeoEntity;
import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.util.GeckoLibUtil;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.level.Level;

public final class LautEntity extends PathfinderMob implements GeoEntity {
    private static final EntityDataAccessor<Boolean> COMPLETED = SynchedEntityData.defineId(LautEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(LautEntity.class, EntityDataSerializers.STRING);
    private final AnimationFactory animations = GeckoLibUtil.createFactory(this);
    public LautEntity(EntityType<? extends LautEntity> type, Level level) { super(type, level); xpReward = 0; setCustomName(Component.translatable("entity.thermal_shock_reforged.laut").withStyle(ChatFormatting.GREEN)); setCustomNameVisible(true); setPersistenceRequired(); }
    public static AttributeSupplier.Builder createAttributes() { return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 75).add(Attributes.ARMOR, 30).add(Attributes.MOVEMENT_SPEED, 0).add(Attributes.ATTACK_DAMAGE, 0).add(Attributes.FOLLOW_RANGE, 16).add(Attributes.KNOCKBACK_RESISTANCE, 1).add(net.minecraftforge.common.ForgeMod.STEP_HEIGHT_ADDITION.get(), (0) - 0.6F); }
    @Override protected void defineSynchedData() { super.defineSynchedData(); entityData.define(COMPLETED, false); entityData.define(TEXTURE, "laut"); }
    @Override protected void registerGoals() { }
    public boolean completed() { return entityData.get(COMPLETED); }
    public String texture() { return entityData.get(TEXTURE); }
    boolean claim() { if (completed() || !isAlive()) return false; entityData.set(COMPLETED, true); getPersistentData().putBoolean("hasplenkys", true); return true; }
    void release() { entityData.set(COMPLETED, false); getPersistentData().putBoolean("hasplenkys", false); }
    @Override public boolean removeWhenFarAway(double distance) { return false; }
    @Override public boolean isInvulnerableTo(DamageSource source) {
        if (source.isBypassInvul()) return false;
        return !(source.getEntity() instanceof net.minecraft.world.entity.player.Player player && player.isCreative());
    }
    @Override protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        super.mobInteract(player, hand);
        if (!completed() && player instanceof ServerPlayer serverPlayer) LautContent.open(serverPlayer, this, blockPosition(), LautQuest.available(serverPlayer) >= 3 ? LautPage.HAVE : LautPage.NEED);
        return InteractionResult.sidedSuccess(getLevel().isClientSide);
    }
    @Override protected void tickDeath() { if (++deathTime >= 20) remove(RemovalReason.KILLED); }
    @Override public void addAdditionalSaveData(CompoundTag tag) { super.addAdditionalSaveData(tag); tag.putString("Texture", texture()); tag.putBoolean("LautHasPlenkys", completed()); }
    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (!tag.contains("NeoForgeData", 10) && tag.contains("ForgeData", 10)) getPersistentData().merge(tag.getCompound("ForgeData"));
        if (tag.contains("Texture")) entityData.set(TEXTURE, tag.getString("Texture"));
        entityData.set(COMPLETED, tag.getBoolean("LautHasPlenkys") || getPersistentData().getBoolean("hasplenkys"));
        setPersistenceRequired();
    }
    @Override public void registerControllers(AnimationData controllers) { controllers.addAnimationController(new ClipController<>(this, "movement", 4, state -> ClipController.play(state, new AnimationBuilder().loop(completed() ? "1" : "0")))); }
    @Override public AnimationFactory getFactory() { return animations; }
}
