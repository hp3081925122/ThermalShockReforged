package com.hp.thermalshockreforged.entity.ambient;
import com.hp.thermalshockreforged.backport.AttackGoal;

import com.hp.thermalshockreforged.animation.GeoEntity;
import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.util.GeckoLibUtil;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class SootlingEntity extends net.minecraft.world.entity.monster.Monster implements GeoEntity {
    private static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(SootlingEntity.class, EntityDataSerializers.STRING);
    private final AnimationFactory animations = GeckoLibUtil.createFactory(this);
    private int cooldown;
    private boolean resumeAnimation;
    private int skillTick = -1;
    private java.util.UUID skillTarget;
    private String skillDimension = "";
    private Vec3 origin = Vec3.ZERO;

    public SootlingEntity(EntityType<? extends SootlingEntity> type, Level level) {
        super(type, level);
        xpReward = 10;
        setPersistenceRequired(); moveControl = new net.minecraft.world.entity.ai.control.FlyingMoveControl(this, 10, true);
    }
    public static AttributeSupplier.Builder createAttributes() { return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.2).add(Attributes.MAX_HEALTH, 26).add(Attributes.ARMOR, 0).add(Attributes.ATTACK_DAMAGE, 3).add(Attributes.FOLLOW_RANGE, 16).add(net.minecraftforge.common.ForgeMod.STEP_HEIGHT_ADDITION.get(), (0.6) - 0.6F) .add(Attributes.FLYING_SPEED, 0.2); }
    @Override
    protected void defineSynchedData() { super.defineSynchedData(); entityData.define(TEXTURE, "flare_wrangler"); }
    public String texture() { return entityData.get(TEXTURE); }
    public void setTexture(String value) { entityData.set(TEXTURE, value); }
    public void setAnimation(String value) { triggerAnim("procedure", value); }
    @Override
    protected void registerGoals() { targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, false, false)); goalSelector.addGoal(2, new AttackGoal(this, 1.2, false) { @Override protected boolean canPerformAttack(LivingEntity target) { return isTimeToAttack() && isWithinMeleeAttackRange(target); } }); goalSelector.addGoal(3, new RandomStrollGoal(this, 0.8, 20) { @Override protected Vec3 getPosition() { return position().add((random.nextFloat() * 2 - 1) * 16, (random.nextFloat() * 2 - 1) * 16, (random.nextFloat() * 2 - 1) * 16); } }); targetSelector.addGoal(4, new HurtByTargetGoal(this)); goalSelector.addGoal(5, new RandomLookAroundGoal(this)); }

    @Override
    public boolean isWithinMeleeAttackRange(LivingEntity target) { return distanceToSqr(target) <= 16; }
    @Override
    public boolean doHurtTarget(Entity target) { if (target instanceof LivingEntity living) beginSkill(living); return false; }
    public void beginSkill(LivingEntity target) {
        if (getLevel().isClientSide || !isAlive() || cooldown > 0 || skillTick >= 0 || !target.isAlive() || target.getLevel() != getLevel() ) return;
        cooldown = 80;
        skillTick = 0;
        skillTarget = target.getUUID();
        skillDimension = getLevel().dimension().location().toString();
        origin = target.position();
        face(target);
        setAnimation("attack");

    }
    private void face(LivingEntity target) { lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, target.getEyePosition()); yBodyRot = getYRot(); yHeadRot = getYRot(); }
    private LivingEntity skillTarget() {
        if (!(getLevel() instanceof net.minecraft.server.level.ServerLevel server) || skillTarget == null || !skillDimension.equals(getLevel().dimension().location().toString())) return null;
        var found = server.getEntity(skillTarget);
        return found instanceof LivingEntity living && living.isAlive() && living.getLevel() == getLevel() ? living : null;
    }
    @Override
    public void tick() {
        int previousSkillTick = skillTick;
        if (!getLevel().isClientSide && cooldown > 0) cooldown--;
        super.tick();
        if (getLevel().isClientSide) return;
        if (!isAlive()) { skillTick = -1; skillTarget = null; return; }
        if (skillTick < 0 || previousSkillTick < 0) return;
        var target = skillTarget();
        if (target == null) { skillTick = -1; skillTarget = null; return; }
        if (resumeAnimation) { setAnimation("attack"); resumeAnimation = false; }
        skillTick++;
        if (skillTick == 20) { face(target); var look = getLookAngle(); setDeltaMovement(look.x * 2, -0.5, look.z * 2); hasImpulse = true; }
        if (skillTick >= 20 && skillTick <= 38 && (skillTick - 20) % 2 == 0 && distanceTo(target) <= 2) {
            var source = com.hp.thermalshockreforged.content.ModDamageTypes.source(com.hp.thermalshockreforged.content.ModDamageTypes.THERM_IFRAME_BYPASS);
            target.hurt(source, (float) (getAttributeValue(Attributes.ATTACK_DAMAGE) / 3));
        }
        if (skillTick >= 38) { skillTick = -1; skillTarget = null; }
    }

    @Override
    protected net.minecraft.world.entity.ai.navigation.PathNavigation createNavigation(Level level) { return new net.minecraft.world.entity.ai.navigation.FlyingPathNavigation(this, level); }
    @Override
    public void setNoGravity(boolean ignored) { super.setNoGravity(true); }
    @Override
    public void aiStep() { super.aiStep(); setNoGravity(true); }
    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) { return false; }
    @Override
    protected void checkFallDamage(double distance, boolean ground, net.minecraft.world.level.block.state.BlockState state, net.minecraft.core.BlockPos pos) { }

    @Override
    public boolean removeWhenFarAway(double distance) { return false; }
    @Override
    public boolean hurt(DamageSource source, float amount) { return !"inFire".equals(source.getMsgId()) && super.hurt(source, amount); }
    @Override
    public net.minecraft.sounds.SoundEvent getAmbientSound() { return net.minecraft.sounds.SoundEvents.BEE_LOOP_AGGRESSIVE; }
    @Override
    protected net.minecraft.sounds.SoundEvent getHurtSound(DamageSource source) { return net.minecraft.sounds.SoundEvents.GENERIC_HURT; }
    @Override
    protected net.minecraft.sounds.SoundEvent getDeathSound() { return net.minecraft.sounds.SoundEvents.GENERIC_DEATH; }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) { super.addAdditionalSaveData(tag); tag.putString("Texture", texture()); tag.putInt("SkillCooldown", cooldown); tag.putInt("SkillTick", skillTick); if (skillTarget != null) tag.putUUID("SkillTarget", skillTarget); tag.putString("SkillDimension", skillDimension); tag.putDouble("OriginX", origin.x); tag.putDouble("OriginY", origin.y); tag.putDouble("OriginZ", origin.z); }
    @Override
    public void readAdditionalSaveData(CompoundTag tag) { super.readAdditionalSaveData(tag); if (tag.contains("Texture")) setTexture(tag.getString("Texture")); cooldown = Math.max(0, tag.getInt("SkillCooldown")); skillTick = tag.contains("SkillTick") ? tag.getInt("SkillTick") : -1; skillTarget = tag.hasUUID("SkillTarget") ? tag.getUUID("SkillTarget") : null; skillDimension = tag.getString("SkillDimension"); origin = new Vec3(tag.getDouble("OriginX"), tag.getDouble("OriginY"), tag.getDouble("OriginZ")); resumeAnimation = skillTick >= 0; }
    @Override
    public void registerControllers(AnimationData controllers) {
        var procedure = new ClipController<>(this, "procedure", 4, state -> PlayState.STOP) .triggerableAnim("idle", new AnimationBuilder().playOnce("idle")).triggerableAnim("attack", new AnimationBuilder().playOnce("attack"));
        controllers.addAnimationController(new ClipController<>(this, "movement", 4, state -> procedure.isPlayingTriggeredAnimation() ? PlayState.STOP : ClipController.play(state, new AnimationBuilder().loop("idle"))));
        controllers.addAnimationController(procedure);
    }
    @Override
    public AnimationFactory getFactory() { return animations; }
}
