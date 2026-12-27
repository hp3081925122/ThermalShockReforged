package com.hp.thermalshockreforged.content.trial;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.backport.SpawnHooks;
import com.mojang.authlib.GameProfile;
import java.io.IOException;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import static com.hp.thermalshockreforged.content.trial.TrialCageBlock.*;
import static com.hp.thermalshockreforged.gametest.Checks.require;

@GameTestHolder(ThermalShockReforged.MOD_ID)
@PrefixGameTestTemplate(false)
public final class TrialCageTests {
    private static final String ID = ThermalShockReforged.MOD_ID + ":trial_spawner";

    private static List<CompoundTag> configurations(ServerLevel level) throws IOException {
        var cages = new ArrayList<CompoundTag>();
        var manager = level.getServer().getResourceManager();
        for (var id : manager.listResources("structures", k -> k.getNamespace().equals(ThermalShockReforged.MOD_ID)
                && k.getPath().endsWith(".nbt")).keySet()) {
            try (var stream = manager.open(id)) {
                var structure = NbtIo.readCompressed(stream);
                var palette = structure.getList("palette", Tag.TAG_COMPOUND);
                for (int i = 0; i < palette.size(); i++) {
                    if (!ID.equals(palette.getCompound(i).getString("Name"))) continue;
                    for (var block : structure.getList("blocks", Tag.TAG_COMPOUND)) {
                        var entry = (CompoundTag)block;
                        if (entry.getInt("state") == i) cages.add(entry.getCompound("nbt"));
                    }
                }
            }
        }
        return cages;
    }

    @GameTest(template = "migration_empty", timeoutTicks = 300)
    public static void trialTemplatesAndSpawns(GameTestHelper helper) throws IOException {
        var server = helper.getLevel();
        var pos = helper.absolutePos(new BlockPos(3, 3, 3));
        var cages = configurations(server);
        var types = new HashSet<String>();
        var rewards = new HashSet<ResourceLocation>();
        require(helper, cages.size() == 14, "Unexpected trial cage count");
        for (var tag : cages) {
            require(helper, ID.equals(tag.getString("id")) && tag.getInt("target_cooldown_length") == 24000
                    && tag.getInt("required_player_range") == 14, "Wrong cage ID, cooldown or player range");
            for (boolean cursed : new boolean[]{false, true}) {
                var config = TrialRules.read(tag.getCompound(cursed ? "ominous_config" : "normal_config"));
                require(helper, config.radius() == 3 && config.drops().equals(TrialRules.EMPTY), "Trial spawn or item drop settings changed");
                var wave = config.waves().getRandomValue(server.random).orElseThrow();
                String name = wave.getCompound("entity").getString("id");
                types.add(name);
                var reward = config.rewards().getRandomValue(server.random).orElseThrow();
                if (rewards.add(reward)) require(helper, !TrialSpawning.loot(server, reward, 0).isEmpty(), "Empty reward " + reward);
                Entity spawned = null;
                for (int i = 0; i < 48 && spawned == null; i++)
                    spawned = TrialSpawning.spawn(server, pos, config.radius(), wave, cursed);
                require(helper, spawned instanceof Mob mob && mob.isPersistenceRequired()
                        && EntityType.getKey(mob.getType()).toString().equals(name), "Unable to spawn trial mob " + name);
                spawned.discard();
                require(helper, !SpawnHooks.isTrial(MobSpawnType.SPAWNER), "Leaked trial placement into normal spawner");
            }
        }
        require(helper, types.size() == 8 && rewards.size() == 4, "Trial mob or loot inventory incomplete");
        ThermalShockReforged.LOGGER.info("Trial templates verified: cages={}, modes=28, mobTypes={}, rewards={}", cages.size(), types, rewards);
        helper.succeed();
    }

    @GameTest(template = "migration_empty", timeoutTicks = 100)
    public static void trialEggAndLight(GameTestHelper helper) {
        var level = helper.getLevel();
        // 测试世界的模板埋在地下，亮度用例在同一区块的露天空域运行。
        var pos = helper.absolutePos(new BlockPos(3, 3, 3)).atY(level.getMaxBuildHeight() - 48);
        level.setBlockAndUpdate(pos, TrialContent.BLOCK.get().defaultBlockState());
        var cage = (TrialCage)level.getBlockEntity(pos);
        var player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "TrialEgg"));
        var hand = net.minecraft.world.InteractionHand.MAIN_HAND;
        player.setItemInHand(hand, Items.ZOMBIE_SPAWN_EGG.getDefaultInstance());
        var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(pos),
                net.minecraft.core.Direction.UP, pos, false);
        cage.getBlockState().use(level, player, hand, hit);
        tick(level, cage);
        var data = cage.saveWithoutMetadata();
        require(helper, player.getItemInHand(hand).isEmpty()
                && cage.getBlockState().getValue(PHASE) == Phase.WAITING_FOR_PLAYERS
                && data.getCompound("spawn_data").getCompound("entity").getString("id").equals("minecraft:zombie"),
                "Spawn egg did not configure trial");
        var open = pos.above(12);
        require(helper, level.getBrightness(net.minecraft.world.level.LightLayer.SKY, open) == 15, "Expected clear sky");
        for (int i = 0; i < 16; i++)
            require(helper, SpawnHooks.checkTrialPlacement(EntityType.ZOMBIE, level, open), "Bright trial zombie denied");
        require(helper, !SpawnHooks.isTrial(MobSpawnType.SPAWNER), "Leaked light override");
        var wave = data.getCompound("spawn_data");
        var coords = new ListTag();
        coords.add(DoubleTag.valueOf(open.getX() + .5));
        coords.add(DoubleTag.valueOf(open.getY()));
        coords.add(DoubleTag.valueOf(open.getZ() + .5));
        wave.getCompound("entity").put("Pos", coords);
        var rules = new CompoundTag();
        var dark = new ListTag();
        dark.add(IntTag.valueOf(0));
        dark.add(IntTag.valueOf(0));
        rules.put("sky_light_limit", dark);
        wave.put("custom_spawn_rules", rules);
        require(helper, TrialSpawning.spawn(level, pos, 4, wave, false) == null, "Explicit sky light limit ignored");
        wave.remove("custom_spawn_rules");
        var zombie = TrialSpawning.spawn(level, pos, 4, wave, false);
        require(helper, zombie != null && zombie.getType() == EntityType.ZOMBIE, "Trial zombie unavailable under open sky");
        zombie.discard();
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        helper.succeed();
    }

    @GameTest(template = "migration_empty", timeoutTicks = 100)
    public static void trialDelayedDrop(GameTestHelper helper) {
        var level = helper.getLevel();
        var pos = helper.absolutePos(new BlockPos(3, 4, 3));
        var drop = TrialContent.DROP.get().create(level);
        drop.setPos(net.minecraft.world.phys.Vec3.atCenterOf(pos));
        drop.prepare(Items.SPECTRAL_ARROW.getDefaultInstance());
        var tag = drop.saveWithoutId(new CompoundTag());
        int delay = tag.getInt("spawn_item_after_ticks");
        require(helper, delay >= 60 && delay <= 120, "Invalid drop delay");
        var loaded = TrialContent.DROP.get().create(level);
        loaded.load(tag);
        require(helper, loaded.getItem().is(Items.SPECTRAL_ARROW), "Lost projectile after load");
        level.addFreshEntity(loaded);
        for (int i = 1; i < delay; i++) loaded.tick();
        require(helper, loaded.isAlive(), "Projectile was released early");
        loaded.tick();
        var arrows = level.getEntitiesOfClass(net.minecraft.world.entity.projectile.SpectralArrow.class, new AABB(pos));
        require(helper, loaded.isRemoved() && arrows.size() == 1 && arrows.get(0).getDeltaMovement().y < 0, "Invalid projectile release");
        arrows.get(0).discard();
        helper.succeed();
    }

    private static void tick(ServerLevel level, TrialCage cage) {
        TrialCage.serverTick(level, cage.getBlockPos(), cage.getBlockState(), cage);
    }

    private static void stage(ServerLevel level, TrialCage cage, Phase phase, boolean cursed) {
        level.setBlockAndUpdate(cage.getBlockPos(), TrialContent.BLOCK.get().defaultBlockState()
                .setValue(PHASE, phase).setValue(OMINOUS, cursed));
    }

    @GameTest(template = "migration_empty", timeoutTicks = 200)
    public static void trialLifecycle(GameTestHelper helper) {
        var level = helper.getLevel();
        // 远离模板地板与相邻测试的障碍物，并在同一区块内选择当前刻正好检测玩家的高度。
        var origin = helper.absolutePos(new BlockPos(3, 3, 3)).atY(level.getMaxBuildHeight() - 48);
        var pos = origin.above(Math.floorMod(-origin.asLong() - level.getGameTime(), 20));
        level.setBlockAndUpdate(pos, TrialContent.BLOCK.get().defaultBlockState());
        var cage = (TrialCage)level.getBlockEntity(pos);
        var a = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "TrialOne"));
        var b = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "TrialTwo"));
        a.setPos(pos.getX() + 2.5, pos.getY(), pos.getZ() + .5);
        b.setPos(pos.getX() + 2.5, pos.getY(), pos.getZ() + 1.5);
        try {
            var tag = TagParser.parseTag("{normal_config:{total_mobs:2,simultaneous_mobs:1,simultaneous_mobs_added_per_player:0.5f,total_mobs_added_per_player:1,ticks_between_spawn:40,spawn_potentials:[{weight:1,data:{entity:{id:\"thermal_shock_reforged:icidrone\"}}}],loot_tables_to_eject:[{weight:1,data:\"thermal_shock_reforged:chests/frost_drill/trial_reward\"}]},ominous_config:{total_mobs:4,ticks_between_spawn:60},target_cooldown_length:24000}");
            cage.load(tag);
            tick(level, cage);
            require(helper, cage.getBlockState().getValue(PHASE) == Phase.WAITING_FOR_PLAYERS, "No waiting state");
            level.addNewPlayer(a);
            level.addNewPlayer(b);
            tick(level, cage);
            var saved = cage.saveWithoutMetadata();
            require(helper, cage.getBlockState().getValue(PHASE) == Phase.ACTIVE
                    && saved.getList("registered_players", 11).size() == 2, "Two players must activate the same trial: " + saved);
            require(helper, saved.getLong("next_mob_spawns_at") == level.getGameTime() + 40, "Missing initial delay");
            var normal = TrialRules.read(tag.getCompound("normal_config"));
            require(helper, normal.target(2) == 3 && normal.capacity(2) == 1 && normal.capacity(3) == 2, "Incorrect multiplayer scaling");
            saved.putLong("next_mob_spawns_at", 0);
            cage.load(saved);
            for (int i = 0; i < 48 && cage.saveWithoutMetadata().getInt("total_mobs_spawned") == 0; i++) tick(level, cage);
            var active = cage.saveWithoutMetadata();
            require(helper, active.getInt("total_mobs_spawned") == 1 && active.getList("current_mobs", 11).size() == 1, "First wave failed: " + active);
            var mob = level.getEntity(NbtUtils.loadUUID(active.getList("current_mobs", 11).get(0)));
            active.putLong("next_mob_spawns_at", 0);
            cage.load(active);
            tick(level, cage);
            require(helper, cage.saveWithoutMetadata().getInt("total_mobs_spawned") == 1, "Simultaneous mob cap ignored");
            a.addEffect(new MobEffectInstance(MobEffects.BAD_OMEN, 1200, 1));
            tick(level, cage);
            require(helper, cage.getBlockState().getValue(OMINOUS) && mob.isRemoved() && !a.hasEffect(MobEffects.BAD_OMEN)
                    && a.getEffect(TrialContent.OMEN.get()).getDuration() == 36000, "Ominous conversion failed");
            var cursed = cage.saveWithoutMetadata();
            require(helper, cursed.getLong("next_mob_spawns_at") == level.getGameTime() + 60
                    && cursed.getInt("total_mobs_spawned") == 0, "Ominous wave timer or reset incorrect");
            cursed.putInt("total_mobs_spawned", 4);
            cage.load(cursed);
            tick(level, cage);
            require(helper, cage.getBlockState().getValue(PHASE) == Phase.ACTIVE, "Additional player's wave was skipped");
            cursed.putInt("total_mobs_spawned", 5);
            cage.load(cursed);
            tick(level, cage);
            require(helper, cage.getBlockState().getValue(PHASE) == Phase.WAITING_FOR_REWARD_EJECTION, "No victory delay");
            var victory = cage.saveWithoutMetadata();
            require(helper, victory.getLong("cooldown_ends_at") == level.getGameTime() + 24000, "Incorrect cooldown");
            victory.putLong("cooldown_ends_at", level.getGameTime() + 23960);
            cage.load(victory);
            tick(level, cage);
            require(helper, cage.getBlockState().getValue(PHASE) == Phase.EJECTING_REWARD, "Shutter did not open after 40 ticks");
            var area = new AABB(pos).inflate(2);
            int initial = level.getEntitiesOfClass(ItemEntity.class, area).size();
            for (int i = 0; i < 3; i++) {
                var rewards = cage.saveWithoutMetadata();
                rewards.putLong("cooldown_ends_at", level.getGameTime() + 24000 - 60 - i * 30);
                cage.load(rewards);
                tick(level, cage);
                require(helper, cage.saveWithoutMetadata().getList("registered_players", 11).size() == Math.max(0, 1 - i), "Duplicate reward after reload");
                int count = level.getEntitiesOfClass(ItemEntity.class, area).size();
                require(helper, i < 2 ? count > initial : count == initial, "Wrong number of ejections");
                initial = count;
            }
            require(helper, cage.getBlockState().getValue(PHASE) == Phase.COOLDOWN, "Did not close after rewards");
            tick(level, cage);
            require(helper, cage.getBlockState().getValue(PHASE) == Phase.COOLDOWN, "Ominous cooldown was bypassed");
            var cooling = cage.saveWithoutMetadata();
            cooling.putLong("cooldown_ends_at", level.getGameTime());
            cage.load(cooling);
            tick(level, cage);
            require(helper, !cage.getBlockState().getValue(OMINOUS) && cage.getBlockState().getValue(PHASE) == Phase.WAITING_FOR_PLAYERS, "Cage did not reset");
            stage(level, cage, Phase.COOLDOWN, false);
            tick(level, cage);
            require(helper, cage.getBlockState().getValue(OMINOUS) && cage.getBlockState().getValue(PHASE) == Phase.ACTIVE, "Normal cooldown should accept trial omen");
            ThermalShockReforged.LOGGER.info("Trial lifecycle verified: participants=2, rewards=2, cooldown=24000, trialOmen=36000");
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException error) {
            helper.fail(error.getMessage());
        } finally {
            level.removePlayerImmediately(a, Entity.RemovalReason.DISCARDED);
            level.removePlayerImmediately(b, Entity.RemovalReason.DISCARDED);
            level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        }
        helper.succeed();
    }
}
