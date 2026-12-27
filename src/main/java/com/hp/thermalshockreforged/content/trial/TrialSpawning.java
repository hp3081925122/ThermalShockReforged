package com.hp.thermalshockreforged.content.trial;

import com.hp.thermalshockreforged.backport.SpawnHooks;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.SpawnData;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

final class TrialSpawning {
    private TrialSpawning() {}

    static boolean visible(ServerLevel server, BlockPos cage, Vec3 origin) {
        var hit = server.clip(new ClipContext(origin, Vec3.atCenterOf(cage), ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, null));
        return hit.getType() == HitResult.Type.MISS || cage.equals(hit.getBlockPos());
    }

    static Entity spawn(ServerLevel server, BlockPos cage, int radius, CompoundTag wave, boolean ominous) {
        var tag = wave.getCompound("entity");
        var type = EntityType.by(tag).orElse(null);
        if (type == null) return null;
        var random = server.random;
        var fixed = tag.getList("Pos", Tag.TAG_DOUBLE);
        double x = fixed.size() > 0 ? fixed.getDouble(0) : cage.getX() + .5 + (random.nextDouble() - random.nextDouble()) * radius;
        double y = fixed.size() > 1 ? fixed.getDouble(1) : cage.getY() + random.nextInt(3) - 1;
        double z = fixed.size() > 2 ? fixed.getDouble(2) : cage.getZ() + .5 + (random.nextDouble() - random.nextDouble()) * radius;
        var pos = new BlockPos(x, y, z);
        if (!server.hasChunkAt(pos) || !server.noCollision(type.getAABB(x, y, z)) || !visible(server, cage, new Vec3(x, y, z))) return null;
        if (!SpawnHooks.checkTrialPlacement(type, server, pos)) return null;
        if (wave.contains("custom_spawn_rules")) {
            var light = SpawnData.CustomSpawnRules.CODEC.parse(NbtOps.INSTANCE, wave.get("custom_spawn_rules")).result().orElse(null);
            if (light == null || !light.blockLightLimit().isValueInRange(server.getBrightness(LightLayer.BLOCK, pos))
                    || !light.skyLightLimit().isValueInRange(server.getBrightness(LightLayer.SKY, pos))) return null;
        }
        Entity entity = EntityType.loadEntityRecursive(tag, server, e -> {
            e.moveTo(x, y, z, random.nextFloat() * 360, 0);
            return e;
        });
        if (entity == null) return null;
        if (entity instanceof Mob mob) {
            if (!mob.checkSpawnObstruction(server)) return null;
            if (net.minecraftforge.event.ForgeEventFactory.canEntitySpawn(mob, server, (float)x, (float)y, (float)z, null,
                    MobSpawnType.SPAWNER) == net.minecraftforge.eventbus.api.Event.Result.DENY) return null;
            if (tag.size() == 1) SpawnHooks.initialize(mob, server, server.getCurrentDifficultyAt(pos), MobSpawnType.SPAWNER, null);
            if (mob.isRemoved()) return null;
            mob.setPersistenceRequired();
            if (wave.contains("equipment")) equip(server, mob, wave.getCompound("equipment"));
        }
        if (!server.tryAddFreshEntityWithPassengers(entity)) return null;
        var fire = ominous ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.FLAME;
        server.sendParticles(fire, cage.getX() + .5, cage.getY() + .5, cage.getZ() + .5, 20, .4, .4, .4, .025);
        server.sendParticles(fire, x, y + .5, z, 20, .4, .4, .4, .025);
        server.playSound(null, cage, SoundEvents.BLAZE_SHOOT, SoundSource.BLOCKS, .75F, ominous ? .6F : 1.25F);
        server.gameEvent(entity, GameEvent.ENTITY_PLACE, pos);
        return entity;
    }

    private static void equip(ServerLevel server, Mob mob, CompoundTag data) {
        var table = ResourceLocation.tryParse(data.getString("loot_table"));
        if (table == null) return;
        for (var stack : loot(server, table, 0)) {
            var slot = LivingEntity.getEquipmentSlotForItem(stack);
            mob.setItemSlot(slot, stack);
            String key = "slot_drop_chances";
            if (data.contains(key, Tag.TAG_ANY_NUMERIC)) mob.setDropChance(slot, data.getFloat(key));
            else if (data.getCompound(key).contains(slot.getName()))
                mob.setDropChance(slot, data.getCompound(key).getFloat(slot.getName()));
        }
    }

    static List<ItemStack> loot(ServerLevel server, ResourceLocation table, long seed) {
        if (TrialRules.EMPTY.equals(table)) return List.of();
        var context = new LootContext.Builder(server).withOptionalRandomSeed(seed).create(LootContextParamSets.EMPTY);
        return server.getServer().getLootTables().get(table).getRandomItems(context);
    }

    static final class Drops {
        private final SimpleWeightedRandomList<ItemStack> items;

        Drops(ServerLevel server, BlockPos pos, ResourceLocation table) {
            // 同一个区域的试炼使用同一组投掷物，数量用于抽取权重。
            var area = new BlockPos(Math.floorDiv(pos.getX(), 30), Math.floorDiv(pos.getY(), 20), Math.floorDiv(pos.getZ(), 30));
            var pool = SimpleWeightedRandomList.<ItemStack>builder();
            for (var stack : loot(server, table, server.getSeed() + area.asLong())) {
                if (stack.isEmpty()) continue;
                var one = stack.copy();
                one.setCount(1);
                pool.add(one, stack.getCount());
            }
            items = pool.build();
        }

        boolean release(ServerLevel server, BlockPos pos, Set<UUID> players, Set<UUID> mobs, int range) {
            if (items.isEmpty()) return false;
            var center = Vec3.atCenterOf(pos);
            var random = server.random;
            var eligible = players.stream().map(server::getPlayerByUUID)
                    .filter(p -> p != null && p.isAlive() && !p.isSpectator() && !p.isCreative() && p.distanceToSqr(center) <= (double)range * range).toList();
            if (eligible.isEmpty()) return false;
            List<? extends Entity> targets = random.nextBoolean() ? eligible : mobs.stream().map(server::getEntity)
                    .filter(e -> e != null && e.isAlive() && e.distanceToSqr(center) <= (double)range * range).toList();
            if (targets.isEmpty()) return false;
            var target = targets.get(random.nextInt(targets.size()));
            var from = target.position();
            var hit = server.clip(new ClipContext(from, from.add(0, target.getBbHeight() + 2 + random.nextInt(4), 0),
                    ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, null));
            var above = hit.getBlockPos().below();
            if (!server.getBlockState(above).getCollisionShape(server, above).isEmpty()) return false;
            var drop = TrialContent.DROP.get().create(server);
            if (drop == null) return false;
            drop.prepare(items.getRandomValue(random).orElseThrow().copy());
            drop.setPos(Vec3.atCenterOf(above));
            if (!server.addFreshEntity(drop)) return false;
            server.playSound(null, above, SoundEvents.ENDER_EYE_LAUNCH, SoundSource.BLOCKS, 1, .8F + random.nextFloat() * .4F);
            return true;
        }
    }
}
