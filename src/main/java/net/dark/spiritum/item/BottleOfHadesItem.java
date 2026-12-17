package net.dark.spiritum.item;

import net.dark.spiritum.entity.OwnedDemonEntity;
import net.dark.spiritum.magic.visual.InteractionEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntitySpawnRequest;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.Vec3;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

public final class BottleOfHadesItem extends Item {
    public static final int CAPACITY = 10;

    public BottleOfHadesItem(Properties settings) {
        super(settings);
    }

    private static List<CompoundTag> stored(ItemStack stack) {
        var data =
                stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        List<CompoundTag> result = new ArrayList<>();
        if (data.get("SpiritumDemons") instanceof ListTag list)
            for (var entry : list)
                if (entry instanceof CompoundTag demon && result.size() < CAPACITY)
                    result.add(demon.copy());
        return result;
    }

    public static int count(ItemStack stack) {
        return stored(stack).size();
    }

    private static void store(ItemStack stack, List<CompoundTag> demons) {
        CustomData.update(
                DataComponents.CUSTOM_DATA,
                stack,
                data -> {
                    if (demons.isEmpty()) data.remove("SpiritumDemons");
                    else {
                        ListTag list = new ListTag();
                        demons.forEach(list::add);
                        data.put("SpiritumDemons", list);
                    }
                });
        stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, !demons.isEmpty());
    }

    public static int capture(ServerLevel world, Player player, ItemStack bottle) {
        List<CompoundTag> contents = stored(bottle);
        var demons =
                world.getEntitiesOfClass(
                        OwnedDemonEntity.class,
                        player.getBoundingBox().inflate(12),
                        demon ->
                                demon.isAlive()
                                        && player.getUUID().equals(demon.getOwnerUuid())
                                        && demon.distanceToSqr(player) <= 144
                                        && !demon.isPassenger()
                                        && !demon.isVehicle());
        demons.sort(Comparator.comparingDouble(demon -> demon.distanceToSqr(player)));
        int captured = 0;
        for (var demon : demons) {
            if (contents.size() == CAPACITY) break;
            try (var reporter =
                    new ProblemReporter.ScopedCollector(
                            demon.problemPath(),
                            LoggerFactory.getLogger("SpiritumBottle"))) {
                var view = TagValueOutput.createWithContext(reporter, world.registryAccess());
                if (!demon.saveAsPassenger(view)) continue;
                contents.add(view.buildResult().copy());
                store(bottle, contents);
                InteractionEffects.magic(world, demon.position().add(0, .3, 0), true);
                demon.discard();
                captured++;
            }
        }
        return captured;
    }

    public static int release(ServerLevel world, BlockPos ground, ItemStack bottle) {
        List<CompoundTag> remaining = new ArrayList<>();
        int released = 0;
        for (CompoundTag data : stored(bottle)) {
            var loaded =
                    EntityType.loadEntityRecursive(
                            data, world, new EntitySpawnRequest(EntitySpawnReason.TRIGGERED, true), entity -> entity);
            if (!(loaded instanceof OwnedDemonEntity demon)) {
                remaining.add(data);
                continue;
            }
            boolean spawned = false;
            for (int attempt = 0; attempt < 24; attempt++) {
                double angle = 2 * Math.PI * (released + attempt) / 10;
                double radius = .8 + (attempt / 8) * .8;
                Vec3 destination =
                        Vec3.atBottomCenterOf(ground)
                                .add(
                                        Math.cos(angle) * radius,
                                        attempt >= 16 ? 1 : 0,
                                        Math.sin(angle) * radius);
                if (!world.noCollision(
                        demon,
                        demon.getBoundingBox().move(destination.subtract(demon.position()))))
                    continue;
                // Releasing a copied creative bottle must still produce a unique entity identity.
                demon.setUUID(UUID.randomUUID());
                demon.snapTo(destination.x, destination.y, destination.z, 0, 0);
                demon.setDeltaMovement(Vec3.ZERO);
                if (world.addFreshEntity(demon)) {
                    InteractionEffects.magic(world, destination.add(0, .3, 0), true);
                    released++;
                    spawned = true;
                }
                break;
            }
            if (!spawned) remaining.add(data);
        }
        store(bottle, remaining);
        return released;
    }

    @Override
    public InteractionResult use(Level world, Player player, InteractionHand hand) {
        if (!player.isShiftKeyDown()) return InteractionResult.PASS;
        if (world instanceof ServerLevel server) {
            ItemStack bottle = player.getItemInHand(hand);
            int captured = capture(server, player, bottle);
            if (captured > 0) InteractionEffects.atHand(player, true);

            player.getCooldowns().addCooldown(bottle, 20);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        var player = context.getPlayer();
        ItemStack bottle = context.getItemInHand();
        if (player == null || count(bottle) == 0) return InteractionResult.PASS;
        if (context.getClickedFace() != Direction.UP) return InteractionResult.PASS;
        if (context.getLevel() instanceof ServerLevel server) {
            int released = release(server, context.getClickedPos().above(), bottle);

            player.getCooldowns().addCooldown(bottle, 20);
        }
        return InteractionResult.SUCCESS;
    }
}
