package com.hp.thermalshockreforged.gametest;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.bio.*;
import com.hp.thermalshockreforged.entity.sopel.SopelEntityContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.GameType;
import com.hp.thermalshockreforged.entity.bio.BioMobs;


import static com.hp.thermalshockreforged.content.bio.BioContent.id;


public final class Beta09MigrationTests {
    static void register() {
        TsrGameTests.add("beta09_registered_content", Beta09MigrationTests::registeredContent, 100);
        TsrGameTests.add("beta09_fusion_inventory", Beta09MigrationTests::fusionInventory, 100);
        TsrGameTests.add("beta09_sopel_preserves_custom_attributes", Beta09MigrationTests::sopelPreservesCustomAttributes, 100);
        TsrGameTests.add("beta09_sampling_cooldown", Beta09MigrationTests::samplingCooldown, 100);
        TsrGameTests.add("beta09_sopel_attack_phases", Beta09MigrationTests::sopelAttackPhases, 100);
        TsrGameTests.add("beta09_sopel_loot", Beta09MigrationTests::sopelLoot, 100);
    }


    public static void registeredContent(GameTestHelper helper) {
        for (String name : new String[] {
                "biofuser", "combinite_block", "combinite_door", "combinite_glass",
                "combinite_glass_pane", "combinite_panel", "combinite_panel_slab", "combinite_panel_stairs",
                "combinite_panel_wall", "combinite_slab", "combinite_stairs", "combinite_wall",
                "cryonic_candleflower", "flowering_loque_leaves", "flytrap_seed", "havenling_constructor",
                "helion_tuner", "inexorable_candleflower", "ooey_gooey_block", "pyrogenic_candleflower",
                "really_big_albumen", "really_big_yolk", "resplendent_candleflower", "slaughter_stripes",
                "slick_trail", "sopel_trophy", "spooky_shale_lamp", "sweetspice_block",
                "vermillion_fungus_sapling" }) {
            helper.assertTrue(BuiltInRegistries.BLOCK.getOptional(id(name)).isPresent(), "Missing BLOCK " + name);
        }
        for (String name : new String[] {
                "biofuser", "biosampler", "bloodysuckle", "butter",
                "butterbug_spawn_egg", "calling_card_blank", "calling_card_concierge", "carborundum_scout_helmet_helmet",
                "chilloo_cell", "combinite_block", "combinite_door", "combinite_glass",
                "combinite_glass_pane", "combinite_panel", "combinite_panel_slab", "combinite_panel_stairs",
                "combinite_panel_wall", "combinite_slab", "combinite_stairs", "combinite_wall",
                "concierge_shalespring_spawn_egg", "corrial_piston", "cryonic_candleflower", "crystal_lemon",
                "flowering_loque_leaves", "flytrap_seed", "four_four_disc", "frostbite_hyperdrive",
                "glastrekker_cell", "goopack_chestplate", "gumdrop", "havenling_constructor",
                "helion_tuner", "high_director_boss_box", "high_director_sopel_spawn_egg", "inexorable_candleflower",
                "inexorable_energy", "larvae_spawn_egg", "laut_pain_spawn_egg", "loose_button",
                "mistake_spawn_egg", "ooey_gooey", "ooey_gooey_block", "pondler_cell",
                "probosker_cell", "protoi_servitor_spawn_egg", "pyrogenic_candleflower", "raw_slickpede",
                "razorwing_cell", "really_big_albumen", "really_big_yolk", "resplendent_candleflower",
                "resplendent_energy", "roly_poly_cell", "sentrapede_cell", "shatterstone",
                "shock_blade", "shpsm", "slaughter_stripes", "slick_trail",
                "slickpede_spawn_egg", "someplace_legacy", "sopel_trophy", "special_ruby",
                "spooky_shale_lamp", "summoned_pixie_spawn_egg", "summoned_servitor_spawn_egg", "surstromming",
                "sweetspice", "sweetspice_block", "sweetspice_sickle", "swirly_pop",
                "thermal_blade", "trilobite_cell", "vermillion_fungus_sapling" }) {
            helper.assertTrue(BuiltInRegistries.ITEM.getOptional(id(name)).isPresent(), "Missing ITEM " + name);
        }
        for (String name : new String[] {
                "big_downstrike_attack_entity", "bloodysuckle_beam", "blue_downstrike_attack_entity", "butterbug",
                "concierge_shalespring", "dormant_havenling", "dormant_sopel", "downed_sopel",
                "flytrap", "havenling", "larvae", "laut_pain",
                "mistake", "protoi_servitor", "red_downstrike_attack_entity", "slickpede",
                "speedy_tracer_orb", "summoned_pixie", "summoned_servitor", "tracer_orb" }) {
            helper.assertTrue(BuiltInRegistries.ENTITY_TYPE.getOptional(id(name)).isPresent(), "Missing ENTITY_TYPE " + name);
        }
        for (String name : new String[] {
                "big_door_close", "big_door_open", "downstrike", "fusing",
                "loq_disc_44", "loq_disc_someplace_26", "sampling", "servitor_shoots",
                "servitor_windup", "sopel_disc", "sopel_hurt", "splooge" }) {
            helper.assertTrue(BuiltInRegistries.SOUND_EVENT.getOptional(id(name)).isPresent(), "Missing SOUND_EVENT " + name);
        }
        for (String name : new String[] {
                "timed_heal", "vulner" }) {
            helper.assertTrue(BuiltInRegistries.MOB_EFFECT.getOptional(id(name)).isPresent(), "Missing MOB_EFFECT " + name);
        }
        for (String name : new String[] {
                "ball_bust", "big_downstrike", "blue_downstrike", "cloro_flame",
                "cryo_flame", "ferro_flame", "frost_spin", "goo_fart",
                "poison_burst", "pyro_flame", "red_downstrike", "red_spin",
                "servitor_death", "servitor_despawn", "servitor_spawn", "sopel_flame",
                "vulner_sparkle" }) {
            helper.assertTrue(BuiltInRegistries.PARTICLE_TYPE.getOptional(id(name)).isPresent(), "Missing PARTICLE_TYPE " + name);
        }
        var recipes = helper.getLevel().recipeAccess();
        for (String name : new String[] {
                "blackpowder_cells_duplicate", "blood_pop_recipe", "carborundum_scout_recipe", "chalk_candy_recipe",
                "combinite_door_recipe", "combinite_glass_pane_craft", "combinite_glass_recipe", "combinite_panel_craft",
                "combinite_panel_slab_craft", "combinite_panel_stairs_craft", "combinite_panel_wall_craft", "combinite_recipe",
                "combinite_slab_craft", "combinite_stairs_craft", "combinite_wall_recipe", "crystal_lemon_recipe",
                "darksteel_beam_recipe", "darksteel_tiles_craft", "flowering_loque_leaves_craft", "four_four_disc_recipe",
                "havenling_recipe", "heavy_round_neoflorm_recipe", "helion_lamp_uncraft", "lava_bucket_recipe",
                "light_round_neoflorm_recipe", "loquesicle_recipe", "luck_ticket_recipe", "muck_pie_recipe",
                "ooey_gooey_block_craft", "ooey_gooey_block_uncraft", "ooey_gooey_string_recipe", "raw_slickpede_campfire",
                "raw_slickpede_smelt", "raw_slickpede_smoke", "shpsm_recipe", "snowdae_recipe",
                "someplace_legacy_recipe", "spec_round_neoflorm_recipe", "spirewood_plank_craft", "sweetspice_block_craft",
                "sweetspice_block_uncraft", "swirly_pop_recipe", "blue_to_purple_carb", "carborundum_helmet_recipe",
                "helion_lamp_recipe", "extraction/bottled_pixie", "npc_trade/conc_trade_biofuser", "npc_trade/conc_trade_biosampler",
                "npc_trade/conc_trade_bloodysuckle", "npc_trade/conc_trade_spirewood", "npc_trade/conc_trade_spooky_lamp", "npc_trade/conc_trade_sweetspice",
                "npc_trade/uma_trade_cryo_candle", "npc_trade/uma_trade_inexorable_candle", "npc_trade/uma_trade_pyro_candle", "npc_trade/uma_trade_resplendent_candle",
                "npc_trade/une_trade_calling_card" }) {
            helper.assertTrue(recipes.byKey(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.RECIPE, id(name))).isPresent(), "Missing recipe " + name);
        }
        for (String name : new String[] {
                "biofuser_get", "calling_card_get", "egg_get", "gelshooter_get",
                "helion_tuner_get", "sopel_kill", "spooky_month_1", "spooky_month_2" }) {
            helper.assertTrue(helper.getLevel().getServer().getAdvancements().get(id(name)) != null, "Missing advancement " + name);
        }
        helper.succeed();
    }

    public static void fusionInventory(GameTestHelper helper) {
        var local = new BlockPos(3, 2, 3);
        helper.setBlock(local, BioContent.BLOCK.get());
        var pos = helper.absolutePos(local);
        var machine = (BiofuserBlockEntity) helper.getLevel().getBlockEntity(pos);
        var player = new net.neoforged.neoforge.common.util.FakePlayer(helper.getLevel(),
                new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "biofuser-test"));
        try {
            player.snapTo(pos.getCenter());
            var menu = new BiofuserMenu(1, player.getInventory(), pos);
            player.containerMenu = menu;
            helper.assertTrue(BioFusion.ALL.size() == 15, "Unexpected number of fusion paths");
            for (var rule : BioFusion.ALL) {
                helper.assertTrue(!rule.result().isEmpty() && !rule.first().isEmpty() && !rule.second().isEmpty(), "Unresolved " + rule.input());
            }
            machine.setItem(0, new ItemStack(BioContent.item("sentrapede_cell")));
            machine.setItem(1, new ItemStack(BioContent.item("helion_slag")));
            helper.assertTrue(!menu.clickMenuButton(player, 0), "Modification requires the tuner");
            machine.setItem(1, machine.getItem(0).copy());
            machine.setItem(2, new ItemStack(Items.STONE));
            helper.assertTrue(!menu.clickMenuButton(player, 0) && machine.getItem(2).is(Items.STONE), "Blocked output was overwritten");
            machine.setItem(2, ItemStack.EMPTY);
            helper.assertTrue(menu.clickMenuButton(player, 0), "Clone rejected");
            helper.assertTrue(machine.getItem(0).isEmpty() && machine.getItem(1).isEmpty(), "Ingredients not consumed");
            helper.assertTrue(machine.getItem(2).is(BioContent.item("sentrarius_spawn_egg"))
                    || machine.getItem(2).is(BioContent.item("rotten_cells")), "Unexpected clone result");
            helper.succeed();
        } finally {
            player.discard();
        }
    }

    public static void sopelPreservesCustomAttributes(GameTestHelper helper) {
        var boss = helper.spawnWithNoFreeWill(SopelEntityContent.SOPEL.get(), 3, 2, 3);
        boss.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(23);
        var output = net.minecraft.world.level.storage.TagValueOutput.createWithContext(net.minecraft.util.ProblemReporter.DISCARDING, helper.getLevel().registryAccess());
        boss.saveWithoutId(output);
        var saved = output.buildResult();
        helper.assertTrue(saved.getBooleanOr("AttributesConfigured", false), "Configuration marker missing");
        var loaded = SopelEntityContent.SOPEL.get().create(helper.getLevel(), net.minecraft.world.entity.EntitySpawnReason.COMMAND);
        loaded.load(net.minecraft.world.level.storage.TagValueInput.create(net.minecraft.util.ProblemReporter.DISCARDING, helper.getLevel().registryAccess(), saved));
        helper.assertTrue(loaded.getAttribute(Attributes.ATTACK_DAMAGE).getBaseValue() == 23, "Reload overwrote custom damage");
        helper.succeed();
    }

    public static void samplingCooldown(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var target = helper.spawnWithNoFreeWill(BioMobs.SLICKPEDE.get(), 3, 2, 3);
        var sampler = new ItemStack(BioContent.item("biosampler"));
        player.setItemInHand(InteractionHand.MAIN_HAND, sampler);
        for (int i = 0; i < 2; i++) sampler.getItem().hurtEnemy(sampler, target, player);
        var drops = helper.getLevel().getEntitiesOfClass(ItemEntity.class, target.getBoundingBox().inflate(1),
                item -> item.getItem().is(BioContent.item("sentrapede_cell")));
        helper.assertTrue(drops.size() == 1 && sampler.getDamageValue() == 1, "Sampling must charge once and drop one cell");
        helper.assertTrue(target.hasEffect(MobEffects.WEAKNESS), "Sampling cooldown missing");
        helper.succeed();
    }

    public static void sopelAttackPhases(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        for (int phase = 0; phase < 2; phase++) {
            var boss = helper.spawnWithNoFreeWill(SopelEntityContent.SOPEL.get(), 3, 2, 3);
            player.snapTo(boss.position().add(1, 0, 0));
            boss.setHealth(boss.getMaxHealth() * (phase == 0 ? .75F : .25F));
            boss.doHurtTarget(helper.getLevel(), player);
            var output = net.minecraft.world.level.storage.TagValueOutput.createWithContext(net.minecraft.util.ProblemReporter.DISCARDING, helper.getLevel().registryAccess());
            boss.saveWithoutId(output);
            var saved = output.buildResult();
            var moves = phase == 0 ? java.util.Set.of("DASH", "BLUE_STRIKE", "TWIRL", "SLASH", "SUMMON")
                    : java.util.Set.of("DOUBLE_DASH", "TRIPLE_DASH", "RED_STRIKE", "SCATTER", "BARRAGE", "FAST_SLASH", "LEAP", "SUMMON");
            helper.assertTrue(moves.contains(saved.getStringOr("SopelMove", "")), "Unexpected attack for phase " + phase);
            helper.assertTrue(saved.getIntOr("SopelDuration", 0) > 0 && player.getUUID().equals(saved.read("SopelTarget", net.minecraft.core.UUIDUtil.CODEC).orElse(null)), "Lost attack timeline or target");
            boss.discard();
        }
        helper.succeed();
    }

    public static void sopelLoot(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.snapTo(helper.absolutePos(new BlockPos(3, 2, 3)).getCenter());
        var box = SopelEntityContent.BOX.get();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(box));
        box.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        var loot = helper.getLevel().getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(1));
        helper.assertTrue(player.getMainHandItem().isEmpty(), "Reward box not consumed");
        helper.assertTrue(loot.stream().filter(item -> item.getItem().is(BioContent.item("thermal_blade"))
                || item.getItem().is(BioContent.item("shock_blade"))).count() == 1, "Expected exactly one blade");
        helper.assertTrue(loot.stream().anyMatch(item -> item.getItem().is(BioContent.item("sopel_trophy"))), "Trophy missing");
        helper.succeed();
    }
}
