package com.hp.thermalshockreforged.gametest;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.MaterialContent;
import com.hp.thermalshockreforged.entity.ModEntities;
import com.hp.thermalshockreforged.entity.ForecastEntity;
import com.hp.thermalshockreforged.entity.ZapWarningEntity;
import java.util.List;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThermalShockReforged.MOD_ID)
@PrefixGameTestTemplate(false)
public final class MigrationGameTests {
    @GameTest(template = "migration_empty")
    public static void modularToolDoesNotRequireVanillaClass(GameTestHelper helper) {
        var ruby = MaterialContent.blocks().get("ruby_block").get().defaultBlockState();
        Checks.require(helper, ruby.is(BlockTags.MINEABLE_WITH_PICKAXE), "Ruby block must retain the pickaxe mining tag");
        ItemStack modular = new ItemStack(Checks.modular);
        Checks.require(helper, modular.isCorrectToolForDrops(ruby), "A Forge non-pickaxe item must harvest ruby blocks");
        helper.succeed();
    }

    @GameTest(template = "migration_empty")
    public static void migratedRecipeAndWolfFoodLoad(GameTestHelper helper) {
        Checks.require(helper, helper.getLevel().getRecipeManager().byKey(new ResourceLocation(ThermalShockReforged.MOD_ID, "rough_ruby_block_recipe")).isPresent(), "Migrated material recipe must be decoded by the server");
        Checks.require(helper, net.minecraft.world.entity.EntityType.WOLF.create(helper.getLevel()).isFood(MaterialContent.items().get("raw_pondler").get().getDefaultInstance()), "Pondler meat must remain valid wolf food after food component migration");
        helper.succeed();
    }

    @GameTest(template = "migration_empty", timeoutTicks = 60)
    public static void zapUsesOwnerDamageAndMultiplier(GameTestHelper helper) {
        ForecastEntity caster = helper.spawnWithNoFreeWill(ModEntities.FORECAST.get(), 1, 2, 1);
        caster.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(7);
        var target = helper.spawnWithNoFreeWill(EntityType.COW, 4, 2, 4);
        target.setNoGravity(true);
        target.getAttribute(Attributes.MAX_HEALTH).setBaseValue(100);
        target.setHealth(100);
        ZapWarningEntity warning = ModEntities.ZAP.get().create(helper.getLevel());
        warning.moveTo(target.position());
        warning.arm(caster, 2);
        helper.getLevel().addFreshEntity(warning);
        helper.runAfterDelay(21, () -> {
            Checks.require(helper, Math.abs(target.getHealth() - 86) < 0.001, "Zap must deal base attack 7 times multiplier 2");
            Checks.require(helper, warning.isRemoved(), "Zap entity must remove itself after detonation");
            helper.succeed();
        });
    }

    @GameTest(template = "migration_empty", timeoutTicks = 60)
    public static void removedOwnerDoesNotCancelCommittedZap(GameTestHelper helper) {
        ForecastEntity caster = helper.spawnWithNoFreeWill(ModEntities.FORECAST.get(), 1, 2, 1);
        var target = helper.spawnWithNoFreeWill(EntityType.COW, 4, 2, 4);
        target.setNoGravity(true);
        target.getAttribute(Attributes.MAX_HEALTH).setBaseValue(100);
        target.setHealth(100);
        caster.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(7);
        ZapWarningEntity warning = ModEntities.ZAP.get().create(helper.getLevel());
        warning.moveTo(target.position());
        warning.arm(caster, 1);
        helper.getLevel().addFreshEntity(warning);
        caster.discard();
        helper.runAfterDelay(21, () -> {
            Checks.require(helper, Math.abs(target.getHealth() - 93) < 0.001, "Committed zap must retain its damage snapshot after caster removal");
            Checks.require(helper, warning.isRemoved(), "Committed warning must detonate once and be removed");
            helper.succeed();
        });
    }

    @GameTest(template = "migration_empty")
    public static void forecastCooldownDoesNotUsePotionEffects(GameTestHelper helper) {
        ForecastEntity caster = helper.spawnWithNoFreeWill(ModEntities.FORECAST.get(), 1, 2, 1);
        var target = helper.spawnWithNoFreeWill(EntityType.COW, 4, 2, 4);
        Checks.require(helper, caster.doHurtTarget(target), "First zap must start");
        Checks.require(helper, !caster.doHurtTarget(target), "Second zap must obey the entity cooldown");
        Checks.require(helper, !caster.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "Internal cooldown must not apply slowness");
        Checks.require(helper, !caster.hasEffect(MobEffects.WEAKNESS), "Internal cooldown must not apply weakness");
        Checks.require(helper, !caster.hasEffect(MobEffects.DAMAGE_RESISTANCE), "Internal cooldown must not apply resistance");
        helper.succeed();
    }
    @GameTest(template = "migration_empty")
    public static void mapColorsAndMiningTiersRemainDefined(GameTestHelper helper) {
        for (var entry : MaterialContent.blocks().entrySet()) {
            var state = entry.getValue().get().defaultBlockState();
            Checks.require(helper, state.getMapColor(helper.getLevel(), helper.absolutePos(new net.minecraft.core.BlockPos(1, 1, 1))).col != 0, "Migrated map color must not be empty: " + entry.getKey());
        }
        var ruby = MaterialContent.blocks().get("ruby_block").get().defaultBlockState();
        Checks.require(helper, !Items.IRON_PICKAXE.getDefaultInstance().isCorrectToolForDrops(ruby), "Iron must not bypass the original diamond tier requirement");
        Checks.require(helper, Items.DIAMOND_PICKAXE.getDefaultInstance().isCorrectToolForDrops(ruby), "Diamond must harvest ruby blocks using merged mining tags");
        helper.succeed();
    }

    @GameTest(template = "migration_empty")
    public static void koiRetainsAquaticSemanticsAndSpawnRule(GameTestHelper helper) {
        var fish = helper.spawnWithNoFreeWill(ModEntities.CRYSTAL_KOI.get(), 3, 2, 3);
        Checks.require(helper, fish.canBreatheUnderwater(), "Koi breathing must be preserved through the target entity tag");
        Checks.require(helper, fish.getMobType() == net.minecraft.world.entity.MobType.WATER, "Koi must retain the old WATER mob-type impaling behavior");
        Checks.require(helper, !fish.isPushedByFluid(), "Koi must not be pushed by fluid flow");
        Checks.require(helper, !fish.hurt(net.minecraft.world.damagesource.DamageSource.DROWN, 1), "Koi must remain immune to drowning damage");
        var position = helper.absolutePos(new net.minecraft.core.BlockPos(3, 2, 3));
        helper.getLevel().setBlock(position, net.minecraft.world.level.block.Blocks.WATER.defaultBlockState(), 3);
        helper.getLevel().setBlock(position.above(), net.minecraft.world.level.block.Blocks.WATER.defaultBlockState(), 3);
        Checks.require(helper, net.minecraft.world.entity.SpawnPlacements.checkSpawnRules(ModEntities.CRYSTAL_KOI.get(), helper.getLevel(), net.minecraft.world.entity.MobSpawnType.NATURAL, position, helper.getLevel().random), "Koi must accept two water blocks");
        helper.getLevel().setBlock(position.above(), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
        Checks.require(helper, !net.minecraft.world.entity.SpawnPlacements.checkSpawnRules(ModEntities.CRYSTAL_KOI.get(), helper.getLevel(), net.minecraft.world.entity.MobSpawnType.NATURAL, position, helper.getLevel().random), "Koi must reject a spawn without water above");
        helper.succeed();
    }

    @GameTest(template = "migration_empty")
    public static void koiDropsOneFishAndPreservesSavedTexture(GameTestHelper helper) {
        var fish = helper.spawnWithNoFreeWill(ModEntities.CRYSTAL_KOI.get(), 3, 2, 3);
        fish.setTexture("crystalkoi");
        var saved = new net.minecraft.nbt.CompoundTag();
        fish.addAdditionalSaveData(saved);
        var restored = ModEntities.CRYSTAL_KOI.get().create(helper.getLevel());
        restored.readAdditionalSaveData(saved);
        Checks.require(helper, restored.texture().equals(fish.texture()), "Koi texture must survive save and load");
        fish.hurt(net.minecraft.world.damagesource.DamageSource.OUT_OF_WORLD, 100);
        var drops = helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, fish.getBoundingBox().inflate(1));
        int count = drops.stream().filter(item -> item.getItem().is(MaterialContent.items().get("raw_crystal_koi").get())).mapToInt(item -> item.getItem().getCount()).sum();
        Checks.require(helper, count == 1, "Koi must drop exactly one raw fish, without a duplicate loot table");
        for (String recipe : List.of("crystal_koi_smelt", "crystal_koi_smoke", "koi_campfire_smelt")) {
            Checks.require(helper, helper.getLevel().getRecipeManager().byKey(new ResourceLocation(ThermalShockReforged.MOD_ID, recipe)).isPresent(), "Koi cooking recipe must load: " + recipe);
        }
        helper.succeed();
    }

    @GameTest(template = "migration_empty")
    public static void decorativeBlocksKeepShapeFireAndTooltipBehavior(GameTestHelper helper) {
        var position = helper.absolutePos(new net.minecraft.core.BlockPos(3, 1, 3));
        var stairs = MaterialContent.blocks().get("sanctum_brick_stairs").get();
        Checks.require(helper, stairs.getExplosionResistance() == 100, "Sanctum stairs must retain the explicit source blast resistance");
        Checks.require(helper, stairs.defaultBlockState().getDestroySpeed(helper.getLevel(), position) == -1, "Unbreakable sanctum stairs must remain unbreakable");
        var wet = stairs.defaultBlockState().setValue(net.minecraft.world.level.block.StairBlock.WATERLOGGED, true);
        Checks.require(helper, wet.getFluidState().is(net.minecraft.tags.FluidTags.WATER), "Stair waterlogging must use the inherited vanilla state");
        Checks.require(helper, wet.getShape(helper.getLevel(), position).toAabbs().size() >= 2, "Stair shape must retain its stepped outline");
        var gate = MaterialContent.blocks().get("vermilli_fence_gate").get();
        var closed = gate.defaultBlockState();
        Checks.require(helper, !closed.getCollisionShape(helper.getLevel(), position).isEmpty(), "Closed gate must block passage");
        Checks.require(helper, closed.setValue(net.minecraft.world.level.block.FenceGateBlock.OPEN, true).getCollisionShape(helper.getLevel(), position).isEmpty(), "Open gate must permit passage");
        Checks.require(helper, gate.getFlammability(closed, helper.getLevel(), position, net.minecraft.core.Direction.UP) == 6, "Vermilli gate must retain source flammability");
        var pane = MaterialContent.blocks().get("marine_seaglass_pane").get();
        Checks.require(helper, pane.shouldDisplayFluidOverlay(pane.defaultBlockState(), helper.getLevel(), position, net.minecraft.world.level.material.Fluids.WATER.defaultFluidState()), "Seaglass pane must retain its fluid overlay");
        var pureMuck = MaterialContent.blocks().get("pure_muck_stairs").get();
        java.util.List<net.minecraft.network.chat.Component> tooltip = new java.util.ArrayList<>();
        pureMuck.appendHoverText(pureMuck.asItem().getDefaultInstance(), helper.getLevel(), tooltip, net.minecraft.world.item.TooltipFlag.Default.NORMAL);
        Checks.require(helper, tooltip.stream().anyMatch(line -> line.getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents contents && contents.getKey().equals("block.thermal_shock_reforged.pure_muck_stairs.description_0")), "Muck movement warning tooltip must survive refactoring");
        helper.succeed();
    }

}
