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
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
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

    public void insert(ItemStack stack, Player player) {
        if (!activeRitual.isEmpty()) return;
        int amount = player.isShiftKeyDown() ? stack.getCount() : 1;
        add(stack.copyWithCount(amount));
        if (!player.isCreative()) stack.shrink(amount);
        InteractionEffects.offering(level, worldPosition);
        this.getLevel().playSound(null,this.worldPosition,SoundEvents.ITEM_FRAME_ROTATE_ITEM, SoundSource.BLOCKS,.75f,.5f);
    }
    public void insert(ItemStack stack) {
        if (!activeRitual.isEmpty()) return;
        int amount = 1;
        add(stack.copyWithCount(amount));
        stack.shrink(amount);
        InteractionEffects.offering(level, worldPosition);
        this.getLevel().playSound(null,this.worldPosition,SoundEvents.ITEM_FRAME_ROTATE_ITEM, SoundSource.BLOCKS,.75f,.5f);
    }

    public void extract(Player player) {
        if (!activeRitual.isEmpty()) return;
        if (offerings.isEmpty()) return;
        if (player.isShiftKeyDown()) {
            for (ItemStack stack : offerings) player.getInventory().placeItemBackInInventory(stack, Prediction.PREDICTED);
            offerings.clear();
        } else player.getInventory().placeItemBackInInventory(offerings.removeLast(), Prediction.PREDICTED);
        InteractionEffects.offering(level, worldPosition);
        this.getLevel().playSound(null,this.worldPosition,SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS,.25f,.5f);
        changed();
    }

    private List<BlockPos> availableCandles() {
        List<BlockPos> result = new ArrayList<>();
        for (BlockPos candidate : BlockPos.betweenClosed(worldPosition.offset(-5, -2, -5), worldPosition.offset(5, 2, 5))) {
            if (worldPosition.distSqr(candidate) <= 25
                    && level.hasChunkAt(candidate)
                    && level.getBlockEntity(candidate) instanceof CandleBlockEntity candle
                    && candle.availableFor(worldPosition)) result.add(candidate.immutable());
        }
        result.sort(Comparator.comparingDouble(p -> p.distSqr(worldPosition)));
        return result;
    }

    private boolean begin(Ritual recipe, List<BlockPos> selected) {
        Set<UUID> bindings = new LinkedHashSet<>();
        for (BlockPos candlePos : selected) {
            UUID binding = ((CandleBlockEntity) level.getBlockEntity(candlePos)).getBoundPlayer();
            if (binding != null) bindings.add(binding);
        }
        boundPlayer = bindings.stream().findFirst().orElse(null);
        if (recipe.id().getPath().equals("calling")) {
            var player = level.getServer().getPlayerList().getPlayer(boundPlayer);
            if (player == null || !player.isAlive() || RingMagic.warded(player))
                return false;
            player.sendSystemMessage(Component.translatable("message.spiritum.calling_started"), true);
        }
        boundPlayers.clear();
        boundPlayers.addAll(bindings);
        candles.clear();
        candles.addAll(selected);
        for (BlockPos candlePos : candles)
            ((CandleBlockEntity) level.getBlockEntity(candlePos)).claim(worldPosition);
        activeRitual = recipe.id().toString();
        elapsed = 0;
        extinguished.clear();
        sustained = false;
        changed();
        if (this.getLevel() instanceof ServerLevel serverWorld)
            serverWorld.playSound(null,this.worldPosition,
                SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS,.5f,.25f);
        return true;
    }

    private boolean intact() {
        for (int i = extinguished.size(); i < candles.size(); i++) {
            BlockPos candlePos = candles.get(i);
            if (!level.hasChunkAt(candlePos)
                    || !(level.getBlockEntity(candlePos) instanceof CandleBlockEntity candle)
                    || !candle.availableFor(worldPosition)
                    || !candle.claim(worldPosition)) return false;
        }
        return true;
    }

    private void stop() {
        Vigilance.remove(level, worldPosition);
        Dominion.remove(level, worldPosition);
        Warding.remove(level, worldPosition);
        for (BlockPos candlePos : candles)
            if (level.getBlockEntity(candlePos) instanceof CandleBlockEntity candle)
                candle.release(worldPosition);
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
        Level world, BlockPos pos, @SuppressWarnings("unused") BlockState state, PedestalBlockEntity pedestal) {
        if (world.isClientSide())
            return;
        ServerLevel server = (ServerLevel) world;
        if (pedestal.activeRitual.isEmpty()) {
            if (world.getGameTime() % 10 != 0 || pedestal.offerings.isEmpty()) return;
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
            var player = world.getServer().getPlayerList().getPlayer(pedestal.boundPlayer);
            if (player == null || !player.isAlive() || RingMagic.warded(player))
                pedestal.stop();
        }
        Ritual rite = SpiritumRegistries.RITUAL.getValue(Identifier.tryParse(pedestal.activeRitual));
        if (rite == SpiritumRituals.NONE || !pedestal.intact()) {
            pedestal.stop();
            return;
        }
        pedestal.elapsed++;
        if (pedestal.elapsed % 5 == 0) RitualEffects.sigil(server, pos, Identifier.tryParse(pedestal.activeRitual), pedestal.elapsed);
        if (rite.id().equals(Spiritum.id("calling")))
            if (world instanceof ServerLevel serverWorld)
                RitualEffects.enchant(serverWorld,serverWorld.getEntity(pedestal.boundPlayer).position());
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
                    if (RitualScrollItem.validRitual(rite) && pedestal.offerings.stream().anyMatch(s->s.is(SpiritumContent.RITUAL_SCROLL)&&s.get(SpiritumContent.STORED_RITUAL)==null)) {
                        for (ItemStack s : pedestal.offerings)
                            if (s.is(SpiritumContent.RITUAL_SCROLL) && s.get(SpiritumContent.STORED_RITUAL) == null) {
                                s.set(SpiritumContent.STORED_RITUAL, rite.id());
                                s.set(SpiritumContent.BOUNDED_PLAYERS, new ArrayList<>(pedestal.boundPlayers));
                                s.set(DataComponents.MAX_STACK_SIZE, 1);
                                break;
                            }
                    } else
                        RitualUtils.triggerWithCriterion(rite,server,pos,pedestal.boundPlayers,pedestal.elapsed);

                    if (!rite.result().isEmpty())
                        Block.popResource(world, pos.above(), rite.result());
                    if (rite.id().getPath().endsWith("_binding") && !boundGem.isEmpty())
                        Block.popResource(world, pos.above(), boundGem);

                    server.playSound(null,pos,
                        SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS,1f,.25f);
                }
                pedestal.stop();
            }
        }
        if (pedestal.elapsed % 20 == 0) pedestal.setChanged();
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState oldState) {
        stop();
        super.preRemoveSideEffects(pos, oldState);
    }

    @Override
    protected void loadAdditional(ValueInput view) {
        super.loadAdditional(view);
        activeRitual = view.getStringOr("Ritual", "");
        elapsed = view.getIntOr("Elapsed", 0);
        extinguished.clear();
        extinguished.addAll(Arrays.stream(view.getIntArray("Extinguished").orElse(new int[0])).boxed().toList());
        sustained = view.getBooleanOr("Sustained", false);
        boundPlayer = view.read("BoundPlayer", UUIDUtil.AUTHLIB_CODEC).orElse(null);
        boundPlayers.clear();
        view.listOrEmpty("BoundPlayers", UUIDUtil.AUTHLIB_CODEC).forEach(boundPlayers::add);
        if (boundPlayers.isEmpty() && boundPlayer != null) boundPlayers.add(boundPlayer);
        candles.clear();
        view.listOrEmpty("Candles", BlockPos.CODEC).forEach(candles::add);
        Ritual recipe = SpiritumRegistries.RITUAL.getValue(Identifier.tryParse(activeRitual));

        List<Integer> candlesType = new ArrayList<>(candles.stream().map(pos -> HexedCandleBlock.getFlame(level,pos)).toList());
        candlesType.addAll(extinguished);

        if (recipe == SpiritumRituals.NONE || !recipe.validateCandles(candlesType)) {
            activeRitual = "";
            candles.clear();
            extinguished.clear();
            sustained = false;
        }
    }

    @Override
    protected void saveAdditional(ValueOutput view) {
        super.saveAdditional(view);
        view.putString("Ritual", activeRitual);
        view.putInt("Elapsed", elapsed);
        view.putIntArray("Extinguished", extinguished.stream().mapToInt(Integer::intValue).toArray());
        view.putBoolean("Sustained", sustained);
        view.storeNullable("BoundPlayer", UUIDUtil.AUTHLIB_CODEC, boundPlayer);
        var bindings = view.list("BoundPlayers", UUIDUtil.AUTHLIB_CODEC);
        boundPlayers.forEach(bindings::add);
        var list = view.list("Candles", BlockPos.CODEC);
        candles.forEach(list::add);
    }
}
