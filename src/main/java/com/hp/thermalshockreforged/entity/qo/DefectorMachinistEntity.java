package com.hp.thermalshockreforged.entity.qo;

import com.hp.thermalshockreforged.animation.GeoEntity;
import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.util.GeckoLibUtil;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.MaterialContent;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class DefectorMachinistEntity extends PathfinderMob implements GeoEntity {
    private static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(DefectorMachinistEntity.class, EntityDataSerializers.STRING);
    private final AnimationFactory animations = GeckoLibUtil.createFactory(this);
    private int idleCooldown;
    public DefectorMachinistEntity(EntityType<? extends DefectorMachinistEntity> type, Level level) { super(type, level); xpReward = 0; setCustomName(Component.translatable("entity.thermal_shock_reforged.defector_machinist.display_name")); setCustomNameVisible(true); setPersistenceRequired(); }
    public static AttributeSupplier.Builder createAttributes() { return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 75).add(Attributes.ARMOR, 64).add(Attributes.MOVEMENT_SPEED, 0).add(Attributes.ATTACK_DAMAGE, 0).add(Attributes.FOLLOW_RANGE, 16).add(Attributes.KNOCKBACK_RESISTANCE, 1).add(net.minecraftforge.common.ForgeMod.STEP_HEIGHT_ADDITION.get(), (0) - 0.6F); }
    @Override protected void defineSynchedData() { super.defineSynchedData(); entityData.define(TEXTURE, "qo"); }
    public String texture() { return entityData.get(TEXTURE); }
    @Override public boolean removeWhenFarAway(double distance) { return false; }
    static boolean ignores(DamageSource source) {
        return source.getDirectEntity() instanceof AbstractArrow || source.getDirectEntity() instanceof ThrownPotion || source.getDirectEntity() instanceof AreaEffectCloud || "inFire".equals(source.getMsgId()) || "fall".equals(source.getMsgId()) || "cactus".equals(source.getMsgId()) || "drown".equals(source.getMsgId()) || "lightningBolt".equals(source.getMsgId()) || "explosion".equals(source.getMsgId()) || "trident".equals(source.getMsgId()) || "anvil".equals(source.getMsgId()) || "dragonBreath".equals(source.getMsgId()) || "wither".equals(source.getMsgId()) || "witherSkull".equals(source.getMsgId());
    }
    @Override public boolean hurt(DamageSource source, float amount) { return !ignores(source) && super.hurt(source, amount); }
    @Override protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        super.mobInteract(player, hand);
        if (hand == InteractionHand.MAIN_HAND && player instanceof ServerPlayer server && isAlive()) {
            var progress = QoProgressData.get(server.getLevel());
            double contacts = progress.contacts();
            QoPage page = contacts == 0 ? QoPage.INTRO_1 : contacts == 1 ? QoPage.INTRO_2 : contacts == 2 ? QoPage.INTRO_3 : contacts == 3 ? QoPage.INTRO_4 : contacts == 4 ? QoPage.INTRO_5 : QoPage.EXHAUST;
            if (QoContent.open(server, this, blockPosition(), page)) {
                progress.advance();
                if (contacts == 4) QoContent.give(server, new ItemStack(QoContent.ICE_ARTIFACT.get()));
                if (progress.contacts() > 4) {
                    ItemStack held = server.getMainHandItem();
                    QoPage heldPage = null;
                    if (held.is(MaterialContent.items().get("phobotite").get())) heldPage = QoPage.PHOBOTITE;
                    else if (held.is(MaterialContent.items().get("cryonic_energy").get())) heldPage = QoPage.CRYO_ENERGY;
                    else if (held.is(MaterialContent.items().get("neural_chip").get())) heldPage = QoPage.NEURAL_CHIP;
                    else if (held.is(MaterialContent.items().get("cryonic_alloy").get())) heldPage = QoPage.CRYO_ALLOY;
                    else if (held.is(MaterialContent.items().get("frigid_altar_key").get())) heldPage = QoPage.ALTAR_KEY;
                    else if (held.is(MaterialContent.items().get("stellar_scrap").get())) heldPage = QoPage.STELLAR_SCRAP;
                    else if (held.is(MaterialContent.items().get("stratus_alloy").get()) && !QoMenu.completed(server, "uneasy_alliance_1")) heldPage = QoPage.STRATUS_1;
                    if (heldPage != null) {
                        boolean opened = QoContent.open(server, this, blockPosition(), heldPage);
                        ThermalShockReforged.LOGGER.debug("Qo held-item dialogue opened: player={}, npc={}, contacts={}, base={}, held={}, success={}", server.getUUID(), getUUID(), contacts, page, heldPage, opened);
                    }
                }
            }
        }
        return InteractionResult.sidedSuccess(getLevel().isClientSide);
    }
    @Override public void baseTick() {
        super.baseTick();
        if (getLevel().isClientSide) {
            if (random.nextDouble() < .005) {
                triggerAnim("procedure", "idlejunkyard2");
                ThermalShockReforged.LOGGER.debug("Qo local idle animation triggered: npc={}, clientTick={}", getUUID(), tickCount);
            }
            return;
        }
        if (!getLevel().isClientSide && idleCooldown > 0) idleCooldown--;
        if (!getLevel().isClientSide && idleCooldown == 0 && random.nextDouble() < .005) { idleCooldown = 120; triggerAnim("procedure", "idlejunkyard2"); }
    }
    @Override protected void tickDeath() { if (++deathTime >= 20) remove(RemovalReason.KILLED); }
    @Override public void addAdditionalSaveData(CompoundTag tag) { super.addAdditionalSaveData(tag); tag.putString("Texture", texture()); tag.putInt("QoIdleCooldown", idleCooldown); }
    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (!tag.contains("NeoForgeData", 10) && tag.contains("ForgeData", 10)) getPersistentData().merge(tag.getCompound("ForgeData"));
        if (tag.contains("Texture")) entityData.set(TEXTURE, tag.getString("Texture"));
        idleCooldown = net.minecraft.util.Mth.clamp(tag.getInt("QoIdleCooldown"), 0, 120); setPersistenceRequired();
    }
    @Override public void registerControllers(AnimationData controllers) {
        var procedure = new ClipController<>(this, "procedure", 4, state -> PlayState.STOP).triggerableAnim("idlejunkyard2", new AnimationBuilder().playOnce("idlejunkyard2"));
        controllers.addAnimationController(new ClipController<>(this, "movement", 4, state -> procedure.isPlayingTriggeredAnimation() ? PlayState.STOP : ClipController.play(state, new AnimationBuilder().loop("idlejunkyard")))); controllers.addAnimationController(procedure);
    }
    @Override public AnimationFactory getFactory() { return animations; }
}
