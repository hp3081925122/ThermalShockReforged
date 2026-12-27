package com.hp.thermalshockreforged.backport;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraftforge.fml.ModList;

public final class LegacyStructureBlocks {
    private static final boolean KEEP_ORIGINAL = ModList.get().isLoaded("onetwenty");

    private LegacyStructureBlocks() {}

    // 在区块调色板解码前转换，避免把旧模组的注册号映射到已有的原版注册号。
    public static void convert(CompoundTag chunk) {
        if (KEEP_ORIGINAL) return;
        var sections = chunk.getList("sections", Tag.TAG_COMPOUND);
        boolean affected = false;
        for (int i = 0; i < sections.size(); i++) {
            var section = sections.getCompound(i);
            if (!section.contains("block_states")) continue;
            var palette = section.getCompound("block_states").getList("palette", Tag.TAG_COMPOUND);
            for (int k = 0; k < palette.size(); k++) {
                var state = palette.getCompound(k);
                var id = state.getString("Name");
                if (!id.startsWith("onetwenty:")) continue;
                var props = state.getCompound("Properties");
                String replacement = switch (id) {
                    case "onetwenty:bamboo_fence", "onetwenty:bamboo_planks", "onetwenty:bamboo_slab",
                         "onetwenty:bamboo_stairs", "onetwenty:bamboo_trapdoor", "onetwenty:bamboo_sign",
                         "onetwenty:bamboo_wall_sign" -> id.replace("onetwenty:bamboo", "minecraft:birch");
                    case "onetwenty:cherry_sign", "onetwenty:cherry_wall_sign" -> id.replace("onetwenty:cherry", "minecraft:mangrove");
                    case "onetwenty:bamboo_hanging_sign" -> {
                        props.remove("attached");
                        yield "minecraft:birch_sign";
                    }
                    case "onetwenty:spruce_wall_hanging_sign" -> "minecraft:spruce_wall_sign";
                    case "onetwenty:decorated_pot" -> {
                        state.remove("Properties");
                        yield "minecraft:red_terracotta";
                    }
                    case "onetwenty:chiseled_bookshelf" -> {
                        boolean filled = false;
                        for (int slot = 0; slot < 6; slot++)
                            filled |= "true".equals(props.getString("slot_" + slot + "_occupied"));
                        state.remove("Properties");
                        if (filled) {
                            var barrel = new CompoundTag();
                            barrel.putString("facing", props.getString("facing"));
                            barrel.putString("open", "false");
                            state.put("Properties", barrel);
                        }
                        yield filled ? "minecraft:barrel" : "minecraft:bookshelf";
                    }
                    default -> null;
                };
                if (replacement != null) {
                    state.putString("Name", replacement);
                    affected = true;
                }
            }
        }
        if (!affected) return;
        var tiles = chunk.getList("block_entities", Tag.TAG_COMPOUND);
        for (int i = tiles.size() - 1; i >= 0; i--) {
            var tile = tiles.getCompound(i);
            switch (tile.getString("id")) {
                case "onetwenty:decorated_pot" -> tiles.remove(i);
                case "onetwenty:chiseled_bookshelf" -> {
                    if (tile.getList("Items", Tag.TAG_COMPOUND).isEmpty()) tiles.remove(i);
                    else {
                        tile.putString("id", "minecraft:barrel");
                        tile.remove("last_interacted_slot");
                    }
                }
                case "onetwenty:sign_block_entity", "onetwenty:hanging_sign_block_entity" -> {
                    tile.putString("id", "minecraft:sign");
                    var front = tile.getCompound("front_text");
                    var lines = front.getList("messages", Tag.TAG_STRING);
                    if (lines.size() == 4) {
                        for (int line = 0; line < 4; line++) tile.putString("Text" + (line + 1), lines.getString(line));
                        tile.putString("Color", front.getString("color"));
                        tile.putBoolean("GlowingText", front.getBoolean("has_glowing_text"));
                    }
                }
            }
        }
    }
}
