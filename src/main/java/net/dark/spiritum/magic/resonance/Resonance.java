package net.dark.spiritum.magic.resonance;

import net.dark.spiritum.entity.SingingRodEntity;
import net.dark.spiritum.registry.SpiritumContent;
import net.dark.spiritum.registry.SpiritumEntities;
import net.dark.spiritum.registry.SpiritumParticles;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.*;

public final class Resonance {
    private static final Map<World, Set<Integer>> LOADED_RODS =
            Collections.synchronizedMap(new WeakHashMap<>());

    private Resonance() {}

    public static void watch(SingingRodEntity rod) {
        LOADED_RODS
                .computeIfAbsent(rod.getEntityWorld(), world -> new HashSet<>())
                .add(rod.getId());
    }

    public static boolean enabled(ItemStack stack) {
        return stack.isOf(SpiritumContent.RETROSONUS);
    }

    public static void dissolve(SingingRodEntity broken) {
        if (broken.getEntityWorld().isClient() || broken.group().isEmpty()) return;
        ((ServerWorld) broken.getEntityWorld())
                .getPersistentStateManager()
                .getOrCreate(DissolvedRodGroups.TYPE)
                .add(broken.group());
        Set<Integer> ids = LOADED_RODS.get(broken.getEntityWorld());
        if (ids == null) return;
        for (int id : new ArrayList<>(ids)) {
            var entity = broken.getEntityWorld().getEntityById(id);
            if (entity instanceof SingingRodEntity rod && rod.group().equals(broken.group()))
                rod.discard();
        }
    }

    private static List<SingingRodEntity> nearby(World world, Box area) {
        Set<Integer> ids = LOADED_RODS.get(world);
        if (ids == null || ids.isEmpty()) return List.of();
        Box bounds = area.expand(200);
        List<SingingRodEntity> result = new ArrayList<>();
        ids.removeIf(
                id -> {
                    var entity = world.getEntityById(id);
                    if (!(entity instanceof SingingRodEntity rod) || rod.isRemoved()) return true;
                    if (rod.isAlive() && bounds.intersects(rod.getBoundingBox())) result.add(rod);
                    return false;
                });
        return result;
    }

    public static ActionResult place(ItemUsageContext context) {
        var player = context.getPlayer();
        if (player == null) return ActionResult.PASS;
        if (player.getItemCooldownManager().isCoolingDown(context.getStack()))
            return ActionResult.FAIL;
        if (!(context.getWorld() instanceof ServerWorld world)) return ActionResult.SUCCESS;
        if (context.getSide() == Direction.DOWN
                || !player.canModifyBlocks()
                || !world.canEntityModifyAt(player, context.getBlockPos()))
            return ActionResult.FAIL;
        BlockPos block = context.getBlockPos();
        Vec3d hit = context.getHitPos();
        double surface =
                world
                        .getBlockState(block)
                        .getCollisionShape(world, block)
                        .getBoundingBoxes()
                        .stream()
                        .filter(
                                box ->
                                        hit.x - block.getX() >= box.minX - 2E-4
                                                && hit.x - block.getX() <= box.maxX + 1E-4
                                                && hit.z - block.getZ() >= box.minZ - 1E-4
                                                && hit.z - block.getZ() <= box.maxZ + 1E-4)
                        .mapToDouble(box -> box.maxY)
                        .max()
                        .orElse(Double.NaN);
        if (!Double.isFinite(surface)) return ActionResult.FAIL;
        Vec3d position = new Vec3d(hit.x, block.getY() + surface, hit.z);
        var rod = SpiritumEntities.SINGING_ROD.create(world, SpawnReason.TRIGGERED);
        if (rod == null) return ActionResult.FAIL;
        rod.refreshPositionAndAngles(position.x, position.y, position.z, 0, 0);
        if (!world.isSpaceEmpty(rod, rod.getBoundingBox())) return ActionResult.FAIL;
        var candidates = nearby(world, rod.getBoundingBox());
        if (candidates.stream().anyMatch(r -> r.squaredDistanceTo(position) < 1))
            return ActionResult.FAIL;
        var ownership =
                world.getServer()
                        .getOverworld()
                        .getPersistentStateManager()
                        .getOrCreate(RodOwnership.TYPE);
        var previous = ownership.get(player.getUuid());
        long now = world.getServer().getOverworld().getTime();
        if (previous != null && previous.readyAt() > now) return ActionResult.FAIL;
        List<SingingRodEntity> group = new ArrayList<>();
        for (var otherWorld : world.getServer().getWorlds()) {
            for (int entityId : new ArrayList<>(LOADED_RODS.getOrDefault(otherWorld, Set.of()))) {
                var entity = otherWorld.getEntityById(entityId);
                if (entity instanceof SingingRodEntity other
                        && other.isAlive()
                        && player.getUuid().equals(other.owner())
                        && !otherWorld
                                .getPersistentStateManager()
                                .getOrCreate(DissolvedRodGroups.TYPE)
                                .contains(other.group())) {
                    if (previous == null || previous.group().equals(other.group()))
                        group.add(other);
                }
            }
        }
        boolean dissolved = false;
        if (previous != null) {
            for (var otherWorld : world.getServer().getWorlds()) {
                if (otherWorld
                        .getPersistentStateManager()
                        .getOrCreate(DissolvedRodGroups.TYPE)
                        .contains(previous.group())) {
                    dissolved = true;
                    break;
                }
            }
        }
        boolean replace =
                dissolved
                        || previous != null && previous.complete()
                        || group.stream().anyMatch(SingingRodEntity::sealed);
        if (!replace && previous != null && group.size() < previous.count())
            return ActionResult.FAIL;
        if (!replace
                && (group.size() >= 4
                        || group.stream()
                                .anyMatch(
                                        r ->
                                                r.getEntityWorld() != world
                                                        || r.squaredDistanceTo(position) > 96 * 96
                                                        || Math.abs(r.getY() - position.y) > 4))) {
            player.sendMessage(Text.translatable("message.spiritum.resonance_shape"), true);
            return ActionResult.FAIL;
        }
        var oldRods = new ArrayList<>(group);
        if (replace) group = List.of();
        String id = group.isEmpty() ? UUID.randomUUID().toString() : group.getFirst().group();
        rod.assign(player.getUuid(), id);
        List<SingingRodEntity> completed = new ArrayList<>(group);
        completed.add(rod);
        if (completed.size() == 4 && polygon(completed).isEmpty()) {
            player.sendMessage(Text.translatable("message.spiritum.resonance_shape"), true);
            return ActionResult.FAIL;
        }
        if (!world.spawnEntity(rod)) return ActionResult.FAIL;
        if (replace) {
            if (previous != null) {
                for (var otherWorld : world.getServer().getWorlds())
                    otherWorld
                            .getPersistentStateManager()
                            .getOrCreate(DissolvedRodGroups.TYPE)
                            .add(previous.group());
            }
            oldRods.forEach(Resonance::dissolve);
        }
        watch(rod);
        ownership.put(
                player.getUuid(),
                new RodOwnership.Group(
                        id, completed.size(), completed.size() == 4 ? now + 300 : now + 30));
        if (completed.size() == 4) completed.forEach(SingingRodEntity::seal);
        player.getItemCooldownManager().set(context.getStack(), completed.size() == 4 ? 300 : 30);
        context.getStack()
                .damage(
                        1,
                        player,
                        context.getHand() == Hand.MAIN_HAND
                                ? EquipmentSlot.MAINHAND
                                : EquipmentSlot.OFFHAND);
        world.playSound(
                null,
                rod.getBlockPos(),
                net.minecraft.sound.SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME,
                net.minecraft.sound.SoundCategory.PLAYERS,
                1,
                completed.size() * .2f + .6f);
        return ActionResult.SUCCESS;
    }

    public static List<Vec3d> polygon(List<SingingRodEntity> rods) {
        if (rods.size() != 4) return List.of();
        double x = rods.stream().mapToDouble(Entity::getX).average().orElse(0);
        double z = rods.stream().mapToDouble(Entity::getZ).average().orElse(0);
        var points =
                rods.stream()
                        .map(Entity::getEntityPos)
                        .sorted(Comparator.comparingDouble(p -> Math.atan2(p.z - z, p.x - x)))
                        .toList();
        for (int i = 0; i < 4; i++)
            if (cross(points.get(i), points.get((i + 1) % 4), points.get((i + 2) % 4)) < .1)
                return List.of();
        return points;
    }

    private static double cross(Vec3d a, Vec3d b, Vec3d p) {
        return (b.x - a.x) * (p.z - a.z) - (b.z - a.z) * (p.x - a.x);
    }

    private static boolean inside(List<Vec3d> polygon, Vec3d point) {
        for (int i = 0; i < 4; i++)
            if (cross(polygon.get(i), polygon.get((i + 1) % 4), point) < -1E-4) return false;
        return true;
    }

    public static Vec3d constrain(Entity entity, Vec3d movement) {
        if (!(entity instanceof LivingEntity) && !entity.hasPassengers()
                || entity.isSpectator()
                || entity.noClip
                || movement.horizontalLengthSquared() < 1E-8) return movement;
        var groups = new HashMap<String, List<SingingRodEntity>>();
        for (var rod : nearby(entity.getEntityWorld(), entity.getBoundingBox()))
            if (rod.sealed() && !rod.group().isEmpty())
                groups.computeIfAbsent(rod.group(), id -> new ArrayList<>()).add(rod);
        for (var rods : groups.values()) {
            var polygon = polygon(rods);
            if (polygon.isEmpty()) continue;
            Vec3d start = entity.getEntityPos();
            if (!inside(polygon, start)) continue;
            movement = constrain(polygon,start,movement);
        }
        return movement;
    }

    public static Vec3d constrain(List<Vec3d> polygon, Vec3d pos, Vec3d vel) {
        double px = pos.x, pz = pos.z;
        double remX = vel.x, remZ = vel.z;
        double totalX = 0, totalZ = 0;

        double[] nxs = new double[4];
        double[] nzs = new double[4];
        int count = 0;

        for (int i = 0; i < 4; i++) {
            if (remX * remX + remZ * remZ < 1E-8*1E-8) break;

            double bestT = Double.POSITIVE_INFINITY;
            double bestNx = 0, bestNz = 0;

            for (int j = 0; j < polygon.size(); j++) {
                Vec3d a = polygon.get(j);
                Vec3d b = polygon.get((j + 1) % polygon.size());

                double[] hit = sweepAgainstEdge(px, pz, remX, remZ, a.x, a.z, b.x, b.z);
                if (hit != null && hit[0] < bestT) {
                    bestT = hit[0];
                    bestNx = hit[1];
                    bestNz = hit[2];
                }
            }

            if (bestT == Double.POSITIVE_INFINITY) {
                totalX += remX;
                totalZ += remZ;
                break;
            }

            double t = Math.max(0.0, bestT);
            double mx = remX * t, mz = remZ * t;
            px += mx; pz += mz;
            totalX += mx; totalZ += mz;
            remX -= mx; remZ -= mz;

            double dot = remX * bestNx + remZ * bestNz;
            if (dot < 0) {
                remX -= dot * bestNx;
                remZ -= dot * bestNz;
            }

            boolean cornered = false;
            for (int k = 0; k < count; k++) {
                if (remX * nxs[k] + remZ * nzs[k] < -1E-8) { cornered = true; break; }
            }
            if (cornered) break;

            nxs[count] = bestNx;
            nzs[count] = bestNz;
            count++;
        }

        return new Vec3d(totalX, vel.y, totalZ);
    }
    private static double[] sweepAgainstEdge(double px, double pz, double dx, double dz,
                                             double ax, double az, double bx, double bz) {
        double ex = bx - ax, ez = bz - az;
        double len = Math.sqrt(ex * ex + ez * ez);
        if (len < 1E-8) return null;

        double half = .8/2;

        double tx = ex / len;
        double tz = ez / len;
        double nx = -tz;
        double nz = tx;

        double rx = px - ax, rz = pz - az;

        double[][] axes = {
            { tx * rx + tz * rz, tx * dx + tz * dz,
                len * 0.5 + half * (Math.abs(tx) + Math.abs(tz)) + half, len * 0.5 },
            { nx * rx + nz * rz, nx * dx + nz * dz,
                half * (Math.abs(nx) + Math.abs(nz)) + 1E-4, 0 }
        };

        double tEnter = Double.NEGATIVE_INFINITY;
        double tExit  = Double.POSITIVE_INFINITY;

        for (double[] s : axes) {
            double dist = s[0] - s[3];
            double speed = s[1];
            double w = s[2];

            if (Math.abs(speed) < 1E-8) {
                if (Math.abs(dist) > w) return null;
                continue;
            }

            double t1 = (-w - dist) / speed;
            double t2 = ( w - dist) / speed;
            if (t1 > t2) { double tmp = t1; t1 = t2; t2 = tmp; }

            tEnter = Math.max(tEnter, t1);
            tExit  = Math.min(tExit, t2);
            if (tEnter > tExit) return null;
        }

        if (tEnter < -1E-7 || tEnter > 1) return null;

        double along = dx * nx + dz * nz;
        if (Math.abs(along) < 1E-8) return null;
        if (along > 0) { nx = -nx; nz = -nz; }

        return new double[]{tEnter, nx, nz};
    }

    public static void particles(ServerWorld world, SingingRodEntity rod) {
        if (!rod.sealed()) return;
        var rods =
                nearby(world, rod.getBoundingBox()).stream()
                        .filter(r -> r.group().equals(rod.group()))
                        .toList();
        if (rods.stream().anyMatch(r -> r.getId() < rod.getId())) return;
        var polygon = polygon(rods);
        if (polygon.isEmpty()) return;
        for (int i = 0; i < 4; i++) {
            Vec3d a = polygon.get(i), b = polygon.get((i + 1) % 4);
            int steps = Math.clamp((int) a.distanceTo(b) * 2L, 2, 32);
            for (int j = 0; j <= steps; j++) {
                Vec3d p = a.lerp(b, (double) j / steps);
                world.spawnParticles(
                        SpiritumParticles.RETROSONUS,
                        p.x,
                        p.y + ((double) world.getTime() / 10 % 4),
                        p.z,
                        1,
                        0,
                        .05,
                        0,
                        0);
            }
        }
    }
}
