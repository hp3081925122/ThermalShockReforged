package com.hp.thermalshockreforged.compat.jei;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.bio.BioContent;
import com.hp.thermalshockreforged.content.recipe.BiofusingRecipe;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

final class BioFusionCategory implements IRecipeCategory<BiofusingRecipe> {
    static final RecipeType<BiofusingRecipe> TYPE = RecipeType.create(ThermalShockReforged.MOD_ID, "biofusing_recipe_type", BiofusingRecipe.class);
    private static final Identifier BACKGROUND = BioContent.id("textures/screens/biofuser_small_jei.png");
    private static final String PREFIX = "jei.thermal_shock_reforged.biofusing.";
    private final IDrawable icon;

    BioFusionCategory(IGuiHelper helper) { icon = helper.createDrawableItemStack(new ItemStack(BioContent.BLOCK.get())); }
    @Override public RecipeType<BiofusingRecipe> getRecipeType() { return TYPE; }
    @Override public Component getTitle() { return Component.translatable("block.thermal_shock_reforged.biofuser"); }
    @Override public IDrawable getIcon() { return icon; }
    @Override public int getWidth() { return 142; }
    @Override public int getHeight() { return 58; }

    @Override public void draw(BiofusingRecipe display, IRecipeSlotsView slots, GuiGraphicsExtractor graphics, double mouseX, double mouseY) {
        graphics.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, BACKGROUND, 25, 0, 0, 0, 92, 58, 46, 29, 46, 29);
    }

    @Override public void setRecipe(IRecipeLayoutBuilder builder, BiofusingRecipe display, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.CRAFTING_STATION, 3, 30).setStandardSlotBackground().addItemStacks(List.of(new ItemStack(BioContent.BLOCK.get())));
        builder.addSlot(RecipeIngredientRole.INPUT, 42, 30).addItemStacks(display.ingredients().get(0).items().map(ItemStack::new).toList());
        builder.addSlot(RecipeIngredientRole.INPUT, 84, 30).addItemStacks(display.ingredients().get(1).items().map(ItemStack::new).toList());
        var output = builder.addSlot(RecipeIngredientRole.OUTPUT, 63, 4).addItemStacks(List.of(display.output().create()));
        var recipe = display.rule();
        if (recipe == null) return;
        var notes = new ArrayList<Component>();
        notes.add(Component.translatable(PREFIX + "success", chance(recipe.success(), recipe.rolls())));
        String count = recipe.rottenMax() == 1 ? "1" : "1–" + recipe.rottenMax();
        int rotten = recipe.rolls() - recipe.success() - recipe.mistakes();
        var failure = Component.translatable(PREFIX + "rotten", count, chance(rotten, recipe.rolls()));
        notes.add(failure);
        if (recipe.mistakes() > 0) {
            notes.add(Component.translatable(PREFIX + "mistake", recipe.input().equals("roly_poly_cell") ? "1" : "1–3", chance(recipe.mistakes(), recipe.rolls())));
        }
        if (recipe.tuned()) {
            var hint = Component.translatable(PREFIX + "tuner");
            notes.add(hint);
            builder.addSlot(RecipeIngredientRole.CRAFTING_STATION, 3, 10).setStandardSlotBackground().addItemStacks(List.of(new ItemStack(BioContent.TUNER.get())))
                    .addRichTooltipCallback((view, tooltip) -> tooltip.add(hint));
        }
        output.addRichTooltipCallback((view, tooltip) -> tooltip.addAll(notes));
        builder.addSlot(RecipeIngredientRole.OUTPUT, 123, 30).setStandardSlotBackground().addItemStacks(List.of(new ItemStack(BioContent.item("rotten_cells"))))
                .addRichTooltipCallback((view, tooltip) -> tooltip.add(failure));
    }

    private static String chance(int successes, int rolls) {
        return String.format(Locale.ROOT, "%.1f", 100.0 * successes / rolls).replaceFirst("\\.0$", "") + "%";
    }
}
