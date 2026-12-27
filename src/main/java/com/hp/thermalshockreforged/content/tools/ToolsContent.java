package com.hp.thermalshockreforged.content.tools;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.MaterialContent;
import com.hp.thermalshockreforged.content.terrain.TerrainContent;
import com.hp.thermalshockreforged.content.weapons.HeldWeaponState;
import java.util.List;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public final class ToolsContent {
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    private static final Map<String, RegistryObject<Item>> ENTRIES = new LinkedHashMap<>();

    static {
        register("ghostglass_sword", new NativeTier(500, 10, -1.5F, 2, 19, () -> Ingredient.of(MaterialContent.items().get("malachite").get())), tier -> new GhostglassSwordItem(tier, 3, 2, new Item.Properties()));
        register("bloodstone_axe", new NativeTier(1500, 8.0f, 7.0f, 3, 21, () -> Ingredient.of(MaterialContent.items().get("bloodstone").get())), (tier) -> new AxeItem(tier, 1.0f, -3.0f, new Item.Properties()));
        register("bloodstone_hoe", new NativeTier(1500, 8.0f, 2.0f, 3, 21, () -> Ingredient.of(MaterialContent.items().get("bloodstone").get())), (tier) -> new HoeItem(tier, 0, -3.0f, new Item.Properties()));
        register("bloodstone_pickaxe", new NativeTier(1500, 8.0f, 1.0f, 3, 21, () -> Ingredient.of(MaterialContent.items().get("bloodstone").get())), (tier) -> new PickaxeItem(tier, 1, -2.8f, new Item.Properties()));
        register("bloodstone_shovel", new NativeTier(1500, 8.0f, 1.0f, 3, 21, () -> Ingredient.of(MaterialContent.items().get("bloodstone").get())), (tier) -> new ShovelItem(tier, 1.0f, -2.8f, new Item.Properties()));
        register("bloodstone_sword", new NativeTier(1500, 10.0f, 2.0f, 3, 21, () -> Ingredient.of(MaterialContent.items().get("bloodstone").get())), (tier) -> new SwordItem(tier, 3, -2.4f, new Item.Properties()));
        register("bone_axe", new NativeTier(100, 5.0f, 4.5f, 1, 5, () -> Ingredient.of(MaterialContent.items().get("ashen_bone").get(), Items.BONE)), (tier) -> new DescribedAxe(tier, 1, -3.0f, new Item.Properties(), "item.thermal_shock_reforged.bone_axe.description_0"));
        register("bone_pickaxe", new NativeTier(100, 5.0f, -0.5f, 1, 5, () -> Ingredient.of(MaterialContent.items().get("ashen_bone").get(), Items.BONE)), (tier) -> new DescribedPickaxe(tier, 1, -2.8f, new Item.Properties(), "item.thermal_shock_reforged.bone_pickaxe.description_0"));
        register("bone_shovel", new NativeTier(100, 5.0f, -0.5f, 1, 5, () -> Ingredient.of(MaterialContent.items().get("ashen_bone").get(), Items.BONE)), (tier) -> new DescribedShovel(tier, 1, -2.8f, new Item.Properties(), "item.thermal_shock_reforged.bone_shovel.description_0"));
        register("bone_sword", new NativeTier(100, 5.0f, 0.5f, 1, 5, () -> Ingredient.of(MaterialContent.items().get("ashen_bone").get(), Items.BONE)), (tier) -> new DescribedSword(tier, 3, -2.2f, new Item.Properties(), 2, "item.thermal_shock_reforged.bone_sword.description_0", "item.thermal_shock_reforged.bone_sword.description_1"));
        register("ghostglass_pick", new NativeTier(422, 29, 0, 2, 19, () -> Ingredient.of(MaterialContent.items().get("malachite").get())), tier -> new GhostglassPickItem(tier, 1, -2.8F, new Item.Properties()));
        register("carborundum_axe", new NativeTier(900, 15.0f, 9.0f, 3, 16, () -> Ingredient.of(MaterialContent.items().get("carborundum").get())), (tier) -> new AxeItem(tier, 1.0f, -2.8f, new Item.Properties()));
        register("carborundum_pickaxe", new NativeTier(900, 15.0f, 1.0f, 3, 16, () -> Ingredient.of(MaterialContent.items().get("carborundum").get())), (tier) -> new PickaxeItem(tier, 1, -2.8f, new Item.Properties()));
        register("carborundum_shovel", new NativeTier(900, 15.0f, 1.0f, 3, 16, () -> Ingredient.of(MaterialContent.items().get("carborundum").get())), (tier) -> new ShovelItem(tier, 1.0f, -2.8f, new Item.Properties()));
        register("carborundum_sword", new NativeTier(900, 15.0f, 3.5f, 3, 16, () -> Ingredient.of(MaterialContent.items().get("carborundum").get())), (tier) -> new SwordItem(tier, 3, -2.4f, new Item.Properties()));
        register("cobalt_axe", new NativeTier(400, 7.0f, 5.0f, 3, 5, () -> Ingredient.of(TerrainContent.COBALT.get())), (tier) -> new CobaltAxe(tier, 1, -3.0f, new Item.Properties()));
        register("ruby_axe", new NativeTier(1200, 10.0f, 7.0f, 3, 21, () -> Ingredient.of(MaterialContent.items().get("ruby").get())), (tier) -> new AxeItem(tier, 1.0f, -3.0f, new Item.Properties()));
        register("ruby_hoe", new NativeTier(1200, 10.0f, 2.0f, 3, 21, () -> Ingredient.of(MaterialContent.items().get("ruby").get())), (tier) -> new HoeItem(tier, 0, -3.0f, new Item.Properties()));
        register("ruby_pickaxe", new NativeTier(1200, 10.0f, 1.0f, 3, 21, () -> Ingredient.of(MaterialContent.items().get("ruby").get())), (tier) -> new PickaxeItem(tier, 1, -2.8f, new Item.Properties()));
        register("ruby_shovel", new NativeTier(1200, 10.0f, 1.0f, 3, 21, () -> Ingredient.of(MaterialContent.items().get("ruby").get())), (tier) -> new ShovelItem(tier, 1.0f, -2.8f, new Item.Properties()));
        register("ruby_sword", new NativeTier(1200, 10.0f, 2.0f, 3, 21, () -> Ingredient.of(MaterialContent.items().get("ruby").get())), (tier) -> new SwordItem(tier, 3, -2.4f, new Item.Properties()));
        register("stratosilver_auger", new NativeTier(5000, 50.0f, 1.0f, 3, 8, () -> Ingredient.of(MaterialContent.items().get("stratus_alloy").get())), (tier) -> new DescribedShovel(tier, 1, -2.5f, new Item.Properties(), "item.thermal_shock_reforged.stratosilver_auger.description_0"));
        register("stratosilver_chainsaw", new NativeTier(5000, 50.0f, 2.0f, 3, 8, () -> Ingredient.of(MaterialContent.items().get("stratus_alloy").get())), (tier) -> new DescribedAxe(tier, 1, -1.0f, new Item.Properties(), "item.thermal_shock_reforged.stratosilver_chainsaw.description_0"));
        register("stratosilver_drill", new NativeTier(5800, 50.0f, 1.0f, 3, 8, () -> Ingredient.of(MaterialContent.items().get("stratus_alloy").get())), (tier) -> new DescribedPickaxe(tier, 1, -2.8f, new Item.Properties(), "item.thermal_shock_reforged.stratosilver_drill.description_0"));
    }

    private ToolsContent() { }

    public static void register(IEventBus bus) { ITEMS.register(bus); }

    public static Map<String, RegistryObject<Item>> items() { return Collections.unmodifiableMap(ENTRIES); }

    private static void register(String id, Tier tier, java.util.function.Function<Tier, Item> factory) {
        ENTRIES.put(id, ITEMS.register(id, () -> factory.apply(tier)));
    }

    private record NativeTier(int uses, float speed, float damage, int incorrect, int enchantability, Supplier<Ingredient> repair) implements Tier {
        @Override public int getUses() { return uses; }
        @Override public float getSpeed() { return speed; }
        @Override public float getAttackDamageBonus() { return damage; }
        @Override public int getLevel() { return incorrect; }
        @Override public int getEnchantmentValue() { return enchantability; }
        @Override public Ingredient getRepairIngredient() { return repair.get(); }
    }

    private static void tooltip(List<String> keys, List<Component> lines) { keys.forEach(key -> lines.add(Component.translatable(key))); }

    private static final class DescribedPickaxe extends PickaxeItem {
        private final List<String> descriptions;
        private DescribedPickaxe(Tier tier, int damage, float speed, Properties properties, String... descriptions) {
            super(tier, damage, speed, properties);
            this.descriptions = List.of(descriptions);
        }
        @Override
        public void appendHoverText(ItemStack stack, net.minecraft.world.level.Level context, List<Component> lines, TooltipFlag flag) {
            super.appendHoverText(stack, context, lines, flag);
            tooltip(descriptions, lines);
        }
    }

    private static final class DescribedAxe extends AxeItem {
        private final List<String> descriptions;
        private DescribedAxe(Tier tier, int damage, float speed, Properties properties, String... descriptions) {
            super(tier, damage, speed, properties);
            this.descriptions = List.of(descriptions);
        }
        @Override
        public void appendHoverText(ItemStack stack, net.minecraft.world.level.Level context, List<Component> lines, TooltipFlag flag) {
            super.appendHoverText(stack, context, lines, flag);
            tooltip(descriptions, lines);
        }
    }

    private static final class DescribedShovel extends ShovelItem {
        private final List<String> descriptions;
        private DescribedShovel(Tier tier, int damage, float speed, Properties properties, String... descriptions) {
            super(tier, damage, speed, properties);
            this.descriptions = List.of(descriptions);
        }
        @Override
        public void appendHoverText(ItemStack stack, net.minecraft.world.level.Level context, List<Component> lines, TooltipFlag flag) {
            super.appendHoverText(stack, context, lines, flag);
            tooltip(descriptions, lines);
        }
    }

    private static class DescribedSword extends SwordItem {
        private final List<String> descriptions;
        private final int reach;
        private DescribedSword(Tier tier, int damage, float speed, Properties properties, String... descriptions) {
            this(tier, damage, speed, properties, 0, descriptions);
        }
        private DescribedSword(Tier tier, int damage, float speed, Properties properties, int reach, String... descriptions) {
            super(tier, damage, speed, properties);
            this.descriptions = List.of(descriptions);
            this.reach = reach;
        }
        @Override
        public void inventoryTick(ItemStack stack, net.minecraft.world.level.Level level, Entity entity, int slot, boolean selected) {
            super.inventoryTick(stack, level, entity, slot, selected);
            if (reach > 0 && selected && entity instanceof LivingEntity living) HeldWeaponState.refreshReach(living, reach);
        }
        @Override
        public void appendHoverText(ItemStack stack, net.minecraft.world.level.Level context, List<Component> lines, TooltipFlag flag) {
            super.appendHoverText(stack, context, lines, flag);
            tooltip(descriptions, lines);
        }
    }
}
