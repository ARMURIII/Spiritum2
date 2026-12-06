package net.dark.spiritum.registry;

import net.dark.spiritum.Spiritum;
import net.dark.spiritum.block.AlchemyVatBlock;
import net.dark.spiritum.block.HexedCandleBlock;
import net.dark.spiritum.block.HexingTableBlock;
import net.dark.spiritum.block.PedestalBlock;
import net.dark.spiritum.block.entity.CandleBlockEntity;
import net.dark.spiritum.block.entity.HexingTableBlockEntity;
import net.dark.spiritum.block.entity.PedestalBlockEntity;
import net.dark.spiritum.block.entity.VatBlockEntity;
import net.dark.spiritum.item.*;
import net.dark.spiritum.magic.ritual.rites.Ritual;
import net.dark.spiritum.recipe.NeedleCoatingRecipe;
import net.fabricmc.fabric.api.item.v1.ComponentTooltipAppenderRegistry;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.block.*;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.item.SmithingTemplateItem;
import net.minecraft.potion.Potion;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;

@SuppressWarnings("unused")
public final class SpiritumContent {
    public static final List<Item> ITEMS = new ArrayList<>();

    public static Identifier id(String name) {
        return Identifier.of(Spiritum.MOD_ID, name);
    }

    private static AbstractBlock.Settings settings(String name, Block copy) {
        return AbstractBlock.Settings.copy(copy)
                .registryKey(RegistryKey.of(RegistryKeys.BLOCK, id(name)));
    }

    private static <T extends Block> T block(String name, T block) {
        Registry.register(Registries.BLOCK, id(name), block);
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, id(name));
        Item item =
                Registry.register(
                        Registries.ITEM,
                        key,
                        new BlockItem(
                                block,
                                new Item.Settings()
                                        .registryKey(key)
                                        .useBlockPrefixedTranslationKey()));
        ITEMS.add(item);
        return block;
    }

    private static Item item(String name) {
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, id(name));
        Item item =
                Registry.register(
                        Registries.ITEM, key, new Item(new Item.Settings().registryKey(key)));
        ITEMS.add(item);
        return item;
    }

    public static final Block HEXSTONE =
            block("hexstone", new Block(settings("hexstone", Blocks.CALCITE).strength(1.5f)));

    public static final Block ARGENT_BLOCK =
            block("argent_block", new Block(settings("argent_block", Blocks.IRON_BLOCK).mapColor(MapColor.BRIGHT_TEAL)));

    public static final Block POLISHED_HEXSTONE =
            block(
                    "polished_hexstone",
                    new Block(settings("polished_hexstone", Blocks.CALCITE).strength(1.5f)));
    public static final Block HEXSTONE_BRICKS =
            block(
                    "hexstone_bricks",
                    new Block(settings("hexstone_bricks", Blocks.CALCITE).strength(1.5f)));
    public static final Block HEXSTONE_STAIRS = stairs("hexstone_stairs", HEXSTONE);
    public static final Block HEXSTONE_SLAB = slab("hexstone_slab", HEXSTONE);
    public static final Block HEXSTONE_WALL = wall("hexstone_wall", HEXSTONE);
    public static final Block POLISHED_HEXSTONE_STAIRS =
            stairs("polished_hexstone_stairs", POLISHED_HEXSTONE);
    public static final Block POLISHED_HEXSTONE_SLAB =
            slab("polished_hexstone_slab", POLISHED_HEXSTONE);
    public static final Block POLISHED_HEXSTONE_WALL =
            wall("polished_hexstone_wall", POLISHED_HEXSTONE);
    public static final Block HEXSTONE_BRICK_STAIRS =
            stairs("hexstone_brick_stairs", HEXSTONE_BRICKS);
    public static final Block HEXSTONE_BRICK_SLAB = slab("hexstone_brick_slab", HEXSTONE_BRICKS);
    public static final Block HEXSTONE_BRICK_WALL = wall("hexstone_brick_wall", HEXSTONE_BRICKS);

    private static Block stairs(String name, Block base) {
        return block(name, new StairsBlock(base.getDefaultState(), settings(name, base)));
    }

    private static Block slab(String name, Block base) {
        return block(name, new SlabBlock(settings(name, base)));
    }

    private static Block wall(String name, Block base) {
        return block(name, new WallBlock(settings(name, base)));
    }

    public static final HexedCandleBlock HEXED_CANDLE =
            block(
                    "hexed_candle",
                    new HexedCandleBlock(
                            settings("hexed_candle", Blocks.CANDLE)
                                    .luminance(
                                            s ->
                                                    s.get(HexedCandleBlock.FLAME) == 0
                                                            ? 0
                                                            : s.get(HexedCandleBlock.FLAME) == 5
                                                                    ? 15
                                                                    : 9)));
    public static final PedestalBlock RITUAL_PEDESTAL =
            block(
                    "ritual_pedestal",
                    new PedestalBlock(settings("ritual_pedestal", Blocks.STONE).strength(2.5f)));
    public static final HexingTableBlock HEXING_TABLE =
            block(
                    "hexing_table",
                    new HexingTableBlock(settings("hexing_table", Blocks.STONE).strength(2.5f)));
    public static final AlchemyVatBlock ALCHEMY_VAT =
            block(
                    "alchemy_vat",
                    new AlchemyVatBlock(
                            settings("alchemy_vat", Blocks.CAULDRON)
                                    .strength(2.5f)));
    public static final Item SPIRIT_FRAGMENT = item("spirit_fragment");
    public static final Item ARGENT_NUGGET = item("argent_nugget");
    public static final Item ARGENT_INGOT = item("argent_ingot");
    public static final Item SPIRIT_GEM =
            custom("spirit_gem", SpiritGemItem::new, new Item.Settings());
    public static final Item LIVING_FLESH = item("living_flesh");
    public static final Item HEX_ASH = item("hex_ash");
    public static final Item CALX_OF_HADES = item("calx_of_hades");
    public static final Item BALM_BOTTLE = custom("balm_bottle", BalmBottleItem::new, new Item.Settings());
    public static final Item VOODOO_POPPET =
            custom("voodoo_poppet", PoppetItem::new, new Item.Settings().maxDamage(6));
    public static final Item SENTINEL =
            custom("sentinel", SentinelItem::new, new Item.Settings().maxCount(1));
    public static final Item ARGENT_NEEDLE =
            custom("argent_needle", ArgentNeedleItem::new, new Item.Settings().maxCount(16));
    public static final Item HEXBLADE = hexblade();
    public static final Item TUNED_BLADE =
            custom(
                    "tuned_blade",
                    TunedBladeItem::new,
                    new Item.Settings()
                            .sword(SpiritumToolMaterials.TUNED_BLADE, 3.5f, -2.6f)
                            .attributeModifiers(
                                    AttributeModifiersComponent.builder()
                                            .add(
                                                    EntityAttributes.ATTACK_DAMAGE,
                                                    new net.minecraft.entity.attribute
                                                            .EntityAttributeModifier(
                                                            Item.BASE_ATTACK_DAMAGE_MODIFIER_ID,
                                                            SpiritumToolMaterials.TUNED_BLADE
                                                                            .attackDamageBonus()
                                                                    + 3.5,
                                                            EntityAttributeModifier.Operation
                                                                    .ADD_VALUE),
                                                    AttributeModifierSlot.MAINHAND)
                                            .add(
                                                    EntityAttributes.ATTACK_SPEED,
                                                    new net.minecraft.entity.attribute
                                                            .EntityAttributeModifier(
                                                            Item.BASE_ATTACK_SPEED_MODIFIER_ID,
                                                            -2.6,
                                                            EntityAttributeModifier.Operation
                                                                    .ADD_VALUE),
                                                    AttributeModifierSlot.MAINHAND)
                                            .add(
                                                    EntityAttributes.ENTITY_INTERACTION_RANGE,
                                                    new net.minecraft.entity.attribute
                                                            .EntityAttributeModifier(
                                                            id("tuned_blade_reach"),
                                                            .5,
                                                            EntityAttributeModifier.Operation
                                                                    .ADD_VALUE),
                                                    AttributeModifierSlot.MAINHAND)
                                            .build())
                            .fireproof());
    public static final Item EXALTED_INGOT = item("exalted_ingot");
    public static final Item RETROSONUS_UPGRADE_TEMPLATE =
            custom(
                    "retrosonus_upgrade_smithing_template",
                    settings ->
                            new SmithingTemplateItem(
                                    Text.translatable("item.spiritum.tuned_blade").formatted(Formatting.BLUE),
                                    Text.translatable("item.spiritum.exalted_ingot").formatted(Formatting.BLUE),
                                    Text.translatable("item.spiritum.retrosonus_upgrade.base_slot"),
                                    Text.translatable(
                                            "item.spiritum.retrosonus_upgrade.addition_slot"),
                                    java.util.List.of(),
                                    java.util.List.of(),
                                    settings),
                    new Item.Settings().rarity(net.minecraft.util.Rarity.RARE));
    public static final Item RETROSONUS = FabricLoader.getInstance().isModLoaded("trickroom") ? Items.AIR :
            custom(
                    "retrosonus",
                    RetrosonusItem::new,
                    new Item.Settings()
                            .sword(SpiritumToolMaterials.TUNED_BLADE, 4, -2.6f)
                            .attributeModifiers(
                                    AttributeModifiersComponent.builder()
                                            .add(
                                                    EntityAttributes.ATTACK_DAMAGE,
                                                    new EntityAttributeModifier(
                                                            Item.BASE_ATTACK_DAMAGE_MODIFIER_ID,
                                                            8,
                                                            EntityAttributeModifier.Operation
                                                                    .ADD_VALUE),
                                                    AttributeModifierSlot.MAINHAND)
                                            .add(
                                                    EntityAttributes.ATTACK_SPEED,
                                                    new EntityAttributeModifier(
                                                            Item.BASE_ATTACK_SPEED_MODIFIER_ID,
                                                            -2.6,
                                                            EntityAttributeModifier.Operation
                                                                    .ADD_VALUE),
                                                    AttributeModifierSlot.MAINHAND)
                                            .add(
                                                    EntityAttributes.ENTITY_INTERACTION_RANGE,
                                                    new EntityAttributeModifier(
                                                            id("retrosonus_reach"),
                                                            .5,
                                                            EntityAttributeModifier.Operation
                                                                    .ADD_VALUE),
                                                    AttributeModifierSlot.MAINHAND)
                                            .build())
                            .fireproof());
    public static final Item BOTTLE_OF_HADES =
            custom("bottle_of_hades", BottleOfHadesItem::new, new Item.Settings().maxCount(1));

    public static final Item RITUAL_SCROLL =
            custom("ritual_scroll", RitualScrollItem::new, new Item.Settings().maxCount(16));

    public static final Item SUMMONERS_RING =
            custom("summoners_ring", RingItem::new, new Item.Settings().maxCount(1));
    public static final Item SOULBIND_RING =
            custom("soulbind_ring", SoulbindRingItem::new, new Item.Settings().maxCount(1));
    public static final Item WARDING_RING =
            custom("warding_ring", RingItem::new, new Item.Settings().maxCount(1));

    public static final ComponentType<Identifier> STORED_RITUAL = Registry.register(
        Registries.DATA_COMPONENT_TYPE,
        Spiritum.id("stored_ritual"),
        ComponentType.<Identifier>builder().codec(Identifier.CODEC).packetCodec(Identifier.PACKET_CODEC).build()
    );

    public static final ComponentType<List<UUID>> BOUNDED_PLAYERS = Registry.register(
        Registries.DATA_COMPONENT_TYPE,
        Spiritum.id("bounded_players"),
        ComponentType.<List<UUID>>builder().codec(Uuids.INT_STREAM_CODEC.listOf().orElse(List.of())).build()
    );

    public static final ComponentType<ItemEnchantmentsComponent> HEXED_ENCHANTMENTS = Registry.register(
        Registries.DATA_COMPONENT_TYPE,
        Spiritum.id("hexed_enchantments"),
        ComponentType.<ItemEnchantmentsComponent>builder().codec(ItemEnchantmentsComponent.CODEC).packetCodec(ItemEnchantmentsComponent.PACKET_CODEC).cache().build()
    );

    private static Item hexblade() {
        var key = RegistryKey.of(RegistryKeys.ITEM, id("hexblade"));
        Item item =
                Registry.register(
                        Registries.ITEM,
                        key,
                        new GemSocketItem(
                                new Item.Settings()
                                        .registryKey(key)
                                        .sword(SpiritumToolMaterials.HEXBLADE, 3.0f, -2.4f)){
                            @Override
                            protected SoundEvent placeSound() {
                                return SoundEvents.BLOCK_IRON_PLACE;
                            }

                            @Override
                            protected SoundEvent removeSound() {
                                return SoundEvents.BLOCK_IRON_BREAK;
                            }
                        });
        ITEMS.add(item);
        return item;
    }

    public static final BlockEntityType<CandleBlockEntity> CANDLE_ENTITY =
            Registry.register(
                    Registries.BLOCK_ENTITY_TYPE,
                    id("hexed_candle"),
                    FabricBlockEntityTypeBuilder.create(CandleBlockEntity::new, HEXED_CANDLE)
                            .build());
    public static final BlockEntityType<PedestalBlockEntity> PEDESTAL_ENTITY =
            Registry.register(
                    Registries.BLOCK_ENTITY_TYPE,
                    id("ritual_pedestal"),
                    FabricBlockEntityTypeBuilder.create(PedestalBlockEntity::new, RITUAL_PEDESTAL)
                            .build());
    public static final BlockEntityType<HexingTableBlockEntity> HEXING_ENTITY =
            Registry.register(
                    Registries.BLOCK_ENTITY_TYPE,
                    id("hexing_table"),
                    FabricBlockEntityTypeBuilder.create(HexingTableBlockEntity::new, HEXING_TABLE)
                            .build());
    public static final BlockEntityType<VatBlockEntity> VAT_ENTITY =
            Registry.register(
                    Registries.BLOCK_ENTITY_TYPE,
                    id("alchemy_vat"),
                    FabricBlockEntityTypeBuilder.create(VatBlockEntity::new, ALCHEMY_VAT).build());

    public static void initialize() {
        NeedleCoatingRecipe.initialize();

        ComponentTooltipAppenderRegistry.addLast(HEXED_ENCHANTMENTS);

        Registry.register(
            Registries.ITEM_GROUP,
            id("spiritum"),
            FabricItemGroup.builder()
                .displayName(Text.translatable("itemGroup.spiritum"))
                .icon(SPIRIT_GEM::getDefaultStack)
                .entries((context, entries) -> {
                    entries.add(HEXSTONE);
                    entries.add(HEXSTONE_STAIRS);
                    entries.add(HEXSTONE_SLAB);
                    entries.add(HEXSTONE_WALL);
                    entries.add(POLISHED_HEXSTONE);
                    entries.add(POLISHED_HEXSTONE_STAIRS);
                    entries.add(POLISHED_HEXSTONE_SLAB);
                    entries.add(POLISHED_HEXSTONE_WALL);
                    entries.add(HEXSTONE_BRICKS);
                    entries.add(HEXSTONE_BRICK_STAIRS);
                    entries.add(HEXSTONE_BRICK_SLAB);
                    entries.add(HEXSTONE_BRICK_WALL);
                    entries.add(HEXED_CANDLE);
                    entries.add(RITUAL_PEDESTAL);
                    entries.add(SPIRIT_FRAGMENT);
                    entries.add(SPIRIT_GEM);
                    entries.add(HEX_ASH);
                    entries.add(SOULBIND_RING);
                    entries.add(ARGENT_BLOCK);
                    entries.add(ARGENT_INGOT);
                    entries.add(ARGENT_NUGGET);
                    entries.add(ALCHEMY_VAT);
                    entries.add(SENTINEL);
                    entries.add(HEXBLADE);
                    entries.add(WARDING_RING);
                    entries.add(LIVING_FLESH);
                    entries.add(VOODOO_POPPET);
                    entries.add(CALX_OF_HADES);
                    entries.add(BOTTLE_OF_HADES);
                    entries.add(TUNED_BLADE);
                    entries.add(SUMMONERS_RING);
                    if (FabricLoader.getInstance().isDevelopmentEnvironment()) {
                        entries.add(EXALTED_INGOT);
                        entries.add(RETROSONUS_UPGRADE_TEMPLATE);
                        entries.add(RETROSONUS);
                    }
                    //entries.add(HEXING_TABLE);
                    entries.add(RITUAL_SCROLL);
                    for (Ritual ritual : SpiritumRegistries.RITUAL) {
                        if (!RitualScrollItem.validRitual(ritual)) continue;

                        var scroll = RITUAL_SCROLL.getDefaultStack();
                        scroll.set(STORED_RITUAL,ritual.id());
                        scroll.set(DataComponentTypes.MAX_STACK_SIZE,1);
                        if (MinecraftClient.getInstance() != null && MinecraftClient.getInstance().player != null)
                            scroll.set(BOUNDED_PLAYERS,List.of(MinecraftClient.getInstance().player.getUuid()));
                        entries.add(scroll);
                    }
                }
            ).build()
        );
        Registry.register(
            Registries.ITEM_GROUP,
            id("spiritum_needles"),
            FabricItemGroup.builder()
                .displayName(Text.translatable("itemGroup.needles"))
                .icon(ARGENT_NEEDLE::getDefaultStack)
                .entries((context, entries) -> {
                    entries.add(ARGENT_NEEDLE);
                       for (Potion potion : Registries.POTION) {
                           var needle = ARGENT_NEEDLE.getDefaultStack();
                           needle.set(
                               DataComponentTypes.POTION_CONTENTS, PotionContentsComponent.DEFAULT.with(Registries.POTION.getEntry(potion))
                           );
                           needle.set(DataComponentTypes.POTION_DURATION_SCALE, .25f);
                           entries.add(needle);
                       }
                }
            ).build()
        );
    }

    private static Item custom(
            String name, Function<Item.Settings, Item> factory, Item.Settings settings) {
        var key = RegistryKey.of(RegistryKeys.ITEM, id(name));
        Item item =
                Registry.register(Registries.ITEM, key, factory.apply(settings.registryKey(key)));
        ITEMS.add(item);
        return item;
    }

    private SpiritumContent() {}
}
