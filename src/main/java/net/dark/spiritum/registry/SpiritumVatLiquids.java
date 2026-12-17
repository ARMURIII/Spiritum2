package net.dark.spiritum.registry;

import net.dark.spiritum.Spiritum;
import net.dark.spiritum.magic.alchemy.LiquidPotion;
import net.dark.spiritum.magic.alchemy.VatLiquid;
import net.fabricmc.fabric.api.event.registry.RegistryEntryAddedCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.references.ItemIds;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FogType;

public class SpiritumVatLiquids {

    public static final Fluid MILK_LIQUID = Registry.register(SpiritumRegistries.VAT_LIQUID, Spiritum.id("milk"),
        new VatLiquid(Items.MILK_BUCKET, Fluid.Properties.of()
            .bucketItem(ItemIds.MILK_BUCKET)
            .soundEvent(SoundEvents.BUCKET_FILL)){
        @Override
        protected void entityInside(Level world, BlockPos pos, Entity entity, InsideBlockEffectApplier handler) {
            super.entityInside(world, pos, entity, handler);
            if (entity instanceof LivingEntity living)
                living.removeAllEffects();
        }
    });

    public static final Fluid BALM_LIQUID = Registry.register(SpiritumRegistries.VAT_LIQUID, Spiritum.id("balm"),
        new VatLiquid(Items.AIR, Fluid.Properties.of()){
        @Override
        public ItemStack getPotionStack() {
            return SpiritumContent.BALM_BOTTLE.getDefaultInstance();
        }
    });

    public static void initialize() {
        for (Fluid fluid : BuiltInRegistries.FLUID) {
            SpiritumRegistries.VAT_LIQUID.createIntrusiveHolder(fluid);
            Registry.register(SpiritumRegistries.VAT_LIQUID, BuiltInRegistries.FLUID.getKey(fluid), fluid);
        }

        RegistryEntryAddedCallback.event(BuiltInRegistries.FLUID).register((ignored, id, fluid)-> {
            SpiritumRegistries.VAT_LIQUID.createIntrusiveHolder(fluid);
            Registry.register(SpiritumRegistries.VAT_LIQUID, id, fluid);
        });


        for (Potion potion : BuiltInRegistries.POTION)
            if (potion != Potions.WATER.value())
                Registry.register(SpiritumRegistries.VAT_LIQUID,BuiltInRegistries.POTION.getKey(potion),new LiquidPotion(potion));

        RegistryEntryAddedCallback.event(BuiltInRegistries.POTION).register((ignored,id,potion)->
            Registry.register(SpiritumRegistries.VAT_LIQUID,id,new LiquidPotion(potion))
        );
    }
}
