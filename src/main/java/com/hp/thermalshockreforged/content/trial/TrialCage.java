package com.hp.thermalshockreforged.content.trial;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.trial.TrialCageBlock.Phase;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.*;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import static com.hp.thermalshockreforged.content.trial.TrialCageBlock.*;

public final class TrialCage extends BlockEntity {
    private CompoundTag normalTag = new CompoundTag();
    private CompoundTag ominousTag = new CompoundTag();
    private TrialRules normal = TrialRules.read(normalTag);
    private TrialRules ominous = normal;
    private int playerRange = 14;
    private int cooldownLength = 36000;
    private final Set<UUID> players = new LinkedHashSet<>();
    private final Set<UUID> currentMobs = new LinkedHashSet<>();
    private int spawned;
    private long nextSpawn;
    private long cooldownEnd;
    private long nextDrop;
    private ResourceLocation reward;
    private CompoundTag upcoming;
    private TrialSpawning.Drops drops;
    private Entity preview;
    private double previousSpin;
    private double spin;

    public TrialCage(BlockPos pos, BlockState state) {
        super(TrialContent.TILE.get(), pos, state);
    }

    private boolean isOminous() { return getBlockState().getValue(OMINOUS); }
    private TrialRules rules() { return isOminous() ? ominous : normal; }

    void setMob(EntityType<?> type) {
        var entity = new CompoundTag();
        entity.putString("id", EntityType.getKey(type).toString());
        if (upcoming == null) upcoming = new CompoundTag();
        upcoming.put("entity", entity);
        sync();
    }

    private void sync() {
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2);
    }

    private void transition(ServerLevel server, Phase phase, boolean cursed) {
        BlockState state = getBlockState();
        BlockState target = state.setValue(PHASE, phase).setValue(OMINOUS, cursed);
        if (target == state) return;
        ThermalShockReforged.LOGGER.debug("Trial {}: {} -> {}, ominous={}, players={}, spawned={}, alive={}",
                worldPosition, state.getValue(PHASE), phase, cursed, players.size(), spawned, currentMobs.size());
        server.setBlockAndUpdate(worldPosition, target);
        setChanged();
    }

    private void reset() {
        players.clear();
        currentMobs.clear();
        spawned = 0;
        nextSpawn = cooldownEnd = nextDrop = 0;
        reward = null;
        drops = null;
        if (!rules().waves().isEmpty()) upcoming = null;
        sync();
    }

    private boolean selectMob(ServerLevel server) {
        if (upcoming == null) {
            upcoming = rules().waves().getRandomValue(server.random).map(CompoundTag::copy).orElse(null);
            if (upcoming != null) sync();
        }
        return upcoming != null && EntityType.by(upcoming.getCompound("entity")).isPresent();
    }

    static void serverTick(Level level, BlockPos pos, BlockState state, TrialCage cage) {
        if (level instanceof ServerLevel server) cage.advance(server, state.getValue(PHASE));
    }

    private void advance(ServerLevel server, Phase phase) {
        long now = server.getGameTime();
        boolean cursed = isOminous();
        switch (phase) {
            case INACTIVE -> {
                if (selectMob(server)) transition(server, Phase.WAITING_FOR_PLAYERS, cursed);
            }
            case WAITING_FOR_PLAYERS, ACTIVE -> {
                if (!canFight(server)) {
                    if (phase == Phase.ACTIVE) {
                        reset();
                        transition(server, Phase.WAITING_FOR_PLAYERS, cursed);
                    }
                    return;
                }
                if (!selectMob(server)) {
                    transition(server, Phase.INACTIVE, cursed);
                    return;
                }
                if (phase == Phase.WAITING_FOR_PLAYERS) {
                    detect(server, false);
                    if (!players.isEmpty()) transition(server, Phase.ACTIVE, isOminous());
                } else fight(server, now);
            }
            case WAITING_FOR_REWARD_EJECTION -> {
                if (now >= cooldownEnd - cooldownLength + 40) {
                    server.playSound(null, worldPosition, SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.BLOCKS, 1, 1);
                    transition(server, Phase.EJECTING_REWARD, cursed);
                }
            }
            case EJECTING_REWARD -> {
                if ((now - cooldownEnd + cooldownLength) % 30 != 0) return;
                if (!players.isEmpty()) eject(server);
                else {
                    reward = null;
                    server.playSound(null, worldPosition, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 1, 1);
                    transition(server, Phase.COOLDOWN, cursed);
                }
            }
            case COOLDOWN -> {
                // 普通试炼冷却期间仍能被试炼之兆唤醒一次。
                if (!cursed && canFight(server)) detect(server, true);
                if (!players.isEmpty()) transition(server, Phase.ACTIVE, isOminous());
                else if (now >= cooldownEnd) {
                    reset();
                    transition(server, Phase.WAITING_FOR_PLAYERS, false);
                    selectMob(server);
                }
            }
        }
    }

    private static boolean canFight(ServerLevel server) {
        return server.getDifficulty() != Difficulty.PEACEFUL && server.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING);
    }

    private void detect(ServerLevel server, boolean cooling) {
        long now = server.getGameTime();
        if ((worldPosition.asLong() + now) % 20 != 0) return;
        var nearby = server.getPlayers(p -> p.isAlive() && !p.isCreative() && !p.isSpectator()
                && p.blockPosition().closerThan(worldPosition, playerRange));
        if (nearby.isEmpty()) return;
        var visible = nearby.stream().filter(p -> TrialSpawning.visible(server, worldPosition, p.getEyePosition())).toList();
        Player bearer = null;
        if (!isOminous()) {
            for (var player : visible) {
                if (player.hasEffect(TrialContent.OMEN.get())) {
                    bearer = player;
                    break;
                }
                if (player.hasEffect(MobEffects.BAD_OMEN)) bearer = player;
            }
        }
        if (cooling && bearer == null) return;
        if (bearer != null) convert(server, bearer);
        boolean changed = false;
        for (var player : players.isEmpty() ? visible : nearby) changed |= players.add(player.getUUID());
        if (!changed) return;
        nextSpawn = Math.max(now + 40, nextSpawn);
        if (bearer == null) {
            server.playSound(null, worldPosition, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, .8F, isOminous() ? .6F : 1.2F);
            server.sendParticles(isOminous() ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.ELECTRIC_SPARK,
                    worldPosition.getX() + .5, worldPosition.getY() + .5, worldPosition.getZ() + .5,
                    30 + 5 * Math.min(10, players.size()), .45, .25, .45, .05);
        }
        sync();
    }

    private void convert(ServerLevel server, Player bearer) {
        var bad = bearer.getEffect(MobEffects.BAD_OMEN);
        if (bad != null && !bearer.hasEffect(TrialContent.OMEN.get())) {
            bearer.removeEffect(MobEffects.BAD_OMEN);
            bearer.addEffect(new MobEffectInstance(TrialContent.OMEN.get(), 18000 * (1 + bad.getAmplifier()), 0));
        }
        server.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, bearer.getX(), bearer.getEyeY(), bearer.getZ(), 30, .4, .35, .4, .06);
        server.playSound(null, worldPosition, SoundEvents.SCULK_SHRIEKER_SHRIEK, SoundSource.BLOCKS, .9F, 1.2F);
        for (UUID id : currentMobs) {
            var mob = server.getEntity(id);
            if (mob != null) {
                server.sendParticles(ParticleTypes.POOF, mob.getX(), mob.getY(), mob.getZ(), 15, .25, .3, .25, .05);
                mob.discard();
            }
        }
        currentMobs.clear();
        spawned = 0;
        cooldownEnd = 0;
        nextDrop = server.getGameTime() + 160;
        nextSpawn = server.getGameTime() + ominous.interval();
        if (!ominous.waves().isEmpty()) upcoming = null;
        transition(server, getBlockState().getValue(PHASE), true);
        selectMob(server);
        sync();
    }

    private void fight(ServerLevel server, long now) {
        if (currentMobs.removeIf(id -> {
            var mob = server.getEntity(id);
            return mob == null || !mob.isAlive() || mob.getLevel() != server || mob.blockPosition().distSqr(worldPosition) > 47 * 47;
        })) {
            nextSpawn = now + rules().interval();
            sync();
        }
        detect(server, false);
        TrialRules config = rules();
        if (isOminous() && now >= nextDrop && !TrialRules.EMPTY.equals(config.drops())) {
            if (drops == null) drops = new TrialSpawning.Drops(server, worldPosition, config.drops());
            if (drops.release(server, worldPosition, players, currentMobs, playerRange)) {
                nextDrop = now + 160;
                setChanged();
            }
        }
        if (spawned >= config.target(players.size())) {
            if (currentMobs.isEmpty()) {
                cooldownEnd = now + cooldownLength;
                spawned = 0;
                nextSpawn = 0;
                transition(server, Phase.WAITING_FOR_REWARD_EJECTION, isOminous());
            }
            return;
        }
        if (now < nextSpawn || currentMobs.size() >= config.capacity(players.size()) || upcoming == null) return;
        Entity mob = TrialSpawning.spawn(server, worldPosition, config.radius(), upcoming, isOminous());
        if (mob == null) return;
        currentMobs.add(mob.getUUID());
        spawned++;
        nextSpawn = now + config.interval();
        upcoming = config.waves().getRandomValue(server.random).map(CompoundTag::copy).orElse(upcoming);
        sync();
    }

    private void eject(ServerLevel server) {
        if (reward == null) reward = rules().rewards().getRandomValue(server.random).orElse(TrialRules.EMPTY);
        var out = Vec3.atBottomCenterOf(worldPosition).add(0, 1.2, 0);
        var items = TrialSpawning.loot(server, reward, 0);
        for (var stack : items) DefaultDispenseItemBehavior.spawnItem(server, stack, 2, Direction.UP, out);
        if (!items.isEmpty()) {
            server.playSound(null, worldPosition, SoundEvents.DISPENSER_LAUNCH, SoundSource.BLOCKS, 1, 1);
            server.sendParticles(ParticleTypes.POOF, out.x, out.y, out.z, 16, .2, .1, .2, .04);
        }
        ThermalShockReforged.LOGGER.debug("Trial {} ejected {} stacks from {} for {}",
                worldPosition, items.size(), reward, players.iterator().next());
        players.remove(players.iterator().next());
        setChanged();
    }

    @Override public void load(CompoundTag data) {
        super.load(data);
        if (data.contains("normal_config") || data.contains("ominous_config") || data.contains("mob_kind")) {
            normalTag = data.getCompound("normal_config").copy();
            ominousTag = data.getCompound("ominous_config").copy();
            normal = TrialRules.read(normalTag);
            ominous = TrialRules.read(normalTag.copy().merge(ominousTag));
        }
        playerRange = data.contains("required_player_range") ? data.getInt("required_player_range") : 14;
        cooldownLength = data.contains("target_cooldown_length") ? data.getInt("target_cooldown_length") : 36000;
        loadIds(players, data.getList("registered_players", Tag.TAG_INT_ARRAY));
        loadIds(currentMobs, data.getList("current_mobs", Tag.TAG_INT_ARRAY));
        cooldownEnd = data.getLong("cooldown_ends_at");
        nextDrop = data.contains("next_item_spawns_at") ? data.getLong("next_item_spawns_at") : cooldownEnd;
        spawned = data.getInt("total_mobs_spawned");
        reward = data.contains("ejecting_loot_table") ? ResourceLocation.tryParse(data.getString("ejecting_loot_table")) : null;
        drops = null;
        nextSpawn = data.getLong("next_mob_spawns_at");
        var next = data.contains("spawn_data") ? data.getCompound("spawn_data").copy() : null;
        if (next == null && data.contains("mob_kind")) {
            var entity = new CompoundTag();
            entity.putString("id", data.getString("mob_kind"));
            next = new CompoundTag();
            next.put("entity", entity);
        }
        if (!java.util.Objects.equals(upcoming, next)) preview = null;
        upcoming = next;
    }

    private static void loadIds(Set<UUID> ids, ListTag list) {
        ids.clear();
        for (var tag : list) if (((IntArrayTag)tag).size() == 4) ids.add(NbtUtils.loadUUID(tag));
    }

    private static ListTag saveIds(Set<UUID> ids) {
        var list = new ListTag();
        for (UUID id : ids) list.add(NbtUtils.createUUID(id));
        return list;
    }

    @Override protected void saveAdditional(CompoundTag data) {
        super.saveAdditional(data);
        data.put("normal_config", normalTag.copy());
        data.put("ominous_config", ominousTag.copy());
        data.putInt("required_player_range", playerRange);
        data.putInt("target_cooldown_length", cooldownLength);
        data.put("registered_players", saveIds(players));
        data.put("current_mobs", saveIds(currentMobs));
        data.putInt("total_mobs_spawned", spawned);
        data.putLong("cooldown_ends_at", cooldownEnd);
        data.putLong("next_item_spawns_at", nextDrop);
        if (reward != null) data.putString("ejecting_loot_table", reward.toString());
        data.merge(getUpdateTag());
    }

    @Override public boolean onlyOpCanSetNbt() { return true; }

    @Override public CompoundTag getUpdateTag() {
        var tag = new CompoundTag();
        tag.putLong("next_mob_spawns_at", nextSpawn);
        if (upcoming != null) tag.put("spawn_data", upcoming.copy());
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    public Entity displayMob() {
        if (getBlockState().getValue(PHASE).spin == 0 || upcoming == null || level == null) return null;
        if (preview == null) preview = EntityType.loadEntityRecursive(upcoming.getCompound("entity"), level, Function.identity());
        return preview;
    }

    public double angle(float partialTick) {
        return Mth.lerp((double)partialTick, previousSpin, spin);
    }

    static void clientTick(Level world, BlockPos pos, BlockState state, TrialCage cage) {
        Phase phase = state.getValue(PHASE);
        if (phase == Phase.INACTIVE) return;
        boolean cursed = state.getValue(OMINOUS);
        var random = world.random;
        double x = pos.getX() + random.nextDouble(), y = pos.getY() + random.nextDouble(), z = pos.getZ() + random.nextDouble();
        if (phase == Phase.COOLDOWN) {
            if (random.nextInt(3) == 0) world.addParticle(ParticleTypes.SMOKE, x, y, z, 0, .01, 0);
            if (random.nextInt(20) == 0) {
                for (int i = random.nextInt(4) + 20; i > 0; --i)
                    world.addParticle(ParticleTypes.SMOKE, pos.getX() + random.nextDouble(), pos.getY() + 1.0,
                            pos.getZ() + random.nextDouble(), 0, random.nextDouble() * .05, 0);
            }
            return;
        }
        if (phase == Phase.ACTIVE) {
            world.addParticle(ParticleTypes.SMOKE, x, y, z, 0, 0, 0);
            world.addParticle(cursed ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.FLAME, x, y, z, 0, 0, 0);
        } else if (random.nextBoolean()) {
            world.addParticle(cursed ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.SMALL_FLAME, x, y, z, 0, 0, 0);
        }
        if (phase.spin == 0) return;
        cage.previousSpin = cage.spin;
        cage.spin += phase.spin / (200.0 + Math.max(0L, cage.nextSpawn - world.getGameTime()));
        if (random.nextFloat() < .02F) world.playLocalSound(x, y, z,
                cursed ? SoundEvents.RESPAWN_ANCHOR_AMBIENT : SoundEvents.FIRE_AMBIENT, SoundSource.BLOCKS,
                .75F + random.nextFloat() * .25F, .5F + random.nextFloat(), false);
    }
}
