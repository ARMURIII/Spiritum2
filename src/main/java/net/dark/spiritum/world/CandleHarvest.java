package net.dark.spiritum.world;

import net.dark.spiritum.block.entity.CandleBlockEntity;
import net.dark.spiritum.item.SpiritBinding;
import net.dark.spiritum.registry.SpiritumContent;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class CandleHarvest {
    public static void initialize() {
        ServerLivingEntityEvents.AFTER_DEATH.register(
                (entity, source) -> {
                    if (!(entity.level() instanceof ServerLevel world)) return;
                    ItemStack weapon = source.getWeaponItem();
                    boolean hexblade =
                            source.isDirect()
                                && weapon != null
                                && weapon.is(SpiritumContent.HEXBLADE);
                    boolean retrosonus =
                            source.isDirect()
                                && weapon != null
                                && weapon.is(SpiritumContent.RETROSONUS)
                                && !weapon.isEmpty();
                    if ((hexblade || retrosonus) && entity instanceof Player player) {
                        ItemStack gem = SpiritBinding.socket(weapon);
                        if (!gem.isEmpty() && (hexblade || SpiritBinding.player(gem).isEmpty())) {
                            SpiritBinding.bind(gem, player);
                            SpiritBinding.socket(weapon, gem);
                        }
                    }
                    if (!(entity instanceof Mob) && !hexblade) return;
                    boolean nearby = false;
                    boolean gemCandle = false;
                    for (BlockPos pos :
                            BlockPos.betweenClosed(
                                    entity.blockPosition().offset(-5, -5, -5),
                                    entity.blockPosition().offset(5, 5, 5))) {
                        if (Vec3.atCenterOf(pos).distanceToSqr(entity.position()) <= 25
                                && world.getBlockEntity(pos) instanceof CandleBlockEntity candle) {
                            if (candle.flame() == 5) {
                                gemCandle = true;
                                break;
                            }
                            if (candle.flame() == 3) nearby = true;
                        }
                    }
                    if (!gemCandle && !nearby && !hexblade) return;
                    // Gem candles guarantee a fragment; every harvest keeps the 2% double drop.
                    int roll = world.getRandom().nextInt(100);
                    int count = roll < 2 ? 2 : gemCandle || roll < 22 ? 1 : 0;
                    if (count > 0)
                        world.addFreshEntity(
                                new ItemEntity(
                                        world,
                                        entity.getX(),
                                        entity.getY() + .25,
                                        entity.getZ(),
                                        new ItemStack(SpiritumContent.SPIRIT_FRAGMENT, count)));
                });
    }

    private CandleHarvest() {}
}
