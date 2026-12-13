package net.dark.spiritum.block.entity;

import net.dark.spiritum.Spiritum;
import net.dark.spiritum.block.HexedCandleBlock;
import net.dark.spiritum.item.RitualScrollItem;
import net.dark.spiritum.magic.ring.RingMagic;
import net.dark.spiritum.magic.ritual.RitualUtils;
import net.dark.spiritum.magic.ritual.SpiritumRituals;
import net.dark.spiritum.magic.ritual.fixed.Dominion;
import net.dark.spiritum.magic.ritual.fixed.Vigilance;
import net.dark.spiritum.magic.ritual.fixed.Warding;
import net.dark.spiritum.magic.ritual.rites.Ritual;
import net.dark.spiritum.magic.visual.InteractionEffects;
import net.dark.spiritum.magic.visual.RitualEffects;
import net.dark.spiritum.registry.SpiritumContent;
import net.dark.spiritum.registry.SpiritumRegistries;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.*;

public class PedestalBlockEntity extends OfferingBlockEntity {
    private String activeRitual = "";
    private int elapsed;
    private final List<Integer> extinguished = new ArrayList<>();
    private boolean sustained;
    private UUID boundPlayer;
    private final Set<UUID> boundPlayers = new LinkedHashSet<>();
    private final List<BlockPos> candles = new ArrayList<>();

    public PedestalBlockEntity(BlockPos pos, BlockState state) {
        super(SpiritumContent.PEDESTAL_ENTITY, pos, state);
    }

    public String getActiveRitual() {
        return activeRitual;
    }

    public boolean isSustained() { return sustained; }

    public UUID getBoundPlayer() {
        return boundPlayer;
    }

    public Set<UUID> getBoundPlayers() {
        return Collections.unmodifiableSet(boundPlayers);
    }

    public void insert(ItemStack stack, PlayerEntity player) {
        if (!activeRitual.isEmpty()) return;
        int amount = player.isSneaking() ? stack.getCount() : 1;
        add(stack.copyWithCount(amount));
        if (!player.isCreative()) stack.decrement(amount);
        InteractionEffects.offering(world, pos);
        this.getWorld().playSound(null,this.pos,SoundEvents.ENTITY_ITEM_FRAME_ROTATE_ITEM, SoundCategory.BLOCKS,.75f,.5f);
    }
    public void insert(ItemStack stack) {
        if (!activeRitual.isEmpty()) return;
        int amount = 1;
        add(stack.copyWithCount(amount));
        stack.decrement(amount);
        InteractionEffects.offering(world, pos);
        this.getWorld().playSound(null,this.pos,SoundEvents.ENTITY_ITEM_FRAME_ROTATE_ITEM, SoundCategory.BLOCKS,.75f,.5f);
    }

    public void extract(PlayerEntity player) {
        if (!activeRitual.isEmpty()) return;
        if (offerings.isEmpty()) return;
        if (player.isSneaking()) {
            for (ItemStack stack : offerings) player.getInventory().offerOrDrop(stack);
            offerings.clear();
        } else player.getInventory().offerOrDrop(offerings.removeLast());
        InteractionEffects.offering(world, pos);
        this.getWorld().playSound(null,this.pos,SoundEvents.ENTITY_ITEM_FRAME_REMOVE_ITEM, SoundCategory.BLOCKS,.25f,.5f);
        changed();
    }

    private List<BlockPos> availableCandles() {
        List<BlockPos> result = new ArrayList<>();
        for (BlockPos candidate : BlockPos.iterate(pos.add(-5, -2, -5), pos.add(5, 2, 5))) {
            if (pos.getSquaredDistance(candidate) <= 25
                    && world.isChunkLoaded(candidate)
                    && world.getBlockEntity(candidate) instanceof CandleBlockEntity candle
                    && candle.availableFor(pos)) result.add(candidate.toImmutable());
        }
        result.sort(Comparator.comparingDouble(p -> p.getSquaredDistance(pos)));
        return result;
    }

    private boolean begin(Ritual recipe, List<BlockPos> selected) {
        Set<UUID> bindings = new LinkedHashSet<>();
        for (BlockPos candlePos : selected) {
            UUID binding = ((CandleBlockEntity) world.getBlockEntity(candlePos)).getBoundPlayer();
            if (binding != null) bindings.add(binding);
        }
        boundPlayer = bindings.stream().findFirst().orElse(null);
        if (recipe.id().getPath().equals("calling")) {
            var player = world.getServer().getPlayerManager().getPlayer(boundPlayer);
            if (player == null || !player.isAlive() || RingMagic.warded(player))
                return false;
            player.sendMessage(Text.translatable("message.spiritum.calling_started"), true);
        }
        boundPlayers.clear();
        boundPlayers.addAll(bindings);
        candles.clear();
        candles.addAll(selected);
        for (BlockPos candlePos : candles)
            ((CandleBlockEntity) world.getBlockEntity(candlePos)).claim(pos);
        activeRitual = recipe.id().toString();
        elapsed = 0;
        extinguished.clear();
        sustained = false;
        changed();
        if (this.getWorld() instanceof ServerWorld serverWorld)
            serverWorld.playSound(null,this.pos,
                SoundEvents.BLOCK_BEACON_POWER_SELECT, SoundCategory.BLOCKS,.5f,.25f);
        return true;
    }

    private boolean intact() {
        for (int i = extinguished.size(); i < candles.size(); i++) {
            BlockPos candlePos = candles.get(i);
            if (!world.isChunkLoaded(candlePos)
                    || !(world.getBlockEntity(candlePos) instanceof CandleBlockEntity candle)
                    || !candle.availableFor(pos)
                    || !candle.claim(pos)) return false;
        }
        return true;
    }

    private void stop() {
        Vigilance.remove(world, pos);
        Dominion.remove(world, pos);
        Warding.remove(world, pos);
        for (BlockPos candlePos : candles)
            if (world.getBlockEntity(candlePos) instanceof CandleBlockEntity candle)
                candle.release(pos);
        activeRitual = "";
        elapsed = 0;
        extinguished.clear();
        sustained = false;
        candles.clear();
        boundPlayer = null;
        boundPlayers.clear();
        changed();
    }

    public static void tick(
        World world, BlockPos pos, @SuppressWarnings("unused") BlockState state, PedestalBlockEntity pedestal) {
        if (world.isClient())
            return;
        ServerWorld server = (ServerWorld) world;
        if (pedestal.activeRitual.isEmpty()) {
            if (world.getTime() % 10 != 0 || pedestal.offerings.isEmpty()) return;
            List<BlockPos> available = pedestal.availableCandles();
            // Prefer the more specific ingredient set when offerings could match multiple rites.
            for (Ritual recipe :
                    SpiritumRegistries.RITUAL.stream()
                            .sorted(
                                    Comparator.comparingInt((Ritual r) -> r.id().getPath().equals("imp_binding") ? 0 : 1)
                                            .thenComparing(Comparator.comparingInt(
                                                    (Ritual r) ->
                                                            r.offerings().values().stream()
                                                                    .mapToInt(Integer::intValue)
                                                                    .sum()
                                                )
                                            .reversed()))
                            .toList()) {
                if (!recipe.validateOffering(pedestal.offerings)) continue;
                var candles = new HashMap<BlockPos,Integer>();
                for (BlockPos blockPos : available)
                    candles.put(blockPos,HexedCandleBlock.getFlame(world,blockPos));
                if (!recipe.validateCandles(new ArrayList<>(candles.values()))) continue;
                List<BlockPos> selected = recipe.consumeCandles(candles);
                if (!selected.isEmpty() && pedestal.begin(recipe, selected)) break;
            }
            return;
        }
        if (Identifier.tryParse(pedestal.activeRitual).getPath().equals("calling")) {
            var player = world.getServer().getPlayerManager().getPlayer(pedestal.boundPlayer);
            if (player == null || !player.isAlive() || RingMagic.warded(player))
                pedestal.stop();
        }
        Ritual rite = SpiritumRegistries.RITUAL.get(Identifier.tryParse(pedestal.activeRitual));
        if (rite == SpiritumRituals.NONE || !pedestal.intact()) {
            pedestal.stop();
            return;
        }
        pedestal.elapsed++;
        if (pedestal.elapsed % 5 == 0) RitualEffects.sigil(server, pos, Identifier.tryParse(pedestal.activeRitual), pedestal.elapsed);
        if (rite.id().equals(Spiritum.id("calling")))
            if (world instanceof ServerWorld serverWorld)
                RitualEffects.enchant(serverWorld,serverWorld.getEntity(pedestal.boundPlayer).getEntityPos());
        if (pedestal.sustained) {
            if (pedestal.elapsed >= Integer.MAX_VALUE-1) {
                for (BlockPos candlePos : List.copyOf(pedestal.candles))
                    if (world.getBlockEntity(candlePos) instanceof CandleBlockEntity candle) candle.snuff();
                pedestal.stop();
                return;
            }
            RitualUtils.triggerWithCriterion(rite,server,pos,pedestal.boundPlayers,pedestal.elapsed);
        } else if (rite.persistent() && pedestal.elapsed >= 60) {
            if (!rite.validateOffering(pedestal.offerings)) {
                pedestal.stop();
                return;
            }
            rite.consumeOffers(pedestal.offerings);
            pedestal.sustained = true;
            pedestal.elapsed = 0;
            pedestal.changed();
        } else if (!rite.persistent() && pedestal.elapsed >= 40 + 20 * pedestal.extinguished.size()) {
            BlockPos next = pedestal.candles.get(pedestal.extinguished.size());
            ItemStack boundGem = ((CandleBlockEntity) world.getBlockEntity(next)).getFuelGem();
            pedestal.extinguished.add(HexedCandleBlock.getFlame(world,next));
            ((CandleBlockEntity) world.getBlockEntity(next)).snuff();
            pedestal.changed();
            if (pedestal.extinguished.size() == pedestal.candles.size()) {
                if (rite.validateOffering(pedestal.offerings)) {
                    rite.consumeOffers(pedestal.offerings);
                    if (RitualScrollItem.validRitual(rite) && pedestal.offerings.stream().anyMatch(s->s.isOf(SpiritumContent.RITUAL_SCROLL)&&s.get(SpiritumContent.STORED_RITUAL)==null)) {
                        for (ItemStack s : pedestal.offerings)
                            if (s.isOf(SpiritumContent.RITUAL_SCROLL) && s.get(SpiritumContent.STORED_RITUAL) == null) {
                                s.set(SpiritumContent.STORED_RITUAL, rite.id());
                                s.set(SpiritumContent.BOUNDED_PLAYERS, new ArrayList<>(pedestal.boundPlayers));
                                s.set(DataComponentTypes.MAX_STACK_SIZE, 1);
                                break;
                            }
                    } else
                        RitualUtils.triggerWithCriterion(rite,server,pos,pedestal.boundPlayers,pedestal.elapsed);

                    if (!rite.result().isEmpty())
                        Block.dropStack(world, pos.up(), rite.result());
                    if (rite.id().getPath().endsWith("_binding") && !boundGem.isEmpty())
                        Block.dropStack(world, pos.up(), boundGem);

                    server.playSound(null,pos,
                        SoundEvents.BLOCK_BEACON_ACTIVATE, SoundCategory.BLOCKS,1f,.25f);
                }
                pedestal.stop();
            }
        }
        if (pedestal.elapsed % 20 == 0) pedestal.markDirty();
    }

    @Override
    public void onBlockReplaced(BlockPos pos, BlockState oldState) {
        stop();
        super.onBlockReplaced(pos, oldState);
    }

    @Override
    protected void readData(ReadView view) {
        super.readData(view);
        activeRitual = view.getString("Ritual", "");
        elapsed = view.getInt("Elapsed", 0);
        extinguished.clear();
        extinguished.addAll(Arrays.stream(view.getOptionalIntArray("Extinguished").orElse(new int[0])).boxed().toList());
        sustained = view.getBoolean("Sustained", false);
        boundPlayer = view.read("BoundPlayer", Uuids.CODEC).orElse(null);
        boundPlayers.clear();
        view.getTypedListView("BoundPlayers", Uuids.CODEC).forEach(boundPlayers::add);
        if (boundPlayers.isEmpty() && boundPlayer != null) boundPlayers.add(boundPlayer);
        candles.clear();
        view.getTypedListView("Candles", BlockPos.CODEC).forEach(candles::add);
        Ritual recipe = SpiritumRegistries.RITUAL.get(Identifier.tryParse(activeRitual));

        List<Integer> candlesType = new ArrayList<>(candles.stream().map(pos -> HexedCandleBlock.getFlame(world,pos)).toList());
        candlesType.addAll(extinguished);

        if (recipe == SpiritumRituals.NONE || !recipe.validateCandles(candlesType)) {
            activeRitual = "";
            candles.clear();
            extinguished.clear();
            sustained = false;
        }
    }

    @Override
    protected void writeData(WriteView view) {
        super.writeData(view);
        view.putString("Ritual", activeRitual);
        view.putInt("Elapsed", elapsed);
        view.putIntArray("Extinguished", extinguished.stream().mapToInt(Integer::intValue).toArray());
        view.putBoolean("Sustained", sustained);
        view.putNullable("BoundPlayer", Uuids.CODEC, boundPlayer);
        var bindings = view.getListAppender("BoundPlayers", Uuids.CODEC);
        boundPlayers.forEach(bindings::add);
        var list = view.getListAppender("Candles", BlockPos.CODEC);
        candles.forEach(list::add);
    }
}
