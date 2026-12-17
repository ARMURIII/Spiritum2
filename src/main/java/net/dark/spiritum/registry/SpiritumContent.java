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
import net.fabricmc.fabric.api.item.v1.ItemComponentTooltipProviderRegistry;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Registry;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SmithingTemplateItem;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;

@SuppressWarnings("unused")
public final class SpiritumContent {
    public static final List<Item> ITEMS = new ArrayList<>();

    public static Identifier id(String name) {
        return Identifier.fromNamespaceAndPath(Spiritum.MOD_ID, name);
    }

    private static BlockBehaviour.Properties settings(String name, Block copy) {
        return BlockBehaviour.Properties.ofFullCopy(copy)
                .setId(ResourceKey.create(Registries.BLOCK, id(name)));
    }

    private static <T extends Block> T block(String name, T block) {
        Registry.register(BuiltInRegistries.BLOCK, id(name), block);
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id(name));
        Item item =
                Registry.register(
                        BuiltInRegistries.ITEM,
                        key,
                        new BlockItem(
                                block,
                                new Item.Properties()
                                        .setId(key)
                                        .useBlockDescriptionPrefix()));
        ITEMS.add(item);
        return block;
    }

    private static Item item(String name) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id(name));
        Item item =
                Registry.register(
                        BuiltInRegistries.ITEM, key, new Item(new Item.Properties().setId(key)));
        ITEMS.add(item);
        return item;
    }

    public static final Block HEXSTONE =
            block("hexstone", new Block(settings("hexstone", Blocks.CALCITE).strength(1.5f)));

    public static final Block ARGENT_BLOCK =
            block("argent_block", new Block(settings("argent_block", Blocks.IRON_BLOCK).mapColor(MapColor.WARPED_WART_BLOCK)));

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
        return block(name, new StairBlock(base.defaultBlockState(), settings(name, base)));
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
                                    .lightLevel(
                                            s ->
                                                    s.getValue(HexedCandleBlock.FLAME) == 0
                                                            ? 0
                                                            : s.getValue(HexedCandleBlock.FLAME) == 5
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
            custom("spirit_gem", SpiritGemItem::new, new Item.Properties());
    public static final Item LIVING_FLESH = item("living_flesh");
    public static final Item HEX_ASH = item("hex_ash");
    public static final Item CALX_OF_HADES = item("calx_of_hades");
    public static final Item BALM_BOTTLE = custom("balm_bottle", BalmBottleItem::new, new Item.Properties());
    public static final Item VOODOO_POPPET =
            custom("voodoo_poppet", PoppetItem::new, new Item.Properties().durability(6));
    public static final Item SENTINEL =
            custom("sentinel", SentinelItem::new, new Item.Properties().stacksTo(1));
    public static final Item ARGENT_NEEDLE =
            custom("argent_needle", ArgentNeedleItem::new, new Item.Properties().stacksTo(16));
    public static final Item HEXBLADE = hexblade();
    public static final Item TUNING_BLADE =
            custom(
                    "tuned_blade",
                    TunedBladeItem::new,
                    new Item.Properties()
                            .sword(SpiritumToolMaterials.TUNED_BLADE, 3f, -2.6f)
                            .attributes(
                                    ItemAttributeModifiers.builder()
                                            .add(
                                                    Attributes.ATTACK_DAMAGE,
                                                    new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                                                            Item.BASE_ATTACK_DAMAGE_ID,
                                                            SpiritumToolMaterials.TUNED_BLADE
                                                                            .attackDamageBonus()
                                                                    + 3,
                                                            AttributeModifier.Operation
                                                                    .ADD_VALUE),
                                                    EquipmentSlotGroup.MAINHAND)
                                            .add(
                                                    Attributes.ATTACK_SPEED,
                                                    new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                                                            Item.BASE_ATTACK_SPEED_ID,
                                                            -2.6,
                                                            AttributeModifier.Operation
                                                                    .ADD_VALUE),
                                                    EquipmentSlotGroup.MAINHAND)
                                            .add(
                                                    Attributes.ENTITY_INTERACTION_RANGE,
                                                    new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                                                            id("tuned_blade_reach"),
                                                            .5,
                                                            AttributeModifier.Operation
                                                                    .ADD_VALUE),
                                                    EquipmentSlotGroup.MAINHAND)
                                            .build())
                            .fireResistant());
    public static final Item EXALTED_INGOT = item("exalted_ingot");
    public static final Item RETROSONUS_UPGRADE_TEMPLATE =
            custom(
                    "retrosonus_upgrade_smithing_template",
                    settings ->
                            new SmithingTemplateItem(
                                    Component.translatable("item.spiritum.tuned_blade").withStyle(ChatFormatting.BLUE),
                                    Component.translatable("item.spiritum.exalted_ingot").withStyle(ChatFormatting.BLUE),
                                    Component.translatable("item.spiritum.retrosonus_upgrade.base_slot"),
                                    Component.translatable(
                                            "item.spiritum.retrosonus_upgrade.addition_slot"),
                                    java.util.List.of(),
                                    java.util.List.of(),
                                    settings),
                    new Item.Properties().rarity(net.minecraft.world.item.Rarity.RARE));
    public static final Item RETROSONUS = FabricLoader.getInstance().isModLoaded("trickroom") ? Items.AIR :
            custom(
                    "retrosonus",
                    RetrosonusItem::new,
                    new Item.Properties()
                            .sword(SpiritumToolMaterials.TUNED_BLADE, 3.5f, -2.6f)
                            .attributes(
                                    ItemAttributeModifiers.builder()
                                            .add(
                                                    Attributes.ATTACK_DAMAGE,
                                                    new AttributeModifier(
                                                            Item.BASE_ATTACK_DAMAGE_ID,
                                                            7.5,
                                                            AttributeModifier.Operation
                                                                    .ADD_VALUE),
                                                    EquipmentSlotGroup.MAINHAND)
                                            .add(
                                                    Attributes.ATTACK_SPEED,
                                                    new AttributeModifier(
                                                            Item.BASE_ATTACK_SPEED_ID,
                                                            -2.6,
                                                            AttributeModifier.Operation
                                                                    .ADD_VALUE),
                                                    EquipmentSlotGroup.MAINHAND)
                                            .add(
                                                    Attributes.ENTITY_INTERACTION_RANGE,
                                                    new AttributeModifier(
                                                            id("retrosonus_reach"),
                                                            .5,
                                                            AttributeModifier.Operation
                                                                    .ADD_VALUE),
                                                    EquipmentSlotGroup.MAINHAND)
                                            .build())
                            .fireResistant());
    public static final Item BOTTLE_OF_HADES =
            custom("bottle_of_hades", BottleOfHadesItem::new, new Item.Properties().stacksTo(1));

    public static final Item RITUAL_SCROLL =
            custom("ritual_scroll", RitualScrollItem::new, new Item.Properties().stacksTo(16));

    public static final Item SUMMONERS_RING =
            custom("summoners_ring", RingItem::new, new Item.Properties().stacksTo(1));
    public static final Item SOULBIND_RING =
            custom("soulbind_ring", SoulbindRingItem::new, new Item.Properties().stacksTo(1));
    public static final Item WARDING_RING =
            custom("warding_ring", RingItem::new, new Item.Properties().stacksTo(1));

    public static final DataComponentType<Identifier> STORED_RITUAL = Registry.register(
        BuiltInRegistries.DATA_COMPONENT_TYPE,
        Spiritum.id("stored_ritual"),
        DataComponentType.<Identifier>builder().persistent(Identifier.CODEC).networkSynchronized(Identifier.STREAM_CODEC).build()
    );

    public static final DataComponentType<List<UUID>> BOUNDED_PLAYERS = Registry.register(
        BuiltInRegistries.DATA_COMPONENT_TYPE,
        Spiritum.id("bounded_players"),
        DataComponentType.<List<UUID>>builder().persistent(UUIDUtil.CODEC.listOf().orElse(List.of())).build()
    );

    public static final DataComponentType<ItemEnchantments> HEXED_ENCHANTMENTS = Registry.register(
        BuiltInRegistries.DATA_COMPONENT_TYPE,
        Spiritum.id("hexed_enchantments"),
        DataComponentType.<ItemEnchantments>builder().persistent(ItemEnchantments.CODEC).networkSynchronized(ItemEnchantments.STREAM_CODEC).cacheEncoding().build()
    );

    private static Item hexblade() {
        var key = ResourceKey.create(Registries.ITEM, id("hexblade"));
        Item item =
                Registry.register(
                        BuiltInRegistries.ITEM,
                        key,
                        new GemSocketItem(
                                new Item.Properties()
                                        .setId(key)
                                        .sword(SpiritumToolMaterials.HEXBLADE, 3.0f, -2.4f)){
                            @Override
                            protected SoundEvent placeSound() {
                                return SoundEvents.IRON.placeSound().get().value();
                            }

                            @Override
                            protected SoundEvent removeSound() {
                                return SoundEvents.IRON.breakSound().get().value();
                            }
                        });
        ITEMS.add(item);
        return item;
    }

    public static final BlockEntityType<CandleBlockEntity> CANDLE_ENTITY =
            Registry.register(
                    BuiltInRegistries.BLOCK_ENTITY_TYPE,
                    id("hexed_candle"),
                    FabricBlockEntityTypeBuilder.create(CandleBlockEntity::new, HEXED_CANDLE)
                            .build());
    public static final BlockEntityType<PedestalBlockEntity> PEDESTAL_ENTITY =
            Registry.register(
                    BuiltInRegistries.BLOCK_ENTITY_TYPE,
                    id("ritual_pedestal"),
                    FabricBlockEntityTypeBuilder.create(PedestalBlockEntity::new, RITUAL_PEDESTAL)
                            .build());
    public static final BlockEntityType<HexingTableBlockEntity> HEXING_ENTITY =
            Registry.register(
                    BuiltInRegistries.BLOCK_ENTITY_TYPE,
                    id("hexing_table"),
                    FabricBlockEntityTypeBuilder.create(HexingTableBlockEntity::new, HEXING_TABLE)
                            .build());
    public static final BlockEntityType<VatBlockEntity> VAT_ENTITY =
            Registry.register(
                    BuiltInRegistries.BLOCK_ENTITY_TYPE,
                    id("alchemy_vat"),
                    FabricBlockEntityTypeBuilder.create(VatBlockEntity::new, ALCHEMY_VAT).build());

    public static void initialize() {
        NeedleCoatingRecipe.initialize();

        ItemComponentTooltipProviderRegistry.addLast(HEXED_ENCHANTMENTS);

        Registry.register(
            BuiltInRegistries.CREATIVE_MODE_TAB,
            id("spiritum"),
            FabricCreativeModeTab.builder()
                .title(Component.translatable("itemGroup.spiritum"))
                .icon(SPIRIT_GEM::getDefaultInstance)
                .displayItems((context, entries) -> {
                    entries.accept(HEXSTONE);
                    entries.accept(HEXSTONE_STAIRS);
                    entries.accept(HEXSTONE_SLAB);
                    entries.accept(HEXSTONE_WALL);
                    entries.accept(POLISHED_HEXSTONE);
                    entries.accept(POLISHED_HEXSTONE_STAIRS);
                    entries.accept(POLISHED_HEXSTONE_SLAB);
                    entries.accept(POLISHED_HEXSTONE_WALL);
                    entries.accept(HEXSTONE_BRICKS);
                    entries.accept(HEXSTONE_BRICK_STAIRS);
                    entries.accept(HEXSTONE_BRICK_SLAB);
                    entries.accept(HEXSTONE_BRICK_WALL);
                    entries.accept(HEXED_CANDLE);
                    entries.accept(RITUAL_PEDESTAL);
                    entries.accept(SPIRIT_FRAGMENT);
                    entries.accept(SPIRIT_GEM);
                    entries.accept(HEX_ASH);
                    entries.accept(SOULBIND_RING);
                    entries.accept(ARGENT_BLOCK);
                    entries.accept(ARGENT_INGOT);
                    entries.accept(ARGENT_NUGGET);
                    entries.accept(ALCHEMY_VAT);
                    entries.accept(SENTINEL);
                    entries.accept(HEXBLADE);
                    entries.accept(WARDING_RING);
                    entries.accept(LIVING_FLESH);
                    entries.accept(VOODOO_POPPET);
                    entries.accept(CALX_OF_HADES);
                    entries.accept(BOTTLE_OF_HADES);
                    entries.accept(TUNING_BLADE);
                    entries.accept(SUMMONERS_RING);
                    if (FabricLoader.getInstance().isDevelopmentEnvironment()) {
                        entries.accept(EXALTED_INGOT);
                        entries.accept(RETROSONUS_UPGRADE_TEMPLATE);
                        entries.accept(RETROSONUS);
                    }
                    //entries.add(HEXING_TABLE);
                    entries.accept(RITUAL_SCROLL);
                    for (Ritual ritual : SpiritumRegistries.RITUAL) {
                        if (!RitualScrollItem.validRitual(ritual)) continue;

                        var scroll = RITUAL_SCROLL.getDefaultInstance();
                        scroll.set(STORED_RITUAL,ritual.id());
                        scroll.set(DataComponents.MAX_STACK_SIZE,1);
                        if (Minecraft.getInstance() != null && Minecraft.getInstance().player != null)
                            scroll.set(BOUNDED_PLAYERS,List.of(Minecraft.getInstance().player.getUUID()));
                        entries.accept(scroll);
                    }
                }
            ).build()
        );
        Registry.register(
            BuiltInRegistries.CREATIVE_MODE_TAB,
            id("spiritum_needles"),
            FabricCreativeModeTab.builder()
                .title(Component.translatable("itemGroup.needles"))
                .icon(ARGENT_NEEDLE::getDefaultInstance)
                .displayItems((context, entries) -> {
                    entries.accept(ARGENT_NEEDLE);
                       for (Potion potion : BuiltInRegistries.POTION) {
                           var needle = ARGENT_NEEDLE.getDefaultInstance();
                           needle.set(
                               DataComponents.POTION_CONTENTS, PotionContents.EMPTY.withPotion(BuiltInRegistries.POTION.wrapAsHolder(potion))
                           );
                           needle.set(DataComponents.POTION_DURATION_SCALE, .25f);
                           entries.accept(needle);
                       }
                }
            ).build()
        );
    }

    private static Item custom(
            String name, Function<Item.Properties, Item> factory, Item.Properties settings) {
        var key = ResourceKey.create(Registries.ITEM, id(name));
        Item item =
                Registry.register(BuiltInRegistries.ITEM, key, factory.apply(settings.setId(key)));
        ITEMS.add(item);
        return item;
    }
}
