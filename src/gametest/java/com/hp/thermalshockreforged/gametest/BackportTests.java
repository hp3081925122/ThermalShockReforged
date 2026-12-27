package com.hp.thermalshockreforged.gametest;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.backport.TemplateUpgrade;
import net.minecraft.core.Registry;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.NbtIo;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.phys.Vec3;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.util.RandomSource;
import com.hp.thermalshockreforged.world.BranchingTrunk;
import com.hp.thermalshockreforged.world.HangingCanopy;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

@GameTestHolder(ThermalShockReforged.MOD_ID)
@PrefixGameTestTemplate(false)
public final class BackportTests {
    private static void verify(GameTestHelper helper, String folder, int expected, Predicate<ResourceLocation> loaded) {
        var manager = helper.getLevel().getServer().getResourceManager();
        String suffix = folder.equals("structures") ? ".nbt" : ".json";
        var files = manager.listResources(folder, id -> id.getNamespace().equals(ThermalShockReforged.MOD_ID) && id.getPath().endsWith(suffix));
        var missing = new ArrayList<ResourceLocation>();
        for (var file : files.keySet()) {
            var id = new ResourceLocation(file.getNamespace(), file.getPath().substring(folder.length() + 1, file.getPath().length() - suffix.length()));
            if (!loaded.test(id)) missing.add(id);
        }
        ThermalShockReforged.LOGGER.info("Migration resource check: group={}, found={}, expected={}, unavailable={}", folder, files.size(), expected, missing);
        Checks.require(helper, files.size() == expected && missing.isEmpty(), "Missing " + folder + " resources: " + missing);
    }

    @GameTest(template = "migration_empty", timeoutTicks = 200)
    public static void allDataFilesLoad(GameTestHelper helper) {
        var server = helper.getLevel().getServer();
        verify(helper, "recipes", 704, id -> server.getRecipeManager().byKey(id).isPresent());
        verify(helper, "loot_tables", 783, server.getLootTables().getIds()::contains);
        verify(helper, "advancements", 77, id -> server.getAdvancements().getAdvancement(id) != null);
        helper.succeed();
    }

    @GameTest(template = "migration_empty", timeoutTicks = 200)
    public static void worldRegistriesAndTemplatesLoad(GameTestHelper helper) {
        var level = helper.getLevel();
        var registries = level.registryAccess();
        for (var group : List.of(Registry.BIOME_REGISTRY, Registry.CONFIGURED_FEATURE_REGISTRY, Registry.PLACED_FEATURE_REGISTRY,
                Registry.PROCESSOR_LIST_REGISTRY, Registry.STRUCTURE_REGISTRY, Registry.STRUCTURE_SET_REGISTRY, Registry.TEMPLATE_POOL_REGISTRY)) {
            int count = switch (group.location().getPath()) {
                case "worldgen/biome" -> 10;
                case "worldgen/configured_feature" -> 112;
                case "worldgen/placed_feature" -> 109;
                case "worldgen/processor_list" -> 5;
                case "worldgen/structure" -> 27;
                case "worldgen/structure_set" -> 26;
                case "worldgen/template_pool" -> 38;
                default -> throw new AssertionError(group);
            };
            verify(helper, group.location().getPath(), count, registries.registryOrThrow(group)::containsKey);
        }
        verify(helper, "structures", 199, id -> level.getStructureManager().get(id).filter(t -> t.getSize().getY() > 0).isPresent());
        helper.succeed();
    }

    @GameTest(template = "migration_empty")
    public static void allTemplateUpgradesPreserveTags(GameTestHelper helper) {
        var level = helper.getLevel();
        var manager = level.getRecipeManager();
        var recipes = manager.getAllRecipesFor(RecipeType.CRAFTING).stream().filter(TemplateUpgrade.class::isInstance).toList();
        Checks.require(helper, recipes.size() == 11, "Expected eleven workbench upgrades");
        var menu = new CraftingMenu(1, helper.makeMockPlayer().getInventory());
        int[][] orders = {{0, 4, 8}, {0, 8, 4}, {4, 0, 8}, {4, 8, 0}, {8, 0, 4}, {8, 4, 0}};
        for (var recipe : recipes) {
            var parts = recipe.getIngredients();
            for (int[] order : orders) {
                var input = new CraftingContainer(menu, 3, 3);
                for (int i = 0; i < 3; i++) input.setItem(order[i], parts.get(i).getItems()[0].copy());
                var base = input.getItem(order[0]);
                base.getOrCreateTag().putInt("PreviewTest", 1234);
                base.getOrCreateTag().putInt("Damage", 9);
                base.setHoverName(net.minecraft.network.chat.Component.literal("Upgrade"));
                Checks.require(helper, manager.getRecipeFor(RecipeType.CRAFTING, input, level).orElse(null) == recipe,
                        "Wrong workbench recipe " + recipe.getId());
                var result = recipe.assemble(input);
                Checks.require(helper, result.is(recipe.getResultItem().getItem()) && base.getTag().equals(result.getTag()),
                        "Lost upgrade data " + recipe.getId());
                result.getOrCreateTag().remove("PreviewTest");
                Checks.require(helper, base.getOrCreateTag().getInt("PreviewTest") == 1234, "Shared stack data " + recipe.getId());
                input.setItem(order[2], ItemStack.EMPTY);
                Checks.require(helper, !recipe.matches(input, level), "Missing template accepted " + recipe.getId());
            }
        }
        ThermalShockReforged.LOGGER.info("Verified 11 crafting upgrades in 66 input arrangements");
        helper.succeed();
    }

    @GameTest(template = "migration_empty", timeoutTicks = 200)
    public static void branchingTreesGenerate(GameTestHelper helper) {
        var level = helper.getLevel();
        var registry = level.registryAccess().registryOrThrow(Registry.CONFIGURED_FEATURE_REGISTRY);
        int count = 0;
        for (String key : List.of("dead_trees", "large_grave_tree", "mavros_tree", "shiverglitter_tree", "shiverglitter_tree_cobalt_heights")) {
            var feature = registry.get(new ResourceLocation(ThermalShockReforged.MOD_ID, key));
            for (var part : feature.getFeatures().toList()) {
                if (!(part.config() instanceof TreeConfiguration tree) || !(tree.trunkPlacer instanceof BranchingTrunk)) continue;
                Checks.require(helper, tree.foliagePlacer instanceof HangingCanopy, "Missing canopy " + key);
                var root = helper.absolutePos(new BlockPos(3, 1, 3)).atY(level.getMaxBuildHeight() - 32 * (++count));
                var previous = level.getBlockState(root.below());
                var placed = new java.util.HashSet<BlockPos>();
                var random = RandomSource.create(128L + count);
                // 只在空中没有现存建筑的区域放置测试树。
                for (var pos : BlockPos.betweenClosed(root.offset(-11, 0, -11), root.offset(11, 25, 11)))
                    Checks.require(helper, level.getBlockState(pos).isAir(), "Tree test site occupied at " + pos);
                level.setBlock(root.below(), Blocks.DIRT.defaultBlockState(), 2);
                boolean ok = part.place(level, level.getChunkSource().getGenerator(), random, root);
                Checks.require(helper, ok && !level.getBlockState(root).isAir(), "Tree did not generate " + key);
                for (var pos : BlockPos.betweenClosed(root.offset(-11, 0, -11), root.offset(11, 25, 11))) {
                    if (!level.getBlockState(pos).isAir()) placed.add(pos.immutable());
                }
                Checks.require(helper, placed.stream().anyMatch(pos -> pos.getX() != root.getX() || pos.getZ() != root.getZ()),
                        "No lateral branches for " + key);
                for (var pos : placed) level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
                level.setBlock(root.below(), previous, 2);
            }
        }
        Checks.require(helper, count == 7, "Wrong tree configuration count " + count);
        ThermalShockReforged.LOGGER.info("Verified seven tree placements across five features");
        helper.succeed();
    }

    @GameTest(template = "migration_empty")
    public static void legacyChunkKeepsBook(GameTestHelper helper) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        var data = net.minecraft.nbt.TagParser.parseTag("{sections:[{block_states:{palette:["
                + "{Name:'onetwenty:chiseled_bookshelf',Properties:{slot_0_occupied:'true',facing:'west'}},"
                + "{Name:'onetwenty:decorated_pot'},{Name:'onetwenty:bamboo_stairs',Properties:{facing:'south'}}]}}],"
                + "block_entities:[{id:'onetwenty:chiseled_bookshelf',Items:[{id:'minecraft:written_book',Count:1b,Slot:0b,tag:{title:'Archive'}}]},"
                + "{id:'onetwenty:decorated_pot'}]}");
        com.hp.thermalshockreforged.backport.LegacyStructureBlocks.convert(data);
        var states = data.getList("sections", 10).getCompound(0).getCompound("block_states").getList("palette", 10);
        var blocks = data.getList("block_entities", 10);
        Checks.require(helper, states.getCompound(0).getString("Name").equals("minecraft:barrel")
                && states.getCompound(1).getString("Name").equals("minecraft:red_terracotta")
                && states.getCompound(2).getString("Name").equals("minecraft:birch_stairs")
                && blocks.size() == 1 && blocks.getCompound(0).getString("id").equals("minecraft:barrel")
                && blocks.getCompound(0).getList("Items", 10).getCompound(0).getCompound("tag").getString("title").equals("Archive"),
                "Legacy palette did not preserve contents");
        helper.succeed();
    }

    @GameTest(template = "migration_empty", timeoutTicks = 200)
    public static void hangingEntitiesUsePlacedAnchors(GameTestHelper helper) throws java.io.IOException {
        var level = helper.getLevel();
        var resources = level.getServer().getResourceManager();
        var input = new ArrayList<StructureTemplate.StructureEntityInfo>();
        for (var path : List.of("cathedral", "cathedral_base", "kiosk", "lavender_palace", "machinist_lab",
                "shalespring_august", "shalespring_rubicon", "vilebathrubicon", "vilebath_castle")) {
            var id = new ResourceLocation(ThermalShockReforged.MOD_ID, "structures/" + path + ".nbt");
            try (var stream = resources.open(id)) {
                var entities = NbtIo.readCompressed(stream).getList("entities", 10);
                for (int i = 0; i < entities.size(); i++) {
                    var data = entities.getCompound(i);
                    var tag = data.getCompound("nbt");
                    if (!tag.contains("TileX")) continue;
                    var pos = data.getList("pos", 6);
                    var block = data.getList("blockPos", 3);
                    input.add(new StructureTemplate.StructureEntityInfo(new Vec3(pos.getDouble(0), pos.getDouble(1), pos.getDouble(2)),
                            new BlockPos(block.getInt(0), block.getInt(1), block.getInt(2)), tag));
                }
            }
        }
        Checks.require(helper, input.size() == 29, "Incomplete hanging entity inventory");
        for (var rotation : Rotation.values()) {
            var settings = new StructurePlaceSettings().setRotation(rotation);
            var output = StructureTemplate.processEntityInfos(null, level, new BlockPos(256, 80, 512), settings, input);
            Checks.require(helper, output.size() == input.size(), "Hanging entity dropped");
            for (var info : output) {
                var tag = info.nbt;
                var anchor = new BlockPos(tag.getInt("TileX"), tag.getInt("TileY"), tag.getInt("TileZ"));
                Checks.require(helper, anchor.equals(info.blockPos) && anchor.closerThan(new BlockPos(info.pos), 16),
                        "Invalid hanging entity anchor " + anchor + " for " + info.pos);
            }
        }
        ThermalShockReforged.LOGGER.info("Verified {} hanging entities across {} rotations", input.size(), Rotation.values().length);
        helper.succeed();
    }
}
