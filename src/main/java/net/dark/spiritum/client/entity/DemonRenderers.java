package net.dark.spiritum.client.entity;

import net.dark.spiritum.client.model.DemonModel;
import net.dark.spiritum.client.model.SuppliedDemonModels;
import net.dark.spiritum.entity.ImpDemonEntity;
import net.dark.spiritum.entity.LeechDemonEntity;
import net.dark.spiritum.entity.OwnedDemonEntity;
import net.dark.spiritum.registry.SpiritumEntities;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;

public final class DemonRenderers {
    private static final ModelLayerLocation LEECH = layer("leech"),
            IMP = layer("imp"),
            LEMURE = layer("lemure");

    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(Identifier.fromNamespaceAndPath("spiritum", name + "_demon"), "main");
    }

    public static class State extends ArmedEntityRenderState {
        public boolean latched;
    }

    public static void initialize() {
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, SpiritumEntities.SINGING_ROD, SingingRodRenderer::new);
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, SpiritumEntities.POPPET, PoppetRenderer::new);
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, SpiritumEntities.SENTINEL, SentinelRenderer::new);
        ModelLayerRegistry.registerModelLayer(LEECH, SuppliedDemonModels::leech);
        ModelLayerRegistry.registerModelLayer(IMP, SuppliedDemonModels::imp);
        ModelLayerRegistry.registerModelLayer(LEMURE, SuppliedDemonModels::lemure);
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER,
                SpiritumEntities.LEECH, context -> new DemonRenderer<>(context, LEECH, "leech", false));
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER,
                SpiritumEntities.IMP, context -> new DemonRenderer<>(context, IMP, "imp", true));
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER,
                SpiritumEntities.LEMURE,
                context -> new DemonRenderer<>(context, LEMURE, "lemure", false));
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER,
                SpiritumEntities.SPIRIT_ENERGY,
                context -> new ThrownItemRenderer<>(context, .35f, true));
    }

    private static class DemonRenderer<T extends OwnedDemonEntity>
            extends MobRenderer<T, State, DemonModel> {
        private final Identifier texture;

        DemonRenderer(
                EntityRendererProvider.Context context,
                ModelLayerLocation layer,
                String kind,
                boolean carriesItems) {
            super(context, new DemonModel(context.bakeLayer(layer), kind), .25f);
            texture = Identifier.fromNamespaceAndPath("spiritum", "textures/entity/" + kind + "_demon.png");
            DemonModel eyes = new DemonModel(context.bakeLayer(layer), kind);
            eyes.showOnlyEyes();
            addLayer(new EyesLayer<State, DemonModel>(this) {
                @Override
                public DemonModel getParentModel() { return eyes; }

                @Override
                public RenderType renderType() { return RenderTypes.eyes(texture); }
            });
            if (carriesItems) addLayer(new ItemInHandLayer<>(this));
        }

        @Override
        public State createRenderState() {
            return new State();
        }

        @Override
        public Identifier getTextureLocation(State state) {
            return texture;
        }

        @Override
        public void extractRenderState(T demon, State state, float delta) {
            super.extractRenderState(demon, state, delta);
            ArmedEntityRenderState.extractArmedEntityRenderState(demon, state, itemModelResolver, delta);
            state.latched = demon instanceof LeechDemonEntity leech && leech.isLatched();
            if (demon instanceof ImpDemonEntity imp)
                itemModelResolver.updateForTopItem(
                        state.rightHandItemState,
                        imp.getCarriedStack(),
                        ItemDisplayContext.THIRD_PERSON_RIGHT_HAND,
                        demon.level(),
                        demon,
                        demon.getId());
        }
    }

    private DemonRenderers() {}
}
