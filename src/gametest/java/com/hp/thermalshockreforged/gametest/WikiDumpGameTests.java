package com.hp.thermalshockreforged.gametest;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.hp.thermalshockreforged.ThermalShockReforged;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.core.Registry;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.core.BlockPos;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThermalShockReforged.MOD_ID)
@PrefixGameTestTemplate(false)
public final class WikiDumpGameTests {
    @GameTest(template = "migration_empty")
    public static void dumpWikiData(GameTestHelper helper) {
        JsonObject root = new JsonObject();
        JsonObject tabs = new JsonObject();
        try {
            for (CreativeModeTab tab : CreativeModeTab.TABS) {
                if (tab == null || !tab.getRecipeFolderName().startsWith(ThermalShockReforged.MOD_ID + ":")) continue;
                var key = new net.minecraft.resources.ResourceLocation(tab.getRecipeFolderName());
                var entries = net.minecraft.core.NonNullList.<ItemStack>create();
                tab.fillItemList(entries);
                JsonArray list = new JsonArray();
                for (ItemStack stack : entries) list.add(Registry.ITEM.getKey(stack.getItem()).toString());
                tabs.add(key.toString() + "|" + tab.getDisplayName().getString(), list);
            }
        } catch (Throwable t) {
            root.addProperty("tabError", t.toString());
        }
        root.add("tabs", tabs);
        JsonArray items = new JsonArray();
        for (var item : Registry.ITEM) {
            var id = Registry.ITEM.getKey(item);
            if (!id.getNamespace().equals(ThermalShockReforged.MOD_ID)) continue;
            JsonObject o = new JsonObject();
            ItemStack stack = item.getDefaultInstance();
            o.addProperty("id", id.toString());
            o.addProperty("class", item.getClass().getSimpleName());
            o.addProperty("maxStack", stack.getMaxStackSize());
            o.addProperty("maxDamage", stack.getMaxDamage());
            o.addProperty("rarity", stack.getRarity().name());
            o.addProperty("fireResistant", item.isFireResistant());
            var food = stack.getFoodProperties(null);
            if (food != null) {
                JsonObject f = new JsonObject();
                f.addProperty("nutrition", food.getNutrition());
                f.addProperty("saturation", food.getSaturationModifier() * food.getNutrition() * 2);
                f.addProperty("alwaysEat", food.canAlwaysEat());
                f.addProperty("eatSeconds", stack.getUseDuration() / 20F);
                JsonArray effects = new JsonArray();
                for (var e : food.getEffects()) effects.add(Registry.MOB_EFFECT.getKey(e.getFirst().getEffect()) + "|" + e.getFirst().getAmplifier() + "|" + e.getFirst().getDuration() + "|" + e.getSecond());
                f.add("effects", effects);
                o.add("food", f);
            }
            JsonArray hover = new JsonArray();
            try {
                java.util.List<net.minecraft.network.chat.Component> lines = new java.util.ArrayList<>();
                item.appendHoverText(stack, helper.getLevel(), lines, net.minecraft.world.item.TooltipFlag.Default.NORMAL);
                for (var line : lines) hover.add(net.minecraft.network.chat.Component.Serializer.toJsonTree(line));
            } catch (Throwable t) {
                hover.add("error|" + t);
            }
            o.add("tooltip", hover);
            JsonArray attrs = new JsonArray();
            try {
                for (var slot : net.minecraft.world.entity.EquipmentSlot.values()) {
                    for (var entry : stack.getAttributeModifiers(slot).entries()) {
                        attrs.add(Registry.ATTRIBUTE.getKey(entry.getKey()) + "|" + entry.getValue().getAmount() + "|" + entry.getValue().getOperation().name() + "|" + slot.getName());
                    }
                }
            } catch (Throwable t) {
                attrs.add("error|" + t);
            }
            o.add("attributes", attrs);
            if (item instanceof net.minecraft.world.item.TieredItem tool) {
                float best = 1;
                for (var block : Registry.BLOCK) best = Math.max(best, stack.getDestroySpeed(block.defaultBlockState()));
                o.addProperty("toolSpeed", best);
            }
            if (item instanceof BlockItem blockItem) {
                var block = blockItem.getBlock();
                var state = block.defaultBlockState();
                JsonObject b = new JsonObject();
                b.addProperty("block", Registry.BLOCK.getKey(block).toString());
                b.addProperty("blockClass", block.getClass().getSimpleName());
                b.addProperty("hardness", block.defaultDestroyTime());
                b.addProperty("resistance", block.getExplosionResistance());
                try {
                    b.addProperty("light", state.getLightEmission(EmptyBlockGetter.INSTANCE, BlockPos.ZERO));
                } catch (Throwable t) {
                    b.addProperty("light", -1);
                }
                b.addProperty("requiresTool", state.requiresCorrectToolForDrops());
                JsonArray tags = new JsonArray();
                if (state.is(BlockTags.MINEABLE_WITH_PICKAXE)) tags.add("pickaxe");
                if (state.is(BlockTags.MINEABLE_WITH_AXE)) tags.add("axe");
                if (state.is(BlockTags.MINEABLE_WITH_SHOVEL)) tags.add("shovel");
                if (state.is(BlockTags.MINEABLE_WITH_HOE)) tags.add("hoe");
                if (state.is(BlockTags.NEEDS_STONE_TOOL)) tags.add("needs_stone");
                if (state.is(BlockTags.NEEDS_IRON_TOOL)) tags.add("needs_iron");
                if (state.is(BlockTags.NEEDS_DIAMOND_TOOL)) tags.add("needs_diamond");
                b.add("tags", tags);
                o.add("block", b);
            }
            items.add(o);
        }
        root.add("items", items);
        JsonArray blocks = new JsonArray();
        for (var block : Registry.BLOCK) {
            var id = Registry.BLOCK.getKey(block);
            if (!id.getNamespace().equals(ThermalShockReforged.MOD_ID)) continue;
            if (block.asItem() != net.minecraft.world.item.Items.AIR) continue;
            JsonObject b = new JsonObject();
            b.addProperty("id", id.toString());
            b.addProperty("blockClass", block.getClass().getSimpleName());
            b.addProperty("hardness", block.defaultDestroyTime());
            b.addProperty("resistance", block.getExplosionResistance());
            blocks.add(b);
        }
        root.add("blocksWithoutItem", blocks);
        JsonArray entities = new JsonArray();
        for (var type : Registry.ENTITY_TYPE) {
            var id = Registry.ENTITY_TYPE.getKey(type);
            if (!id.getNamespace().equals(ThermalShockReforged.MOD_ID)) continue;
            JsonObject e = new JsonObject();
            e.addProperty("id", id.toString());
            e.addProperty("category", type.getCategory().getName());
            e.addProperty("width", type.getWidth());
            e.addProperty("height", type.getHeight());
            e.addProperty("fireImmune", type.fireImmune());
            e.addProperty("summonable", type.canSummon());
            e.addProperty("lootTable", type.getDefaultLootTable().toString());
            try {
                var instance = type.create(helper.getLevel());
                e.addProperty("class", instance == null ? "" : instance.getClass().getName());
                if (instance instanceof net.minecraft.world.entity.Mob mob) {
                    var field = net.minecraft.world.entity.Mob.class.getDeclaredField("xpReward");
                    field.setAccessible(true);
                    e.addProperty("xp", field.getInt(mob));
                    JsonArray goals = new JsonArray();
                    for (var goal : mob.goalSelector.getAvailableGoals()) goals.add(goal.getPriority() + "|" + goal.getGoal().getClass().getName());
                    e.add("goals", goals);
                    JsonArray targets = new JsonArray();
                    for (var goal : mob.targetSelector.getAvailableGoals()) targets.add(goal.getPriority() + "|" + goal.getGoal().getClass().getName());
                    e.add("targets", targets);
                }
                if (instance != null) instance.discard();
            } catch (Throwable t) {
                e.addProperty("class", "error|" + t);
            }
            JsonObject attrs = new JsonObject();
            if (net.minecraft.world.entity.ai.attributes.DefaultAttributes.hasSupplier(type)) {
                @SuppressWarnings("unchecked")
                var supplier = net.minecraft.world.entity.ai.attributes.DefaultAttributes.getSupplier((net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.LivingEntity>) type);
                Registry.ATTRIBUTE.holders().forEach(holder -> {
                    if (supplier.hasAttribute(holder.value())) attrs.addProperty(holder.key().location().toString(), supplier.getBaseValue(holder.value()));
                });
            }
            e.add("attributes", attrs);
            entities.add(e);
        }
        root.add("entities", entities);
        JsonArray spawns = new JsonArray();
        var biomes = helper.getLevel().registryAccess().registryOrThrow(net.minecraft.core.Registry.BIOME_REGISTRY);
        for (var entry : biomes.entrySet()) {
            for (var category : net.minecraft.world.entity.MobCategory.values()) {
                for (var data : entry.getValue().getMobSettings().getMobs(category).unwrap()) {
                    var typeId = Registry.ENTITY_TYPE.getKey(data.type);
                    if (!typeId.getNamespace().equals(ThermalShockReforged.MOD_ID)) continue;
                    JsonObject s = new JsonObject();
                    s.addProperty("entity", typeId.toString());
                    s.addProperty("biome", entry.getKey().location().toString());
                    s.addProperty("category", category.getName());
                    s.addProperty("weight", data.getWeight().asInt());
                    s.addProperty("min", data.minCount);
                    s.addProperty("max", data.maxCount);
                    spawns.add(s);
                }
            }
        }
        root.add("spawns", spawns);
        try {
            Path out = Path.of(System.getProperty("tsr.wikiDump", "D:/AI临时文件/热力冲击1192/复核/服务器注册.json"));
            Files.createDirectories(out.getParent());
            Files.writeString(out, new GsonBuilder().setPrettyPrinting().create().toJson(root), StandardCharsets.UTF_8);
            ThermalShockReforged.LOGGER.info("Wiki dump written to {}", out);
        } catch (Exception e) {
            helper.fail("Wiki dump failed: " + e);
            return;
        }
        helper.succeed();
    }
}
