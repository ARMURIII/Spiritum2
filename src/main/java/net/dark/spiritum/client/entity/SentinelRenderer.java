package net.dark.spiritum.client.entity;

import net.dark.spiritum.client.model.SentinelModel;
import net.dark.spiritum.entity.SentinelEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import java.util.Map;
import java.util.WeakHashMap;

public class SentinelRenderer
        extends MobRenderer<SentinelEntity, SentinelRenderer.State, SentinelModel> {
    private final Map<SentinelEntity, Integer> awakenedAt = new WeakHashMap<>();

    public static class State extends LivingEntityRenderState {
        public boolean awake;
        public int attack;
        public float attackRemaining;
        public float awakeTime;
    }

    public SentinelRenderer(EntityRendererProvider.Context context) {
        super(context, new SentinelModel(), .45f);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return Identifier.fromNamespaceAndPath("spiritum", "textures/entity/sentinel.png");
    }

    @Override
    public void extractRenderState(SentinelEntity entity, State state, float delta) {
        super.extractRenderState(entity, state, delta);
        state.awake = entity.isAwake();
        state.attack = entity.attackPose();
        state.attackRemaining = Math.max(0, entity.attackRemaining()- delta);
        if (state.awake)
            state.awakeTime = entity.tickCount + delta - awakenedAt.computeIfAbsent(entity, e -> e.tickCount);
        else {
            awakenedAt.remove(entity);
            state.awakeTime = 0;
        }
    }
}
