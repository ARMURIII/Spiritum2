package net.dark.spiritum.client.compat;

import dev.emi.emi.EmiPort;
import dev.emi.emi.EmiRenderHelper;
import dev.emi.emi.EmiUtil;
import dev.emi.emi.api.EmiInitRegistry;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiCraftingRecipe;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.render.EmiRenderable;
import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.stack.*;
import dev.emi.emi.api.widget.Bounds;
import dev.emi.emi.api.widget.Widget;
import dev.emi.emi.api.widget.WidgetHolder;
import dev.emi.emi.config.FluidUnit;
import dev.emi.emi.recipe.EmiTagRecipe;
import dev.emi.emi.runtime.EmiDrawContext;
import dev.emi.emi.runtime.EmiTagKey;
import net.dark.spiritum.Spiritum;
import net.dark.spiritum.block.entity.CandleBlockEntity;
import net.dark.spiritum.client.compat.emi.VatLiquidEmiStack;
import net.dark.spiritum.magic.alchemy.AlchemyRecipe;
import net.dark.spiritum.magic.alchemy.VatLiquid;
import net.dark.spiritum.magic.ritual.rites.Ritual;
import net.dark.spiritum.registry.SpiritumContent;
import net.dark.spiritum.registry.SpiritumRegistries;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.render.state.ItemGuiElementRenderState;
import net.minecraft.client.gui.tooltip.TooltipComponent;
import net.minecraft.client.render.item.KeyedItemRenderState;
import net.minecraft.component.ComponentChanges;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.dynamic.Range;
import org.joml.Matrix3x2f;

import java.util.*;

public class SpiritumEmiPlugin implements EmiPlugin {


    public static final EmiRecipeCategory RITUAL
        = new EmiRecipeCategory(Spiritum.id("ritual"), EmiStack.of(SpiritumContent.RITUAL_PEDESTAL), simplifiedRenderer(190, 150));

    public static final EmiRecipeCategory ALCHEMY
        = new EmiRecipeCategory(Spiritum.id("alchemy"), EmiStack.of(SpiritumContent.ALCHEMY_VAT), simplifiedRenderer(170, 42));

    @Override
    public void initialize(EmiInitRegistry registry) {
        EmiPlugin.super.initialize(registry);

        registry.addRegistryAdapter(EmiRegistryAdapter.simple(
            VatLiquid.class,
            (Registry<VatLiquid>) (Object) SpiritumRegistries.VAT_LIQUID,
            SpiritumEmiPlugin::of)
        );
    }

    @Override
    public void register(EmiRegistry registry) {
        for (Fluid fluid : SpiritumRegistries.VAT_LIQUID.stream().toList()) {
            if (Registries.FLUID.get(SpiritumRegistries.VAT_LIQUID.getId(fluid)) == Fluids.EMPTY && fluid instanceof VatLiquid liquid)
                registry.addEmiStack(of(liquid));
        }

        registry.addCategory(RITUAL);
        registry.addCategory(ALCHEMY);

        registry.addWorkstation(RITUAL, EmiStack.of(SpiritumContent.RITUAL_PEDESTAL));
        registry.addWorkstation(RITUAL, EmiStack.of(SpiritumContent.HEXED_CANDLE));
        registry.addWorkstation(ALCHEMY, EmiStack.of(SpiritumContent.ALCHEMY_VAT));

        for (Ritual ritual : SpiritumRegistries.RITUAL)
            registry.addRecipe(new RitualEmiRecipe(ritual));

        for (RecipeEntry<AlchemyRecipe> recipe : MinecraftClient.getInstance().world.getRecipeManager().getSynchronizedRecipes().getAllOfType(AlchemyRecipe.TYPE))
            registry.addRecipe(new AlchemyEmiRecipe(recipe));

        Comparison potionComparison = Comparison.compareData(stack -> stack.get(DataComponentTypes.POTION_CONTENTS));

        registry.setDefaultComparison(SpiritumContent.ARGENT_NEEDLE, potionComparison);

        EmiPort.getPotionRegistry().forEach(entry -> {
            EmiStack needle = EmiStack.of(SpiritumContent.ARGENT_NEEDLE);
            registry.addRecipe(new EmiCraftingRecipe(List.of(
                needle,
                EmiStack.of(EmiPort.setPotion(Items.POTION.getDefaultStack(), entry))
            ),
                EmiStack.of(EmiPort.setPotion(SpiritumContent.ARGENT_NEEDLE.getDefaultStack(), entry)),
                synthetic("crafting/needle_coating", EmiUtil.subId(EmiPort.getPotionRegistry().getId(entry))),
                true));
        });

        for (EmiTagKey<Fluid> key : EmiTagKey.fromRegistry(Registries.FLUID).toList()) {
            if (new TagEmiIngredient(key.raw(), 1).getEmiStacks().size() > 0)
                registry.addRecipe(new EmiTagRecipe(key.raw()));
        }

        registry.removeRecipes(Spiritum.id("/none"));

        if (!FabricLoader.getInstance().isModLoaded("trickroom"))
            registry.removeRecipes(recipe -> recipe.getOutputs().stream().anyMatch(s-> s.getItemStack().isOf(SpiritumContent.RETROSONUS)));
        registry.removeRecipes(recipe -> recipe.getOutputs().stream().anyMatch(s-> s.getItemStack().isOf(SpiritumContent.EXALTED_INGOT)));
        registry.removeRecipes(recipe -> recipe.getOutputs().stream().anyMatch(s-> s.getItemStack().isOf(SpiritumContent.RETROSONUS_UPGRADE_TEMPLATE)));
    }

    private static Identifier synthetic(String type, String name) {
        return EmiPort.id("emi", "/" + type + "/" + name);
    }


    public static EmiStack of(VatLiquid fluid) {
        return of(fluid, EmiPort.emptyExtraData());
    }
    public static EmiStack of(VatLiquid fluid, long amount) {
        return of(fluid, EmiPort.emptyExtraData(), amount);
    }

    public static EmiStack of(VatLiquid fluid, ComponentChanges componentChanges) {
        return of(fluid, componentChanges, 0);
    }

    public static EmiStack of(VatLiquid fluid, ComponentChanges componentChanges, long amount) {
        if (fluid == Fluids.EMPTY) {
            return EmiStack.EMPTY;
        }
        return new VatLiquidEmiStack(fluid, componentChanges, amount);
    }

    private static EmiRenderable simplifiedRenderer(int u, int v) {
        return (raw, x, y, delta) -> {
            EmiDrawContext context = EmiDrawContext.wrap(raw);
            context.drawTexture(EmiRenderHelper.WIDGETS, x, y, u, v, 16, 16);
        };
    }

    public static class RitualEmiRecipe implements EmiRecipe {
        private final Identifier id;
        private final List<Text> notes;
        private final List<EmiIngredient> input;
        private final List<EmiStack> output;
        private final Map<Integer, Range<Integer>> candles;

        protected final int unique = EmiUtil.RANDOM.nextInt();

        public RitualEmiRecipe(Ritual recipe) {
            this.id = Identifier.of(recipe.id().getNamespace(),"/"+recipe.id().getPath());
            this.notes = notes(recipe);
            this.input = recipe.offerings().entrySet().stream()
                .map(entry ->
                    EmiIngredient.of(Collections.singletonList(EmiStack.of(entry.getKey().getMatchingItems().findAny()
                        .map(e -> e.value().getDefaultStack()).orElse(ItemStack.EMPTY), entry.getValue()).setRemainder(
                        EmiStack.of(Ritual.getRemainder(entry.getKey().getMatchingItems().findAny()
                            .map(e->e.value().getDefaultStack()).orElse(ItemStack.EMPTY))))
                    ))).toList();

            this.output = List.of(EmiStack.of(recipe.result()));

            this.candles = recipe.candles();
        }

        public static List<Text> notes(Ritual rite) {
            List<Text> notes = new ArrayList<>();
            var ordinary = rite.candles().getOrDefault(4,new Range<>(0));
            var ownerCandles = rite.candles().getOrDefault(5,new Range<>(0));
            if (ownerCandles.minInclusive() == ownerCandles.maxInclusive()
                && ownerCandles.minInclusive() != 0
            )
                notes.add(Text.translatable("viewer.spiritum.bound_candles", ordinary.minInclusive(),ownerCandles.minInclusive()));
            else if (ownerCandles.maxInclusive()>0)
                notes.add(Text.translatable("viewer.spiritum.optional_candles", ordinary.minInclusive(),ownerCandles.minInclusive(),ownerCandles.maxInclusive()));
            else notes.add(Text.translatable("viewer.spiritum.candles", ordinary.minInclusive()));
            notes.add(
                Text.translatable(
                    rite.persistent()
                        ? "viewer.spiritum.persistent"
                        : "viewer.spiritum.instant"));
            notes.add(Text.translatable("viewer.spiritum.effect." + rite.id().getPath()));
            if (rite.id().getPath().endsWith("_binding"))
                notes.add(Text.translatable("viewer.spiritum.binding_return"));
            else if (rite.id().getPath().equals("withering"))
                notes.add(Text.translatable("viewer.spiritum.bound_protection"));
            return notes;
        }

        @Override
        public EmiRecipeCategory getCategory() {
            return RITUAL;
        }

        @Override
        public Identifier getId() {
            return id;
        }

        @Override
        public List<EmiIngredient> getInputs() {
            var inputs = new ArrayList<>(input);
            inputs.addAll(candles.entrySet().stream().map(s ->
                EmiIngredient.of(Ingredient.ofItem(CandleBlockEntity.getFlameItem(s.getKey())))).toList()
            );
            return inputs;
        }

        @Override
        public List<EmiStack> getOutputs() {
            return output;
        }

        @Override
        public int getDisplayWidth() {
            return 190;
        }

        @Override
        public int getDisplayHeight() {
            return 150;
        }

        @Override
        public void addWidgets(WidgetHolder widgets) {
            var font = MinecraftClient.getInstance().textRenderer;
            widgets.addText(Text.translatable(id.toTranslationKey("ritual").replace("/","")),
                2, 2, 0xffFFFFFF, true);

            for (int i = 0; i < input.size(); i++)
                widgets.addSlot(input.get(i), 4 + (i % 4) * 24, 12+(i / 4) * 24).drawBack(false);

            var length = 190-24;

            int i = 0;
            for (var entry : candles.entrySet()) {
                var stack = CandleBlockEntity.getFlameItem(entry.getKey()).getDefaultStack();
                if (stack.isOf(SpiritumContent.SPIRIT_GEM)) {
                    NbtComponent.set(
                        DataComponentTypes.CUSTOM_DATA,
                        stack,
                        nbt -> {
                            nbt.putString("SpiritumPlayer", UUID.randomUUID().toString());
                            nbt.putString("SpiritumPlayerName", "Desired Player");
                        });
                    stack.set(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, true);
                }

                for (int j = 0; j < entry.getValue().maxInclusive(); j++) {
                    int finalJ = j;
                    int x = 4 + Math.round(i * length / (7f));
                    widgets.add(new CandleWidget(x - 3, 54));
                    if (entry.getValue().minInclusive() != entry.getValue().maxInclusive())
                        widgets.addGeneratedSlot((r) ->
                                r.nextInt(entry.getValue().minInclusive(), entry.getValue().maxInclusive() + 1) > finalJ ?
                                    EmiStack.of(stack) :
                                    EmiStack.EMPTY
                            , unique, x, 46).drawBack(false);
                    else
                        widgets.addSlot(EmiStack.of(stack), x, 46).drawBack(false);
                    i++;
                }
            }


            if (output.stream().noneMatch(EmiStack::isEmpty)) {
                widgets.addTexture(EmiTexture.EMPTY_ARROW, Math.round(24*5), 24);
                widgets.addSlot(output.getFirst(), Math.round(24*6.5f), 20).large(true).recipeContext(this);
            }else
                widgets.addSlot(EmiStack.EMPTY, Math.round(24*6.5f), 20).drawBack(false).recipeContext(this);

            int y = 76;
            for (Text note : notes) {
                for (var line : font.wrapLines(note, 186)) {
                    widgets.addText(line, 2, y, 0xff555555, false);
                    y += 10;
                }
            }
        }
        public static class CandleWidget extends Widget {

            private final int x;
            private final int y;

            public CandleWidget(int x, int y) {
                super();
                this.x = x;
                this.y = y;
            }

            private static void drawCandle(int x, int y, DrawContext draw) {
                var stack = SpiritumContent.HEXED_CANDLE.asItem().getDefaultStack();
                if (!stack.isEmpty()) {
                    KeyedItemRenderState keyedItemRenderState = new KeyedItemRenderState();
                    MinecraftClient.getInstance().getItemModelManager().clearAndUpdate(keyedItemRenderState, stack, ItemDisplayContext.GUI,
                        MinecraftClient.getInstance().world,
                        MinecraftClient.getInstance().player,
                        0
                    );

                    try {
                        draw.state.addItem(new ItemGuiElementRenderState(stack.getItem().getName().toString(),
                            new Matrix3x2f(draw.getMatrices()).scale(1.5f), keyedItemRenderState, (int) Math.floor(x / 1.5f), Math.round(y / 1.5f), draw.scissorStack.peekLast()));
                    } catch (Throwable throwable) {
                        CrashReport crashReport = CrashReport.create(throwable, "Rendering item");
                        CrashReportSection crashReportSection = crashReport.addElement("Item being rendered");
                        crashReportSection.add("Item Type", () -> String.valueOf(stack.getItem()));
                        crashReportSection.add("Item Components", () -> String.valueOf(stack.getComponents()));
                        crashReportSection.add("Item Foil", () -> String.valueOf(stack.hasGlint()));
                        throw new CrashException(crashReport);
                    }
                }
            }

            @Override
            public Bounds getBounds() {
                int size = Math.round(16*1.5f);
                return new Bounds(this.x,this.y,this.x+size,this.y+size);
            }

            @Override
            public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
                drawCandle(this.x, this.y, context);
            }
        }
    }

    public static class AlchemyEmiRecipe implements EmiRecipe {
        private final Identifier id;
        private final int time;
        private final List<EmiIngredient> input;
        private final List<EmiStack> output;
        private final List<EmiStack> liquids;

        public AlchemyEmiRecipe(RecipeEntry<AlchemyRecipe> recipe) {
            this.id = recipe.id().getValue();
            this.time = recipe.value().duration();
            this.input = recipe.value().ingredients().entrySet().stream()
                .map(entry -> EmiIngredient.of(entry.getKey(),entry.getValue()))
                .toList();

            this.output = List.of((EmiStack) recipe.value().result().map(EmiStack::of, VatLiquidEmiStack::of));

            this.liquids = List.of(
                recipe.value().fluid() instanceof VatLiquid vatLiquid ?
                new VatLiquidEmiStack(vatLiquid,ComponentChanges.EMPTY,FluidUnit.BUCKET) :
                EmiStack.of(recipe.value().fluid(), FluidUnit.BUCKET)
            );
        }

        @Override
        public EmiRecipeCategory getCategory() {
            return ALCHEMY;
        }

        @Override
        public Identifier getId() {
            return id;
        }

        @Override
        public List<EmiIngredient> getInputs() {
            var inputs = new ArrayList<>(input);
            inputs.addAll(liquids);
            return inputs;
        }

        @Override
        public List<EmiStack> getOutputs() {
            return output;
        }

        @Override
        public int getDisplayWidth() {
            return 170;
        }

        @Override
        public int getDisplayHeight() {
            return 42;
        }

        @Override
        public void addWidgets(WidgetHolder widgets) {
            for (int i = 0; i < input.size(); i++)
                widgets.addSlot(input.get(i), 4 + (i % 4) * 24, 0).drawBack(false);

            for (int i = 0; i < liquids.size(); i++)
                widgets.addSlot(liquids.get(i), 4 + (i % 4) * 24, 24).drawBack(false);

            widgets.addFillingArrow(100,12,50 * time).tooltip((mx, my) ->
                List.of(TooltipComponent.of(EmiPort.ordered(EmiPort.translatable("emi.cooking.time", time / 20f))))
            );
            widgets.addSlot(output.getFirst(), 140, 8).large(true).recipeContext(this);
        }
    }
}
