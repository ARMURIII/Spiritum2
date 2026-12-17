//package net.dark.spiritum.client.compat;
//
//import mezz.jei.api.IModPlugin;
//import mezz.jei.api.JeiPlugin;
//import mezz.jei.api.fabric.constants.FabricTypes;
//import mezz.jei.api.fabric.ingredients.fluids.IJeiFluidIngredient;
//import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
//import mezz.jei.api.gui.drawable.IDrawable;
//import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
//import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
//import mezz.jei.api.recipe.IFocusGroup;
//import mezz.jei.api.recipe.RecipeIngredientRole;
//import mezz.jei.api.recipe.category.IRecipeCategory;
//import mezz.jei.api.recipe.types.IRecipeHolderType;
//import mezz.jei.api.recipe.types.IRecipeType;
//import mezz.jei.api.registration.IExtraIngredientRegistration;
//import mezz.jei.api.registration.IRecipeCatalystRegistration;
//import mezz.jei.api.registration.IRecipeCategoryRegistration;
//import mezz.jei.api.registration.IRecipeRegistration;
//import mezz.jei.common.platform.Services;
//import mezz.jei.library.plugins.vanilla.ingredients.fluid.FluidStackListFactory;
//import net.dark.spiritum.Spiritum;
//import net.dark.spiritum.block.entity.CandleBlockEntity;
//import net.dark.spiritum.magic.alchemy.AlchemyRecipe;
//import net.dark.spiritum.magic.alchemy.LiquidPotion;
//import net.dark.spiritum.magic.ritual.SpiritumRituals;
//import net.dark.spiritum.magic.ritual.rites.Ritual;
//import net.dark.spiritum.registry.SpiritumContent;
//import net.dark.spiritum.registry.SpiritumRegistries;
//import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
//import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;
//import net.fabricmc.loader.api.FabricLoader;
//import net.minecraft.CrashReport;
//import net.minecraft.CrashReportCategory;
//import net.minecraft.ReportedException;
//import net.minecraft.client.Minecraft;
//import net.minecraft.client.gui.GuiGraphics;
//import net.minecraft.client.gui.render.state.GuiItemRenderState;
//import net.minecraft.client.renderer.item.TrackingItemStackRenderState;
//import net.minecraft.core.Holder;
//import net.minecraft.network.chat.Component;
//import net.minecraft.resources.Identifier;
//import net.minecraft.util.InclusiveRange;
//import net.minecraft.world.item.ItemDisplayContext;
//import net.minecraft.world.item.ItemStack;
//import net.minecraft.world.item.Items;
//import net.minecraft.world.item.alchemy.PotionContents;
//import net.minecraft.world.item.alchemy.Potions;
//import net.minecraft.world.item.crafting.RecipeHolder;
//import net.minecraft.world.level.material.Fluids;
//import org.joml.Matrix3x2f;
//
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Map;
//import java.util.Optional;
//
//@JeiPlugin
//public final class SpiritumJeiPlugin implements IModPlugin {
//    @SuppressWarnings("unused")
//    private static mezz.jei.api.runtime.IJeiRuntime runtime;
//
//
//    public static final class RecipeHolderTypes {
//        public static final IRecipeHolderType<AlchemyRecipe> ALCHEMY =
//            IRecipeHolderType.create(AlchemyRecipe.TYPE);
//    }
//
//    @Override
//    public void onRuntimeAvailable(mezz.jei.api.runtime.IJeiRuntime available) {
//        runtime = available;
//        if (FabricLoader.getInstance().isModLoaded("emi")) return;
//        hideUpgradeRecipe(
//                available.getRecipeManager(),
//                mezz.jei.api.constants.RecipeTypes.CRAFTING,
//                "exalted_ingot");
//        hideUpgradeRecipe(
//                available.getRecipeManager(),
//                RecipeHolderTypes.ALCHEMY,
//                "alchemy/exalted_ingot");
//        hideUpgradeRecipe(
//                available.getRecipeManager(),
//                mezz.jei.api.constants.RecipeTypes.SMITHING,
//                "retrosonus");
//    }
//
//    private static <T extends net.minecraft.world.item.crafting.Recipe<?>> void hideUpgradeRecipe(
//            mezz.jei.api.recipe.IRecipeManager manager,
//            mezz.jei.api.recipe.types.IRecipeHolderType<T> type,
//            String id) {
//        var recipes =
//                manager.createRecipeLookup(type)
//                        .includeHidden()
//                        .get()
//                        .filter(recipe -> recipe.id().identifier().equals(SpiritumContent.id(id)))
//                        .toList();
//        manager.hideRecipes(type, recipes);
//    }
//
//    @Override
//    public void onRuntimeUnavailable() {
//        runtime = null;
//    }
//
//    public static final IRecipeType<Ritual> RITUALS =
//            IRecipeType.create("spiritum", "rituals", Ritual.class);
//    public static final IRecipeType<AlchemyRecipe> ALCHEMY =
//            IRecipeType.create("spiritum", "alchemy", AlchemyRecipe.class);
//
//    @Override
//    public Identifier getPluginUid() {
//        return SpiritumContent.id("jei_plugin");
//    }
//
//    @Override
//    public void registerCategories(IRecipeCategoryRegistration registration) {
//        registration.addRecipeCategories(new OfferingCategory(), new AlchemyCategory());
//    }
//
//    @Override
//    public void registerRecipes(IRecipeRegistration registration) {
//        registration.addRecipes(RITUALS, SpiritumRegistries.RITUAL.stream().toList().stream().filter(r->r != SpiritumRituals.NONE).toList());
//        registration.addRecipes(ALCHEMY,
//            Minecraft.getInstance().level.recipeAccess()
//            .getSynchronizedRecipes().getAllOfType(AlchemyRecipe.TYPE).stream().map(RecipeHolder::value).toList()
//        );
//    }
//
//    @Override
//    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
//        if (FabricLoader.getInstance().isModLoaded("emi")) return;
//        registration.addCraftingStation(RITUALS, new ItemStack(SpiritumContent.RITUAL_PEDESTAL), new ItemStack(SpiritumContent.HEXED_CANDLE));
//        registration.addCraftingStation(ALCHEMY, new ItemStack(SpiritumContent.ALCHEMY_VAT));
//    }
//
//    @Override
//    public void registerExtraIngredients(IExtraIngredientRegistration registration) {
//        IModPlugin.super.registerExtraIngredients(registration);
//        registration.addExtraIngredients(FabricTypes.FLUID_STACK,
//            (List<IJeiFluidIngredient>)FluidStackListFactory.create(SpiritumRegistries.VAT_LIQUID,Services.PLATFORM.getFluidHelper())
//        );
//    }
//
//    private record OfferingCategory() implements IRecipeCategory<Ritual> {
//
//        @Override
//        public IRecipeType<Ritual> getRecipeType() {
//                return RITUALS;
//        }
//
//        @Override
//        public Component getTitle() {
//            return Component.translatable("viewer.spiritum.rituals");
//        }
//
//        @Override
//        public int getWidth() {
//                return 190;
//        }
//
//        @Override
//        public int getHeight() {
//            return 150;
//        }
//
//        @Override
//        public IDrawable getIcon() {
//            return null;
//        }
//
//        @Override
//        public Identifier getIdentifier(Ritual recipe) {
//            return recipe.id();
//        }
//
//        @Override
//        public void setRecipe(
//            IRecipeLayoutBuilder builder, Ritual rite, IFocusGroup focuses) {
//            var inputs = new ArrayList<>(rite.offerings().entrySet());
//            for (int i = 0; i < inputs.size(); i++)
//                builder.addSlot(RecipeIngredientRole.INPUT, 4 + (i % 4) * 24, 22 + (i / 4) * 24)
//                    .add(inputs.get(i).getKey().items().toList().getFirst().value().getDefaultInstance().copyWithCount(inputs.get(i).getValue()));
//
//            var length = getWidth()-24;
//            var spirits = spirits(rite);
//            if (spirits.size() == 1)
//                builder.addSlot(RecipeIngredientRole.INPUT, 4, 46)
//                    .addItemStacks(List.of(spirits.getFirst()));
//            else
//                for (int i = 0; i < spirits.size(); i++) {
//                    builder.addSlot(RecipeIngredientRole.INPUT, 4 + Math.round(i * length / (7f)), 46)
//                        .add(spirits.get(i));
//                }
//
//            if (!rite.result().isEmpty())
//                builder.addSlot(RecipeIngredientRole.OUTPUT, 160, 34)
//                    .addItemStacks(List.of(rite.result()));
//        }
//
//        public List<ItemStack> spirits(Ritual rite) {
//            var spirits = new ArrayList<ItemStack>();
//            for (Map.Entry<Integer, InclusiveRange<Integer>> entry : rite.candles().entrySet()) {
//                for (int i = 0; i < entry.getValue().maxInclusive(); i++) {
//                    spirits.add(CandleBlockEntity.getFlameItem(entry.getKey()).getDefaultInstance());
//                }
//            }
//            return spirits;
//        }
//
//        @Override
//        public void draw(
//            Ritual rite,
//            IRecipeSlotsView slots,
//            GuiGraphics draw,
//            double mouseX,
//            double mouseY
//        )
//        {
//            var font = Minecraft.getInstance().font;
//            draw.drawString(font, Component.translatable(rite.id().toLanguageKey("ritual")), 2, 2, 0xff555555, false);
//
//            var spirits = spirits(rite);
//            var length = getWidth()-24;
//            if (spirits.isEmpty()); // skips if empty
//            else if (spirits.size() == 1)
//                drawCandle(0, 53, draw);
//            else
//                for (int i = 0; i < spirits.size(); i++)
//                        drawCandle(Math.round(i * length / (7f)), 53, draw);
//
//            if (!rite.result().isEmpty()) draw.drawString(font, "→", 130, 38, 0xff555555, false);
//            int y = 76;
//            for (Component note : notes(rite)) {
//                for (var line : font.split(note, 186)) {
//                    draw.drawString(font, line, 2, y, 0xff555555, false);
//                    y += 10;
//                }
//            }
//        }
//
//        private static void drawCandle(int x, int y, GuiGraphics draw) {
//            var stack = SpiritumContent.HEXED_CANDLE.asItem().getDefaultInstance();
//            if (!stack.isEmpty()) {
//                TrackingItemStackRenderState keyedItemRenderState = new TrackingItemStackRenderState();
//                Minecraft.getInstance().getItemModelResolver().updateForTopItem(keyedItemRenderState, stack, ItemDisplayContext.GUI,
//                    Minecraft.getInstance().level,
//                    Minecraft.getInstance().player,
//                    0
//                );
//
//                try {
//                    draw.guiRenderState.submitItem(new GuiItemRenderState(stack.getItem().getName().toString(),
//                        new Matrix3x2f(draw.pose()).scale(1.5f), keyedItemRenderState, Math.round(x / 1.5f), Math.round(y / 1.5f), draw.scissorStack.peek()));
//                } catch (Throwable throwable) {
//                    CrashReport crashReport = CrashReport.forThrowable(throwable, "Rendering item");
//                    CrashReportCategory crashReportSection = crashReport.addCategory("Item being rendered");
//                    crashReportSection.setDetail("Item Type", () -> String.valueOf(stack.getItem()));
//                    crashReportSection.setDetail("Item Components", () -> String.valueOf(stack.getComponents()));
//                    crashReportSection.setDetail("Item Foil", () -> String.valueOf(stack.hasFoil()));
//                    throw new ReportedException(crashReport);
//                }
//            }
//        }
//
//        public static List<Component> notes(Ritual rite) {
//            List<Component> notes = new ArrayList<>();
//            var ordinary = rite.candles().getOrDefault(4,new InclusiveRange<>(0));
//            var ownerCandles = rite.candles().getOrDefault(5,new InclusiveRange<>(0));
//            if (ownerCandles.minInclusive() == ownerCandles.maxInclusive()
//                && ownerCandles.minInclusive() != 0
//            )
//                notes.add(Component.translatable("viewer.spiritum.bound_candles", ordinary.minInclusive(),ownerCandles.minInclusive()));
//            else if (ownerCandles.maxInclusive()>0)
//                notes.add(Component.translatable("viewer.spiritum.optional_candles", ordinary.minInclusive(),ownerCandles.minInclusive(),ownerCandles.maxInclusive()));
//            else notes.add(Component.translatable("viewer.spiritum.candles", ordinary.minInclusive()));
//            notes.add(
//                Component.translatable(
//                    rite.persistent()
//                        ? "viewer.spiritum.persistent"
//                        : "viewer.spiritum.instant"));
//            notes.add(Component.translatable("viewer.spiritum.effect." + rite.id().getPath()));
//            if (rite.id().getPath().endsWith("_binding"))
//                notes.add(Component.translatable("viewer.spiritum.binding_return"));
//            else if (rite.id().getPath().equals("withering"))
//                notes.add(Component.translatable("viewer.spiritum.bound_protection"));
//            return notes;
//        }
//    }
//
//    private record AlchemyCategory() implements IRecipeCategory<AlchemyRecipe> {
//
//        @Override
//        public IRecipeType<AlchemyRecipe> getRecipeType() {
//                return ALCHEMY;
//        }
//
//        @Override
//        public Component getTitle() {
//            return Component.translatable("viewer.spiritum.alchemy");
//        }
//
//        @Override
//        public int getWidth() {
//                return 190;
//        }
//
//        @Override
//        public int getHeight() {
//            return 86;
//        }
//
//        @Override
//        public IDrawable getIcon() {
//            return null;
//        }
//
//        @Override
//        public Identifier getIdentifier(AlchemyRecipe recipe) {
//            return Minecraft.getInstance().level.recipeAccess().getSynchronizedRecipes()
//                .getAllOfType(AlchemyRecipe.TYPE).stream().filter(e->e.value()==recipe)
//                .findFirst().map(e->e.id().identifier()).orElse(Spiritum.id("none"));
//        }
//
//        @Override
//        public void setRecipe(
//            IRecipeLayoutBuilder builder, AlchemyRecipe alchemy, IFocusGroup focuses) {
//            var inputs = alchemy.ingredients();
//            for (int i = 0; i < inputs.size(); i++)
//                builder.addSlot(RecipeIngredientRole.INPUT, 4 + (i % 4) * 24, 22 + (i / 4) * 24)
//                    .add(inputs(alchemy).get(i));
//
//            if (alchemy.fluid() != Fluids.EMPTY) {
//                builder.addSlot(RecipeIngredientRole.INPUT, 4, 46)
//                    .setFluidRenderer(Services.PLATFORM.getFluidHelper().bucketVolume(), false, 16, 16)
//                    .add(alchemy.fluid());
//                if (alchemy.fluid().getBucket() != null && !alchemy.fluid().getBucket().getDefaultInstance().isEmpty())
//                    builder.addInvisibleIngredients(RecipeIngredientRole.INPUT)
//                        .add(alchemy.fluid().getBucket());
//                else if (alchemy.fluid() instanceof LiquidPotion liquidPotion)
//                    builder.addInvisibleIngredients(RecipeIngredientRole.INPUT)
//                        .add(PotionContents.createItemStack(Items.POTION, Optional.ofNullable(LiquidPotion.ofFluid(liquidPotion)).orElse(Potions.WATER)));
//            }
//
//            if (alchemy.result().left().isPresent())
//                builder.addSlot(RecipeIngredientRole.OUTPUT, 160, 34)
//                    .setOutputSlotBackground()
//                    .add(alchemy.result().left().orElse(ItemStack.EMPTY));
//            if (alchemy.result().right().isPresent())
//                builder.addSlot(RecipeIngredientRole.OUTPUT, 160, 34)
//                    .setOutputSlotBackground()
//                    .add(alchemy.result().right().orElse(Fluids.EMPTY));
//        }
//
//        public List<ItemStack> inputs(AlchemyRecipe alchemy) {
//            List<ItemStack> inputs = new ArrayList<>();
//            alchemy.ingredients().forEach((item, count) ->
//                inputs.add(new ItemStack(item.items().findAny().map(Holder::value).orElse(Items.AIR), count))
//            );
//            return inputs;
//        }
//
//        @Override
//        public void createRecipeExtras(IRecipeExtrasBuilder builder, AlchemyRecipe view, IFocusGroup focuses) {
//            IRecipeCategory.super.createRecipeExtras(builder, view, focuses);
//            builder.addAnimatedRecipeArrow(view.duration())
//                .setPosition(120, 34);
//        }
//
//        @Override
//        public void draw(
//            AlchemyRecipe alchemy,
//            IRecipeSlotsView slots,
//            GuiGraphics draw,
//            double mouseX,
//            double mouseY
//        )
//        {
//            var font = Minecraft.getInstance().font;
//            draw.drawString(
//                font,
//                alchemy.result().map(ItemStack::getHoverName, f-> FluidVariantAttributes.getName(FluidVariant.of(f))),
//                2, 2, 0xff555555, false
//            );
//
//            int y = 76;
//            for (Component note : notes(alchemy)) {
//                for (var line : font.split(note, 186)) {
//                    draw.drawString(font, line, 2, y, 0xff555555, false);
//                    y += 10;
//                }
//            }
//        }
//        public List<Component> notes(AlchemyRecipe alchemy) {
//            if (alchemy.duration() == 0)
//                return List.of(Component.translatable("viewer.spiritum.vat_instant"));
//            String duration = alchemy.duration() % 20 == 0 ?
//                Integer.toString(alchemy.duration()/20) :
//                Float.toString(alchemy.duration()/20f);
//            return List.of(Component.translatable("viewer.spiritum.vat_duration", duration));
//        }
//    }
//}
