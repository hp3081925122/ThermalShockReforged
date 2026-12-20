package com.hp.thermalshockreforged.content.bio;

import com.hp.thermalshockreforged.entity.bio.BioMobs;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

public record BioFusion(String input, String output, boolean tuned, int success, int rolls,
                        int mistakes, int rottenMax, String advancement) {
    // 概率保留原来的整数抽取范围，改造失败时先判定是否生成失误体。
    public static final List<BioFusion> ALL = List.of(
            cloneCell("sentrapede", "sentrarius", 7, 10, 1),
            tune("sentrapede_cell", "slickpede_spawn_egg", 3, 3, 3),
            cloneCell("pondler", "pondler", 7, 10, 6),
            tune("pondler_cell", "surstromming", 1, 3, 6),
            cloneCell("razorwing", "razorwing", 7, 10, 6),
            tune("razorwing_cell", "butterbug_spawn_egg", 2, 3, 6),
            cloneCell("trilobite", "trilobite", 2, 15, 6),
            cloneCell("roly_poly", "willograde", 2, 10, 6),
            tune("roly_poly_cell", "vermillion_fungus_sapling", 6, 2, 1),
            cloneCell("chilloo", "chilloo", 7, 10, 2),
            cloneCell("probosker", "probosker", 7, 10, 2),
            cloneCell("glastrekker", "glastrekker", 6, 10, 5),
            plant("gel_bulb_seed", "gelshooter_seed", 8),
            plant("volt_flower", "tesla_reed_seed", 10),
            plant("hearthfly_branch_seed", "flytrap_seed", 11));

    private static BioFusion cloneCell(String cell, String mob, int success, int rolls, int rottenMax) {
        return new BioFusion(cell + "_cell", mob + "_spawn_egg", false, success, rolls, 0, rottenMax, "biofuser_get");
    }

    private static BioFusion tune(String cell, String output, int success, int mistakes, int rottenMax) {
        return new BioFusion(cell, output, true, success, 10, mistakes, rottenMax, "helion_tuner_get");
    }

    private static BioFusion plant(String input, String output, int rolls) {
        return new BioFusion(input, output, true, 3, rolls, 0, 2, "gelshooter_get");
    }

    public Ingredient first() { return Ingredient.of(BioContent.item(input)); }
    public Ingredient second() { return tuned ? Ingredient.of(BuiltInRegistries.ITEM.getOrThrow(ItemTags.create(BioContent.id("biomod")))) : first(); }
    public ItemStack result() { return new ItemStack(BioContent.item(output)); }

    static boolean craft(ServerPlayer player, Container storage, BlockPos pos) {
        var level = player.level();
        for (BioFusion recipe : ALL) {
            if (!storage.getItem(0).is(BioContent.item(recipe.input)) || !recipe.second().test(storage.getItem(1))) continue;
            if (recipe.tuned && !level.getBlockState(pos.above()).is(BioContent.TUNER.get())) continue;
            if (recipe.result().isEmpty()) return false;
            storage.removeItem(0, 1);
            storage.removeItem(1, 1);
            level.playSound(null, pos, BuiltInRegistries.SOUND_EVENT.getValue(BioContent.id("fusing")), SoundSource.NEUTRAL, 1, 1);
            var random = level.getRandom();
            int roll = random.nextInt(recipe.rolls);
            if (roll < recipe.success) {
                storage.setItem(2, recipe.result());
                var advancement = level.getServer().getAdvancements().get(BioContent.id(recipe.advancement));
                if (advancement != null) {
                    var progress = player.getAdvancements().getOrStartProgress(advancement);
                    if (!progress.isDone()) for (String key : progress.getRemainingCriteria()) player.getAdvancements().award(advancement, key);
                }
            } else if (roll < recipe.success + recipe.mistakes) {
                // 原版在每一步循环判定时重新抽取数量，真菌树苗分支固定生成一个。
                for (int i = 0; i < (recipe.input.equals("roly_poly_cell") ? 1 : 1 + random.nextInt(3)); i++) {
                    var mob = BioMobs.MISTAKE.get().spawn(level, pos.above(), EntitySpawnReason.MOB_SUMMONED);
                    if (mob != null) mob.setYRot(random.nextFloat() * 360);
                }
            } else {
                storage.setItem(2, new ItemStack(BioContent.item("rotten_cells"), 1 + random.nextInt(recipe.rottenMax)));
            }
            storage.setChanged();
            return true;
        }
        return false;
    }
}
