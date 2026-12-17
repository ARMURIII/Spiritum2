package net.dark.spiritum.magic.resonance;

import net.dark.spiritum.entity.SingingRodEntity;
import net.dark.spiritum.registry.SpiritumContent;
import net.dark.spiritum.registry.SpiritumEntities;
import net.dark.spiritum.registry.SpiritumParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import java.util.*;

public final class Resonance {
    private static final Map<Level, Set<Integer>> LOADED_RODS =
            Collections.synchronizedMap(new WeakHashMap<>());

    private Resonance() {}

    public static void watch(SingingRodEntity rod) {
        LOADED_RODS
                .computeIfAbsent(rod.level(), world -> new HashSet<>())
                .add(rod.getId());
    }

    public static boolean enabled(ItemStack stack) {
        return stack.is(SpiritumContent.RETROSONUS) && !stack.isEmpty();
    }

    public static void dissolve(SingingRodEntity broken) {
        if (broken.level().isClientSide() || broken.group().isEmpty()) return;
        ((ServerLevel) broken.level())
                .getDataStorage()
                .computeIfAbsent(DissolvedRodGroups.TYPE)
                .add(broken.group());
        Set<Integer> ids = LOADED_RODS.get(broken.level());
        if (ids == null) return;
        for (int id : new ArrayList<>(ids)) {
            var entity = broken.level().getEntity(id);
            if (entity instanceof SingingRodEntity rod && rod.group().equals(broken.group()))
                rod.discard();
        }
    }

    private static List<SingingRodEntity> nearby(Level world, AABB area) {
        Set<Integer> ids = LOADED_RODS.get(world);
        if (ids == null || ids.isEmpty()) return List.of();
        AABB bounds = area.inflate(200);
        List<SingingRodEntity> result = new ArrayList<>();
        ids.removeIf(
                id -> {
                    var entity = world.getEntity(id);
                    if (!(entity instanceof SingingRodEntity rod) || rod.isRemoved()) return true;
                    if (rod.isAlive() && bounds.intersects(rod.getBoundingBox())) result.add(rod);
                    return false;
                });
        return result;
    }

    public static InteractionResult place(UseOnContext context) {
        var player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;
        if (player.getCooldowns().isOnCooldown(context.getItemInHand()))
            return InteractionResult.FAIL;
        if (!(context.getLevel() instanceof ServerLevel world)) return InteractionResult.SUCCESS;
        if (context.getClickedFace() == Direction.DOWN
                || !player.mayBuild()
                || !world.mayInteract(player, context.getClickedPos()))
            return InteractionResult.FAIL;
        BlockPos block = context.getClickedPos();
        Vec3 hit = context.getClickLocation();
        double surface =
                world
                        .getBlockState(block)
                        .getCollisionShape(world, block)
                        .toAabbs()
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
        if (!Double.isFinite(surface)) return InteractionResult.FAIL;
        Vec3 position = new Vec3(hit.x, block.getY() + surface, hit.z);
        var rod = SpiritumEntities.SINGING_ROD.create(world, EntitySpawnReason.TRIGGERED);
        if (rod == null) return InteractionResult.FAIL;
        rod.snapTo(position.x, position.y, position.z, 0, 0);
        if (!world.noCollision(rod, rod.getBoundingBox())) return InteractionResult.FAIL;
        var candidates = nearby(world, rod.getBoundingBox());
        if (candidates.stream().anyMatch(r -> r.distanceToSqr(position) < 1))
            return InteractionResult.FAIL;
        var ownership =
                world.getServer()
                        .overworld()
                        .getDataStorage()
                        .computeIfAbsent(RodOwnership.TYPE);
        var previous = ownership.get(player.getUUID());
        long now = world.getServer().overworld().getGameTime();
        if (previous != null && previous.readyAt() > now) return InteractionResult.FAIL;
        List<SingingRodEntity> group = new ArrayList<>();
        for (var otherWorld : world.getServer().getAllLevels()) {
            for (int entityId : new ArrayList<>(LOADED_RODS.getOrDefault(otherWorld, Set.of()))) {
                var entity = otherWorld.getEntity(entityId);
                if (entity instanceof SingingRodEntity other
                        && other.isAlive()
                        && player.getUUID().equals(other.owner())
                        && !otherWorld
                                .getDataStorage()
                                .computeIfAbsent(DissolvedRodGroups.TYPE)
                                .contains(other.group())) {
                    if (previous == null || previous.group().equals(other.group()))
                        group.add(other);
                }
            }
        }
        boolean dissolved = false;
        if (previous != null) {
            for (var otherWorld : world.getServer().getAllLevels()) {
                if (otherWorld
                        .getDataStorage()
                        .computeIfAbsent(DissolvedRodGroups.TYPE)
                        .contains(previous.group())) {
                    dissolved = true;
                    break;
                }
            }
        }
        boolean replace =
                dissolved
                        || previous != null && previous.complete()
                        || group.size()>=4;
        if (!replace && previous != null && group.size() < previous.count())
            return InteractionResult.FAIL;
        if (!replace && group.stream().anyMatch(
            r -> r.level() != world || r.distanceToSqr(position) > 96*96 || Math.abs(r.getY() - position.y) > 4
            )
        ) {
            player.sendOverlayMessage(Component.translatable("message.spiritum.resonance_shape"));
            return InteractionResult.FAIL;
        }

        var oldRods = new ArrayList<>(group);
        if (replace) group = List.of();

        String id = group.isEmpty() ? UUID.randomUUID().toString() : group.getFirst().group();
        rod.assign(player.getUUID(), id);
        List<SingingRodEntity> completed = new ArrayList<>(group);
        completed.add(rod);
        if (completed.size() == 4 && polygon(completed,2).isEmpty()) {
            player.sendOverlayMessage(Component.translatable("message.spiritum.resonance_shape"));
            return InteractionResult.FAIL;
        }
        if (!world.addFreshEntity(rod)) return InteractionResult.FAIL;
        if (replace) {
            if (previous != null) {
                for (var otherWorld : world.getServer().getAllLevels())
                    otherWorld
                            .getDataStorage()
                            .computeIfAbsent(DissolvedRodGroups.TYPE)
                            .add(previous.group());
            }
            oldRods.forEach(Resonance::dissolve);
        }
        watch(rod);
        ownership.put(
                player.getUUID(),
                new RodOwnership.Group(
                        id, completed.size(), completed.size() == 4 ? now + 300 : now + 30));
        if (completed.size() > 2)
            completed.forEach(SingingRodEntity::seal);
        player.getCooldowns().addCooldown(context.getItemInHand(), completed.size() == 4 ? 300 : 30);
        context.getItemInHand()
                .hurtAndBreak(
                        1,
                        player,
                        context.getHand() == InteractionHand.MAIN_HAND
                                ? EquipmentSlot.MAINHAND
                                : EquipmentSlot.OFFHAND);
        world.playSound(
                null,
                rod.blockPosition(),
                net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_CHIME,
                net.minecraft.sounds.SoundSource.PLAYERS,
                1,
                completed.size() * .2f + .6f);
        return InteractionResult.SUCCESS;
    }

    public static InteractionResult dissolve(UseOnContext context) {
        var player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;
        if (!(context.getLevel() instanceof ServerLevel world))
            return InteractionResult.SUCCESS;
        var ownership =
                world.getServer()
                        .overworld()
                        .getDataStorage()
                        .computeIfAbsent(RodOwnership.TYPE);
        var previous = ownership.get(player.getUUID());
        long now = world.getServer().overworld().getGameTime();
        if (previous != null && previous.readyAt() > now) return InteractionResult.FAIL;
        List<SingingRodEntity> group = new ArrayList<>();
        for (var otherWorld : world.getServer().getAllLevels()) {
            for (int entityId : new ArrayList<>(LOADED_RODS.getOrDefault(otherWorld, Set.of()))) {
                var entity = otherWorld.getEntity(entityId);
                if (entity instanceof SingingRodEntity other
                        && other.isAlive()
                        && player.getUUID().equals(other.owner())
                        && !otherWorld
                                .getDataStorage()
                                .computeIfAbsent(DissolvedRodGroups.TYPE)
                                .contains(other.group())) {
                    if (previous == null || previous.group().equals(other.group()))
                        group.add(other);
                }
            }
        }
        if (previous != null) {
            for (var otherWorld : world.getServer().getAllLevels())
                otherWorld
                    .getDataStorage()
                    .computeIfAbsent(DissolvedRodGroups.TYPE)
                    .add(previous.group());
        }
        group.forEach(Resonance::dissolve);

        player.getCooldowns().addCooldown(context.getItemInHand(), 300);

        return InteractionResult.SUCCESS;
    }

    public static List<Vec3> polygon(List<SingingRodEntity> rods, int limit) {
        if (rods.size() <= limit) return List.of();
        double x = rods.stream().mapToDouble(Entity::getX).average().orElse(0);
        double z = rods.stream().mapToDouble(Entity::getZ).average().orElse(0);
        var points =
                rods.stream()
                        .map(Entity::position)
                        .sorted(Comparator.comparingDouble(p -> Math.atan2(p.z - z, p.x - x)))
                        .toList();
        /*for (int i = 0; i < 4; i++)
            if (cross(points.get(i), points.get((i + 1) % 4), points.get((i + 2) % 4)) < .1)
                return List.of();*/
        return points;
    }

    private static double cross(Vec3 a, Vec3 b, Vec3 p) {
        return (b.x - a.x) * (p.z - a.z) - (b.z - a.z) * (p.x - a.x);
    }

    private static boolean inside(List<Vec3> polygon, Vec3 point) {
        for (int i = 0; i < polygon.size(); i++)
            if (cross(polygon.get(i), polygon.get((i + 1) % polygon.size()), point) < -1E-4) return false;
        return true;
    }

    public static Vec3 constrain(Entity entity, Vec3 movement) {
        if (!(entity instanceof LivingEntity) && !entity.isVehicle()
                || entity.isSpectator()
                || entity.noPhysics
                || movement.horizontalDistanceSqr() < 1E-8) return movement;
        var groups = new HashMap<String, List<SingingRodEntity>>();
        for (var rod : nearby(entity.level(), entity.getBoundingBox()))
            if (rod.sealed() && !rod.group().isEmpty())
                groups.computeIfAbsent(rod.group(), id -> new ArrayList<>()).add(rod);
        var polygons = new ArrayList<List<Vec3>>();
        Vec3 start = entity.position();
        for (var rods : groups.values()) {
            var polygon = polygon(rods,2);
            if (polygon.isEmpty()) continue;
            if (!inside(polygon, start)) continue;
            if (!polygons.contains(polygon))
                polygons.add(polygon);
        }

        return constrain(polygons,start,movement);
    }

    public static Vec3 constrain(List<List<Vec3>> polygons, Vec3 pos, Vec3 vel) {
        double px = pos.x;
        double pz = pos.z;
        double remX = vel.x;
        double remZ = vel.z;
        double totalX = 0 ;
        double totalZ = 0;

        double[] nxs = new double[4];
        double[] nzs = new double[4];
        int count = 0;

        for (int i = 0; i < 4; i++) {
            if (remX * remX + remZ * remZ < 1E-8*1E-8) break;

            double bestT = Double.POSITIVE_INFINITY;
            double bestNx = 0;
            double bestNz = 0;

            for (List<Vec3> poly : polygons) {
                int n = poly.size();
                for (int vertex = 0; vertex < n; vertex++) {
                    Vec3 a = poly.get(vertex);
                    Vec3 b = poly.get((vertex + 1) % n);
                    double[] hit = sweepAgainstEdge(px, pz, remX, remZ, a.x, a.z, b.x, b.z);
                    if (hit != null && hit[0] < bestT) {
                        bestT = hit[0];
                        bestNx = hit[1];
                        bestNz = hit[2];
                    }
                }
            }

            if (bestT == Double.POSITIVE_INFINITY) {
                totalX += remX;
                totalZ += remZ;
                break;
            }

            double t = Math.clamp(bestT, 0, 1);
            double mx = remX * t, mz = remZ * t;
            px += mx; pz += mz;
            totalX += mx; totalZ += mz;
            remX -= mx; remZ -= mz;

            double dot = remX * bestNx + remZ * bestNz;
            if (dot < 0) {
                remX -= dot * bestNx;
                remZ -= dot * bestNz;
            }

            for (int k = 0; k < count; k++) {
                if (remX * nxs[k] + remZ * nzs[k] < -1E-8) {
                    remX = 0;
                    remZ = 0;
                    break;
                }
            }

            nxs[count] = bestNx;
            nzs[count] = bestNz;
            count++;
        }

        return new Vec3(totalX, vel.y, totalZ);
    }
    private static double[] sweepAgainstEdge(double px, double pz, double dx, double dz,
                                             double ax, double az, double bx, double bz) {
        double ex = bx - ax, ez = bz - az;
        double len = Math.sqrt(ex * ex + ez * ez);
        double half = .8/2;

        int slabCount = len > 1E-8 ? 3 : 2;
        double[] sx = new double[3];
        double[] sz = new double[3];
        double[] c = new double[3];
        double[] w = new double[3];

        sx[0] = 1; sz[0] = 0; c[0] = (ax + bx) * 0.5; w[0] = Math.abs(ex) * 0.5 + half + 1E-4;
        sx[1] = 0; sz[1] = 1; c[1] = (az + bz) * 0.5; w[1] = Math.abs(ez) * 0.5 + half + 1E-4;
        if (slabCount == 3) {
            double nx = -ez / len, nz = ex / len;
            sx[2] = nx; sz[2] = nz;
            c[2] = nx * ax + nz * az;
            w[2] = half * (Math.abs(nx) + Math.abs(nz)) + 1E-4;
        }

        double tEnter = Double.NEGATIVE_INFINITY;
        double tExit  = Double.POSITIVE_INFINITY;
        double enterNx = 0;
        double enterNz = 0;

        double minDepth = Double.POSITIVE_INFINITY;
        double penNx = 0;
        double penNz = 0;

        for (int k = 0; k < slabCount; k++) {
            double dist  = sx[k] * px + sz[k] * pz - c[k];
            double speed = sx[k] * dx + sz[k] * dz;
            double depth = w[k] - Math.abs(dist);

            if (depth < minDepth) {
                minDepth = depth;
                double sign = Math.signum(dist);
                penNx = sign * sx[k];
                penNz = sign * sz[k];
            }

            if (Math.abs(speed) < 1E-8) {
                if (depth < 0) return null;
                continue;
            }

            double t1 = (-w[k] - dist) / speed;
            double t2 = ( w[k] - dist) / speed;
            if (t1 > t2) { double tmp = t1; t1 = t2; t2 = tmp; }

            if (t1 > tEnter) {
                tEnter = t1;
                if (speed > 0) {
                    enterNx = -sx[k];
                    enterNz = -sz[k];
                }
                else {
                    enterNx = sx[k];
                    enterNz = sz[k];
                }
            }
            tExit = Math.min(tExit, t2);
            if (tEnter > tExit) return null;
        }

        if (tExit < 0 || tEnter > 1) return null;

        if (tEnter >= 0)
            return new double[]{tEnter, enterNx, enterNz};

        if (dx * penNx + dz * penNz >= 0) return null;

        return new double[]{0.0, penNx, penNz};
    }

    public static void particles(ServerLevel world, SingingRodEntity rod) {
        var rods =
                nearby(world, rod.getBoundingBox()).stream()
                        .filter(r -> r.group().equals(rod.group()))
                        .toList();
        if (rods.stream().anyMatch(r -> r.getId() < rod.getId())) return;
        var polygon = polygon(rods,1);
        if (polygon.isEmpty()) return;
        for (int i = 0; i < polygon.size(); i++) {
            Vec3 a = polygon.get(i), b = polygon.get((i + 1) % polygon.size());
            int steps = Math.clamp((int) a.distanceTo(b) * 2L, 2, 32);
            for (int j = 0; j <= steps; j++) {
                Vec3 p = a.lerp(b, (double) j / steps);
                world.sendParticles(
                        SpiritumParticles.RETROSONUS,
                        p.x,
                        p.y + ((double) world.getGameTime() / 10 % 4),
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
