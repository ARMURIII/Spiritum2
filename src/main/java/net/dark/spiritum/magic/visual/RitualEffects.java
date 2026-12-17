package net.dark.spiritum.magic.visual;

import net.dark.spiritum.Spiritum;
import net.dark.spiritum.entity.OwnedDemonEntity;
import net.dark.spiritum.magic.ritual.fixed.Dominion;
import net.dark.spiritum.magic.ritual.fixed.Vigilance;
import net.dark.spiritum.magic.ritual.fixed.Warding;
import net.dark.spiritum.magic.ritual.rites.Ritual;
import net.dark.spiritum.registry.SpiritumEntities;
import net.dark.spiritum.registry.SpiritumParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.clock.ClockTimeMarkers;
import net.minecraft.world.clock.WorldClock;
import net.minecraft.world.clock.WorldClocks;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.timeline.Timeline;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.logging.log4j.util.TriConsumer;

import java.util.*;

@SuppressWarnings("DataFlowIssue")
public final class RitualEffects {
    @SuppressWarnings("unused")
    public static void trigger(ServerLevel world, BlockPos pos, Ritual rite) {
        trigger(world, pos, rite.id(), Set.of());
    }

    public static Map<Identifier, TriConsumer<ServerLevel,BlockPos,Set<UUID>>> ID2EFFECT_MAP = new HashMap<>();
    public static Map<Identifier, Pair<Integer,TriConsumer<ServerLevel,BlockPos,Set<UUID>>>> ID2SUSTAIN_MAP = new HashMap<>();

    static {
        ID2EFFECT_MAP.put(Spiritum.id("rain"),(world, pos, players)->
            world.getServer().getLevel(Level.OVERWORLD).getServer().setWeatherParameters(0, 12000, true, false));
        ID2EFFECT_MAP.put(Spiritum.id("clear_skies"),(world,pos,players)->
            world.getServer().getLevel(Level.OVERWORLD).getServer().setWeatherParameters(12000, 0, false, false));
        ID2EFFECT_MAP.put(Spiritum.id("thunder"),(world,pos,players)->
            world.getServer().getLevel(Level.OVERWORLD).getServer().setWeatherParameters(0, 12000, true, true));

        ID2EFFECT_MAP.put(Spiritum.id("daytime"),(world,pos,players)->
            setTimeWithinCurrentDay(world.getServer().getLevel(Level.OVERWORLD), true));
        ID2EFFECT_MAP.put(Spiritum.id("nighttime"),(world,pos,players)->
            setTimeWithinCurrentDay(world.getServer().getLevel(Level.OVERWORLD), false));

        ID2EFFECT_MAP.put(Spiritum.id("zombie_summoning"),(world,pos,players)->
            EntityTypes.ZOMBIE.spawn(world, pos.above(), EntitySpawnReason.TRIGGERED));

        ID2EFFECT_MAP.put(Spiritum.id("skeleton_summoning"),(world,pos,players)->
            EntityTypes.SKELETON.spawn(world, pos.above(), EntitySpawnReason.TRIGGERED));

        ID2EFFECT_MAP.put(Spiritum.id("boat_summoning"),(world,pos,players)->
            EntityTypes.OAK_BOAT.spawn(world, pos.above(), EntitySpawnReason.TRIGGERED));

        ID2EFFECT_MAP.put(Spiritum.id("leech_binding"),(world,pos,boundPlayers)->
            summon(world, pos, SpiritumEntities.LEECH, boundPlayers));
        ID2EFFECT_MAP.put(Spiritum.id("imp_binding"),(world,pos,boundPlayers)->
            summon(world, pos, SpiritumEntities.IMP, boundPlayers));
        ID2EFFECT_MAP.put(Spiritum.id("lemure_binding"),(world,pos,boundPlayers)->
            summon(world, pos, SpiritumEntities.LEMURE, boundPlayers));
        ID2EFFECT_MAP.put(Spiritum.id("calling"),(world,pos,boundPlayers)-> {
            if (!boundPlayers.isEmpty()) {
                var player =
                    world.getServer()
                        .getPlayerList()
                        .getPlayer(boundPlayers.iterator().next());
                if (player != null) {
                    player.teleportTo(
                        world,
                        pos.above().getX(),
                        pos.getY() + 1.05,
                        pos.above().getZ(),
                        Set.of(),
                        player.getYRot(),
                        player.getXRot(),
                        true);

                }
            }
        });
        ID2SUSTAIN_MAP.put(Spiritum.id("warding"),Pair.of(1, Warding::add));
        ID2SUSTAIN_MAP.put(Spiritum.id("vigilance"),Pair.of(1, Vigilance::add));
        ID2SUSTAIN_MAP.put(Spiritum.id("dominion"),Pair.of(1, Dominion::add));
        ID2SUSTAIN_MAP.put(Spiritum.id("libido"),Pair.of(1200, RitualEffects::breed));
        ID2SUSTAIN_MAP.put(Spiritum.id("abundance"),Pair.of(1, RitualEffects::grow));
        ID2SUSTAIN_MAP.put(Spiritum.id("withering"),Pair.of(20, RitualEffects::wither));
    }

    public static void trigger(
            ServerLevel world, BlockPos pos, Identifier id, Set<UUID> boundPlayers) {
        ID2EFFECT_MAP.getOrDefault(id,(a,b,c)->{}).accept(world,pos,boundPlayers);
        world.sendParticles(
                SpiritumParticles.BIG_HEXFLAME,
                pos.getX() + .5,
                pos.getY() + 1.5,
                pos.getZ() + .5,
                45,
                .4,
                .4,
                .4,
                .03);
        world.playSound(
                null, pos, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 1, .75f);
    }

    @SuppressWarnings("unused")
    public static void sustain(ServerLevel world, BlockPos pos, Ritual rite, int elapsed) {
        sustain(world, pos, rite.id(), elapsed, Set.of());
    }

    public static void sustain(
            ServerLevel world,
            BlockPos pos,
            Identifier id,
            int elapsed,
            Set<UUID> boundPlayers) {
        var entry = ID2SUSTAIN_MAP.getOrDefault(id,Pair.of(0,(a,b,c)->{}));
        if (entry.getKey() == 0) return;
        if (entry.getKey() == 1 || elapsed % entry.getKey() == 0) entry.getValue().accept(world,pos,boundPlayers);
    }

    public static <T extends OwnedDemonEntity> void summon(
            ServerLevel world, BlockPos pos, EntityType<T> type, Set<UUID> players) {
        if (players.size() != 1)
            throw new IllegalArgumentException("Demon binding needs exactly one summoner");
        T demon = type.create(world, EntitySpawnReason.TRIGGERED);
        if (demon != null) {
            demon.setOwnerUuid(players.iterator().next());
            demon.snapTo(
                    pos.getX() + .5, pos.getY() + 1.1, pos.getZ() + .5, 0, 0);
            world.addFreshEntity(demon);
        }
    }

    public static void wither(ServerLevel world, BlockPos pos, Set<UUID> protectedPlayers) {
        Vec3 center = Vec3.atCenterOf(pos);
        for (LivingEntity entity :
                world.getEntitiesOfClass(
                        LivingEntity.class,
                        new AABB(pos).inflate(50),
                        e -> e.isAlive() && e.distanceToSqr(center) <= 2500)) {
            if (entity instanceof Player && protectedPlayers.contains(entity.getUUID()))
                continue;
            entity.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 0));
        }
    }

    public static void breed(ServerLevel world, BlockPos pos, Set<UUID> ignored) {
        List<Animal> animals =
                new ArrayList<>(
                        world.getEntitiesOfClass(
                                Animal.class,
                                new AABB(pos).inflate(15),
                                a ->
                                        a.isAlive()
                                                && a.getAge() == 0
                                                && a.distanceToSqr(Vec3.atCenterOf(pos))
                                                        <= 225));
        Collections.shuffle(animals, new Random(world.getRandom().nextLong()));
        for (int i = 0; i < animals.size(); i++)
            for (int j = i + 1; j < animals.size(); j++) {
                Animal first = animals.get(i), second = animals.get(j);
                if (first.getType() != second.getType()) continue;
                first.setInLove(null);
                second.setInLove(null);
                if (first.canMate(second)) {
                    first.spawnChildFromBreeding(world, second);
                    return;
                }
                first.resetLove();
                second.resetLove();
            }
    }

    public static void grow(ServerLevel world, BlockPos pos, Set<UUID> ignored) {
        // Vanilla random ticks sample each block randomTickSpeed / 4096 times per tick.
        // Add two independent passes for exactly 3x expected crop ticks (respecting the gamerule).
        int speed = world.getGameRules().get(GameRules.RANDOM_TICK_SPEED);
        if (speed <= 0) return;
        for (BlockPos cropPos : BlockPos.betweenClosed(pos.offset(-4, -4, -4), pos.offset(4, 4, 4))) {
            if (cropPos.distSqr(pos) > 16 || !world.hasChunkAt(cropPos)) continue;
            for (int pass = 0; pass < 2; pass++) {
                int ticks =
                        speed / 4096
                                + (world.getRandom().nextDouble() < (speed % 4096) / 4096.0 ? 1 : 0);
                for (int tick = 0; tick < ticks; tick++) {
                    BlockState crop = world.getBlockState(cropPos);
                    if (crop.getBlock() instanceof CropBlock
                            || crop.getBlock() instanceof StemBlock
                            || crop.getBlock() instanceof CocoaBlock
                            || crop.getBlock() instanceof SweetBerryBushBlock
                            || crop.getBlock() instanceof NetherWartBlock)
                        crop.randomTick(world, cropPos, world.getRandom());
                }
            }
        }
    }

    public static void sigil(ServerLevel world, BlockPos pos, Identifier id, int elapsed) {
        var type = SpiritumParticles.sigil(id.getPath());
        if (type != null)
            world.sendParticles(
                    type, pos.getX() + .5, pos.getY() + 2.6, pos.getZ() + .5, 1, 0, 0, 0, 0);
        double angle = elapsed * .12;
        world.sendParticles(
                isHighRitual(id.getPath()) ? SpiritumParticles.BIG_HEXFLAME : SpiritumParticles.HEXFLAME,
                pos.getX() + .5 + Math.cos(angle) * .7,
                pos.getY() + 1.75,
                pos.getZ() + .5 + Math.sin(angle) * .7,
                3,
                .025,
                .025,
                .025,
                .01);
        enchant(world, Vec3.atLowerCornerOf(pos.above()));
    }

    public static void enchant(ServerLevel world, Vec3 pos) {
        world.sendParticles(
                ParticleTypes.ENCHANT,
                pos.x(),
                pos.y() + .75,
                pos.z(),
                4,
                .35,
                .25,
                .35,
                .05);
    }

    public static boolean isHighRitual(String id) {
        return id.endsWith("_binding") || id.equals("calling") || id.equals("withering") || id.equals("dominion") || id.equals("vigilance");
    }

    public static void setTimeWithinCurrentDay(ServerLevel world, boolean bl) {
        Holder.Reference<WorldClock> overworldClock =  world.holderLookup(Registries.WORLD_CLOCK).getOrThrow(WorldClocks.OVERWORLD);

        if (bl)
            world.clockManager().moveToTimeMarker(overworldClock, ClockTimeMarkers.DAY);
        else
            world.clockManager().moveToTimeMarker(overworldClock, ClockTimeMarkers.NIGHT);

//        long current = world.getTimeOfDay();
//        world.setTimeOfDay(current - Math.floorMod(current, 24000L) + time);
    }

    private RitualEffects() {}
}
