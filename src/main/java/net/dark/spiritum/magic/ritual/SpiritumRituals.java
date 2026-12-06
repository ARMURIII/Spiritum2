package net.dark.spiritum.magic.ritual;

import net.dark.spiritum.Spiritum;
import net.dark.spiritum.magic.ritual.rites.NoneRitual;
import net.dark.spiritum.magic.ritual.rites.Ritual;
import net.dark.spiritum.magic.ritual.rites.SustainRitual;
import net.dark.spiritum.magic.ritual.rites.TriggerRitual;
import net.dark.spiritum.magic.ritual.statics.Vigilance;
import net.dark.spiritum.magic.ritual.statics.Warding;
import net.dark.spiritum.registry.SpiritumContent;
import net.dark.spiritum.registry.SpiritumEntities;
import net.dark.spiritum.registry.SpiritumRegistries;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.Registry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.dynamic.Range;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.*;

import static net.dark.spiritum.magic.visual.RitualEffects.*;

@SuppressWarnings("SameParameterValue")
public final class SpiritumRituals {
    public static final Ritual NONE = reg("none", new NoneRitual());

    public static final Ritual RAIN = reg("rain",new TriggerRitual(
        ingredients(Items.ICE, 1, Items.PRISMARINE_SHARD, 1),candles(4,1)){
        @Override
        protected void trigger(ServerWorld world, BlockPos pos, Set<UUID> bounded) {
            world.getServer().getWorld(World.OVERWORLD).setWeather(0, 12000, true, false);
        }
    });

    public static final Ritual CLEAR_SKIES = reg("clear_skies",new TriggerRitual(
        ingredients(Items.SPONGE, 1, Items.FEATHER, 1),candles(4,1)){
        @Override
        protected void trigger(ServerWorld world, BlockPos pos, Set<UUID> bounded) {
            world.getServer().getWorld(World.OVERWORLD).setWeather(12000, 0, false, false);
        }
    });

    public static final Ritual THUNDER = reg("thunder",new TriggerRitual(
        ingredients(Items.NAUTILUS_SHELL, 1, Items.DRAGON_BREATH, 1),candles(4,1)){
        @Override
        protected void trigger(ServerWorld world, BlockPos pos, Set<UUID> bounded) {
            world.getServer().getWorld(World.OVERWORLD).setWeather(0, 12000, true, true);
        }
    });

    public static final Ritual DAYTIME = reg("daytime",new TriggerRitual(
        ingredients(Items.BLAZE_POWDER, 1, Items.GOLD_INGOT, 1),candles(4,2)){
        @Override
        protected void trigger(ServerWorld world, BlockPos pos, Set<UUID> bounded) {
            setTimeWithinCurrentDay(world.getServer().getWorld(World.OVERWORLD), 6000);
        }
    });

    public static final Ritual NIGHTTIME = reg("nighttime",new TriggerRitual(
        ingredients(Items.INK_SAC, 1, Items.SPIDER_EYE, 1),candles(4,2)){
        @Override
        protected void trigger(ServerWorld world, BlockPos pos, Set<UUID> bounded) {
            setTimeWithinCurrentDay(world.getServer().getWorld(World.OVERWORLD), 18000);
        }
    });

    public static final Ritual ARGENTIC_TRANSMUTATION = reg("argentic_transmutation",new TriggerRitual(
        ingredients(Items.IRON_INGOT, 1),candles(4,3),SpiritumContent.ARGENT_NUGGET.getDefaultStack()));

    public static final Ritual ABUNDANCE = reg("abundance",new SustainRitual(
        ingredients(Items.WITHER_ROSE, 2, Items.SOUL_SAND, 4),candles(4,2)){
        @Override
        protected void sustain(ServerWorld world, BlockPos pos, Set<UUID> bounded) {
            grow(world,pos,bounded);
        }
    });

    public static final Ritual LIBIDO = reg("libido",new SustainRitual(
        ingredients(Items.HAY_BLOCK, 1, Items.COCOA_BEANS, 1, Items.POPPY, 1),candles(4,2),1200){
        @Override
        protected void sustain(ServerWorld world, BlockPos pos, Set<UUID> bounded) {
            breed(world,pos,bounded);
        }
    });

    public static final Ritual ZOMBIE_SUMMONING = reg("zombie_summoning",new TriggerRitual(
        ingredients(Items.ROTTEN_FLESH, 3),candles(4,2)){
        @Override
        protected void trigger(ServerWorld world, BlockPos pos, Set<UUID> bounded) {
            EntityType.ZOMBIE.spawn(world, pos.up(), SpawnReason.TRIGGERED);
        }
    });

    public static final Ritual SKELETON_SUMMONING = reg("skeleton_summoning",new TriggerRitual(
        ingredients(Items.BONE, 3),candles(4,2)){
        @Override
        protected void trigger(ServerWorld world, BlockPos pos, Set<UUID> bounded) {
            EntityType.SKELETON.spawn(world, pos.up(), SpawnReason.TRIGGERED);
        }
    });

    public static final Ritual BOAT_SUMMONING = reg("boat_summoning",new TriggerRitual(
        ingredients(Items.OAK_PLANKS, 3),candles(4,2)){
        @Override
        protected void trigger(ServerWorld world, BlockPos pos, Set<UUID> bounded) {
            EntityType.OAK_BOAT.spawn(world, pos.up(), SpawnReason.TRIGGERED);
        }
    });

    public static final Ritual LEECH_BINDING = reg("leech_binding",new TriggerRitual(
        ingredients(SpiritumContent.ARGENT_NUGGET, 1,
            SpiritumContent.CALX_OF_HADES, 2,
            SpiritumContent.HEX_ASH, 2),
        candles(4,2,
            5,1
        )){
        @Override
        protected void trigger(ServerWorld world, BlockPos pos, Set<UUID> bounded) {
            summon(world, pos, SpiritumEntities.LEECH, bounded);
        }
    });

    public static final Ritual IMP_BINDING = reg("imp_binding",new TriggerRitual(
        ingredients(SpiritumContent.LIVING_FLESH, 1,
            SpiritumContent.CALX_OF_HADES, 2,
            SpiritumContent.HEX_ASH, 2),
        candles(4,2,
            5,1
        )){
        @Override
        protected void trigger(ServerWorld world, BlockPos pos, Set<UUID> bounded) {
            summon(world, pos, SpiritumEntities.IMP, bounded);
        }
    });

    public static final Ritual LEMURE_BINDING = reg("lemure_binding",new TriggerRitual(
        ingredients(SpiritumContent.SPIRIT_FRAGMENT, 1,
            SpiritumContent.CALX_OF_HADES, 2,
            SpiritumContent.HEX_ASH, 2),
        candles(4,2,
            5,1
        )){
        @Override
        protected void trigger(ServerWorld world, BlockPos pos, Set<UUID> bounded) {
            summon(world, pos, SpiritumEntities.LEMURE, bounded);
        }
    });

    public static final Ritual CALLING = reg("calling",new TriggerRitual(
        ingredients(Items.ENDER_PEARL, 2, SpiritumContent.HEX_ASH, 2),
        candles(4,2,
            5,1
        )){
        @Override
        public boolean tick(ServerWorld world, BlockPos pos, Set<UUID> bounded, int ignored) {
            if (!bounded.isEmpty()) {
                var player =
                    world.getServer()
                        .getPlayerManager()
                        .getPlayer(bounded.iterator().next());
                if (player != null) {
                    player.teleport(
                        world,
                        pos.toCenterPos().getX(),
                        pos.getY() + 1.05,
                        pos.toCenterPos().getZ(),
                        Set.of(),
                        player.getYaw(),
                        player.getPitch(),
                        true);
                    return true;
                }
            }
            return false;
        }
    });

    public static final Ritual WARDING = reg("warding",new SustainRitual(
        ingredients(SpiritumContent.ARGENT_NUGGET, 2, Items.GOLDEN_APPLE, 1),candles(4,2)){
        @Override
        protected void sustain(ServerWorld world, BlockPos pos, Set<UUID> bounded) {
            Warding.add(world,pos,bounded);
        }
    });

    public static final Ritual WITHERING = reg("withering",new SustainRitual(
        ingredients(Items.WITHER_ROSE, 2, Items.SOUL_SAND, 4),candles(4,2, 5,r(1,4)),20){
        @Override
        protected void sustain(ServerWorld world, BlockPos pos, Set<UUID> bounded) {
            wither(world,pos,bounded);
        }
    });

    public static final Ritual VIGILANCE = reg("vigilance",new SustainRitual(
        ingredients(SpiritumContent.HEX_ASH, 6,
            SpiritumContent.CALX_OF_HADES, 2
        ),candles(4,4,
        5,r(1,4))){
        @Override
        protected void sustain(ServerWorld world, BlockPos pos, Set<UUID> bounded) {
            Vigilance.add(world,pos,bounded);
        }
    });

    private static Ritual trigger(Map<Ingredient, Integer> offers,Map<Integer, Range<Integer>> candles) {
        return trigger(offers,candles,ItemStack.EMPTY);
    }
    private static Ritual trigger(Map<Ingredient, Integer> offers,Map<Integer, Range<Integer>> candles, ItemStack result) {
        return new TriggerRitual(offers,candles,result);
    }
    private static Ritual sustain(Map<Ingredient, Integer> offers,Map<Integer, Range<Integer>> candles) {
        return sustain(offers,candles,1);
    }
    private static Ritual sustain(Map<Ingredient, Integer> offers,Map<Integer, Range<Integer>> candles, int delay) {
        return new SustainRitual(offers,candles,delay);
    }
    private static Ritual reg(String id,Ritual rite) {
        return Registry.register(SpiritumRegistries.RITUAL,Spiritum.id(id),rite);
    }

    public static Map<Ingredient, Integer> ingredients(Object... pairs) {
        Map<Ingredient, Integer> result = new LinkedHashMap<>();
        for (int i = 0; i < pairs.length; i += 2)
            result.put(Ingredient.ofItem((Item) pairs[i]), (Integer) pairs[i + 1]);
        return Collections.unmodifiableMap(result);
    }

    public static Map<Integer, Range<Integer>> candles(Object... pairs) {
        Map<Integer, Range<Integer>> result = new LinkedHashMap<>();
        for (int i = 0; i < pairs.length; i += 2)
            result.put((Integer) pairs[i],  autoRange(pairs[i + 1]));
        return Collections.unmodifiableMap(result);
    }

    public static Range<Integer> autoRange(Object o) {
        if (o instanceof Integer i)
            return r(i);
        if (o instanceof Range<?> r)
            return (Range<Integer>) r;
        return r(0);
    }

    public static Range<Integer> r(int value) {
        return new Range<>(value);
    }
    public static Range<Integer> r(int min,int max) {
        return new Range<>(min,max);
    }
}
