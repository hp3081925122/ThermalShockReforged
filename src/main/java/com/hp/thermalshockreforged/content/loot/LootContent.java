package com.hp.thermalshockreforged.content.loot;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.world.WorldProgressData;
import com.hp.thermalshockreforged.config.WorldRulesConfig;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public final class LootContent {
    private static final String UNLIMITED_KEY = ThermalShockReforged.MOD_ID + ":unlimited_lifetime";
    private static final DeferredRegister<LootItemConditionType> CONDITIONS = DeferredRegister.create(Registry.LOOT_ITEM_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<LootItemFunctionType> FUNCTIONS = DeferredRegister.create(Registry.LOOT_FUNCTION_REGISTRY, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<LootItemConditionType> WORLD_CRUX = CONDITIONS.register("world_crux", () -> new LootItemConditionType(serializer(WorldCrux.CODEC)));
    public static final RegistryObject<LootItemConditionType> GAME_RULE = CONDITIONS.register("game_rule", () -> new LootItemConditionType(serializer(GameRule.CODEC)));
    public static final RegistryObject<LootItemFunctionType> UNLIMITED_LIFETIME = FUNCTIONS.register("unlimited_lifetime", () -> new LootItemFunctionType(serializer(UnlimitedLifetime.CODEC)));

    private static <T> net.minecraft.world.level.storage.loot.Serializer<T> serializer(MapCodec<T> fields) {
        return new net.minecraft.world.level.storage.loot.Serializer<>() {
            @Override public void serialize(com.google.gson.JsonObject json, T value, com.google.gson.JsonSerializationContext context) {
                var data = fields.codec().encodeStart(com.mojang.serialization.JsonOps.INSTANCE, value).getOrThrow(false, ThermalShockReforged.LOGGER::error);
                data.getAsJsonObject().entrySet().forEach(entry -> json.add(entry.getKey(), entry.getValue()));
            }

            @Override public T deserialize(com.google.gson.JsonObject json, com.google.gson.JsonDeserializationContext context) {
                return fields.codec().parse(com.mojang.serialization.JsonOps.INSTANCE, json).getOrThrow(false, ThermalShockReforged.LOGGER::error);
            }
        };
    }

    private LootContent() { }

    public static void register(IEventBus bus) {
        CONDITIONS.register(bus);
        FUNCTIONS.register(bus);
        MinecraftForge.EVENT_BUS.addListener(LootContent::itemJoined);
    }

    private static void itemJoined(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof ItemEntity item)) return;
        var stack = item.getItem();
        var data = stack.getTag();
        if (data == null || !data.contains(UNLIMITED_KEY)) return;
        var copy = stack.copy();
        copy.removeTagKey(UNLIMITED_KEY);
        item.setItem(copy);
        item.setUnlimitedLifetime();
    }

    public static net.minecraft.resources.ResourceLocation table(String path) {
        return new ResourceLocation(ThermalShockReforged.MOD_ID, path);
    }

    public static List<ItemStack> roll(ServerLevel level, String path, Entity entity) {
        var params = new LootContext.Builder(level).withParameter(LootContextParams.ORIGIN, entity.position()).withParameter(LootContextParams.THIS_ENTITY, entity).create(LootContextParamSets.GIFT);
        return level.getServer().getLootTables().get(table(path)).getRandomItems(params);
    }

    public static void dropBlockTable(ServerLevel level, String path, BlockState state, BlockPos pos, Vec3 at) {
        var params = new LootContext.Builder(level).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos)).withParameter(LootContextParams.BLOCK_STATE, state).withParameter(LootContextParams.TOOL, ItemStack.EMPTY).create(LootContextParamSets.BLOCK);
        for (var stack : level.getServer().getLootTables().get(table(path)).getRandomItems(params)) spawn(level, at, stack, 10);
    }

    public static boolean spawn(ServerLevel level, Vec3 at, ItemStack stack, int pickUpDelay) {
        var item = new ItemEntity(level, at.x, at.y, at.z, stack);
        item.setPickUpDelay(pickUpDelay);
        return level.addFreshEntity(item);
    }

    public record WorldCrux(double min) implements LootItemCondition {
        static final MapCodec<WorldCrux> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.DOUBLE.fieldOf("min").forGetter(WorldCrux::min)).apply(instance, WorldCrux::new));
        @Override public LootItemConditionType getType() { return WORLD_CRUX.get(); }
        @Override public boolean test(LootContext context) { return WorldProgressData.get(context.getLevel()).worldCrux() >= min; }
    }

    public record GameRule(String rule) implements LootItemCondition {
        static final MapCodec<GameRule> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.STRING.fieldOf("rule").forGetter(GameRule::rule)).apply(instance, GameRule::new));
        @Override public LootItemConditionType getType() { return GAME_RULE.get(); }
        @Override public boolean test(LootContext context) {
            if (rule.equals("loqendiaDropHeartCrystals")) return WorldRulesConfig.DROP_HEART_CRYSTALS.get();
            var result = new boolean[] { false };
            var found = new boolean[] { false };
            GameRules.visitGameRuleTypes(new GameRules.GameRuleTypeVisitor() {
                @Override public void visitBoolean(GameRules.Key<GameRules.BooleanValue> key, GameRules.Type<GameRules.BooleanValue> type) {
                    if (!key.getId().equals(rule)) return;
                    found[0] = true;
                    result[0] = context.getLevel().getGameRules().getBoolean(key);
                }
            });
            if (!found[0]) ThermalShockReforged.LOGGER.warn("Loot condition references unknown boolean game rule: {}", rule);
            return result[0];
        }
    }

    public record UnlimitedLifetime() implements LootItemFunction {
        static final UnlimitedLifetime INSTANCE = new UnlimitedLifetime();
        static final MapCodec<UnlimitedLifetime> CODEC = MapCodec.unit(INSTANCE);
        @Override public LootItemFunctionType getType() { return UNLIMITED_LIFETIME.get(); }
        @Override public ItemStack apply(ItemStack stack, LootContext context) {
            stack.getOrCreateTag().putBoolean(UNLIMITED_KEY, true);
            return stack;
        }
    }
}
