package com.hp.thermalshockreforged.content.trial;

import com.hp.thermalshockreforged.ThermalShockReforged;
import java.util.function.Function;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.random.SimpleWeightedRandomList;

record TrialRules(int radius, int interval, float total, float simultaneous, float totalPerPlayer, float simultaneousPerPlayer,
                  SimpleWeightedRandomList<CompoundTag> waves, SimpleWeightedRandomList<ResourceLocation> rewards,
                  ResourceLocation drops) {
    static final ResourceLocation EMPTY = new ResourceLocation("minecraft:empty");

    static TrialRules read(CompoundTag data) {
        var loot = weighted(data, "loot_tables_to_eject", t -> ResourceLocation.tryParse(t.getString("data")));
        // 只有手动放置、没有指定战利品表的笼子才使用模组自带的试炼奖励池。
        if (!data.contains("loot_tables_to_eject")) {
            var pool = SimpleWeightedRandomList.<ResourceLocation>builder();
            for (String area : new String[]{"frost_drill", "infected_ruins", "prospector_depot", "stratus_station"})
                pool.add(new ResourceLocation(ThermalShockReforged.MOD_ID, "chests/" + area + "/trial_reward"), 1);
            loot = pool.build();
        }
        var drop = ResourceLocation.tryParse(data.getString("items_to_drop_when_ominous"));
        return new TrialRules(Math.max(0, (int)number(data, "spawn_range", 4)), Math.max(0, (int)number(data, "ticks_between_spawn", 40)),
                number(data, "total_mobs", 6), number(data, "simultaneous_mobs", 2),
                number(data, "total_mobs_added_per_player", 2), number(data, "simultaneous_mobs_added_per_player", 1),
                weighted(data, "spawn_potentials", t -> t.getCompound("data")), loot,
                drop == null || drop.getPath().isEmpty() ? EMPTY : drop);
    }

    private static float number(CompoundTag tag, String key, float fallback) {
        return tag.contains(key, Tag.TAG_ANY_NUMERIC) ? tag.getFloat(key) : fallback;
    }

    private static <T> SimpleWeightedRandomList<T> weighted(CompoundTag data, String key, Function<CompoundTag,T> decode) {
        var entries = SimpleWeightedRandomList.<T>builder();
        for (var value : data.getList(key, Tag.TAG_COMPOUND)) {
            var entry = (CompoundTag)value;
            T decoded = decode.apply(entry);
            if (decoded != null) entries.add(decoded, Math.max(1, entry.getInt("weight")));
        }
        return entries.build();
    }

    int target(int players) { return (int)Math.floor(total + totalPerPlayer * Math.max(0, players - 1)); }
    int capacity(int players) { return (int)Math.floor(simultaneous + simultaneousPerPlayer * Math.max(0, players - 1)); }
}
