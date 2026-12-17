package net.dark.spiritum.client.model;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.dark.spiritum.client.entity.SentinelRenderer;
import net.dark.spiritum.entity.SentinelEntity;
import net.minecraft.client.model.*;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class SentinelModel extends EntityModel<SentinelRenderer.State> {
    private static final JsonObject DATA = load();
    private final Map<String, Clip> clips = new HashMap<>();

    public SentinelModel() {
        super(createModel());
        for (var entry : DATA.getAsJsonObject("animations").entrySet()) {
            JsonObject animation = entry.getValue().getAsJsonObject();
            List<Track> tracks = new ArrayList<>();
            for (var value : animation.getAsJsonArray("tracks")) {
                JsonObject track = value.getAsJsonObject();
                ModelPart part = root;
                for (var name : track.getAsJsonArray("path"))
                    part = part.getChild(name.getAsString());
                List<Frame> frames = new ArrayList<>();
                for (var frameValue : track.getAsJsonArray("frames")) {
                    JsonObject frame = frameValue.getAsJsonObject();
                    frames.add(
                            new Frame(
                                    frame.get("time").getAsFloat(),
                                    vector(frame, "value"),
                                    frame.get("smooth").getAsBoolean()));
                }
                tracks.add(
                        new Track(
                                part,
                                track.get("channel").getAsString().equals("rotation"),
                                frames));
            }
            clips.put(entry.getKey(), new Clip(animation.get("length").getAsFloat(), tracks));
        }
    }

    private static JsonObject load() {
        var stream =
                SentinelModel.class.getResourceAsStream(
                        "/assets/spiritum/models/entity/sentinel.json");
        if (stream == null) throw new IllegalStateException("Missing Sentinel model");
        try (var reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        } catch (java.io.IOException e) {
            throw new IllegalStateException("Cannot load Sentinel model", e);
        }
    }

    private static ModelPart createModel() {
        MeshDefinition model = new MeshDefinition();
        for (var bone : DATA.getAsJsonArray("bones"))
            addBone(model.getRoot(), bone.getAsJsonObject());
        return LayerDefinition.create(
                        model, DATA.get("width").getAsInt(), DATA.get("height").getAsInt())
                .bakeRoot();
    }

    private static void addBone(PartDefinition parent, JsonObject bone) {
        var part =
                parent.addOrReplaceChild(
                        bone.get("name").getAsString(), CubeListBuilder.create(), transform(bone));
        int index = 0;
        for (var value : bone.getAsJsonArray("cubes")) {
            JsonObject cube = value.getAsJsonObject();
            float[] from = vector(cube, "from"),
                    size = vector(cube, "size"),
                    uv = vector(cube, "uv");
            var builder =
                    CubeListBuilder.create()
                            .texOffs((int) uv[0], (int) uv[1])
                            .mirror(cube.get("mirror").getAsBoolean())
                            .addBox(
                                    from[0],
                                    from[1],
                                    from[2],
                                    size[0],
                                    size[1],
                                    size[2],
                                    new CubeDeformation(cube.get("inflate").getAsFloat()));
            part.addOrReplaceChild("cube_" + index++, builder, transform(cube));
        }
        for (var child : bone.getAsJsonArray("children")) addBone(part, child.getAsJsonObject());
    }

    private static PartPose transform(JsonObject object) {
        float[] origin = vector(object, "origin"), rotation = vector(object, "rotation");
        return PartPose.offsetAndRotation(
                origin[0],
                origin[1],
                origin[2],
                radians(rotation[0]),
                radians(rotation[1]),
                radians(rotation[2]));
    }

    private static float[] vector(JsonObject object, String key) {
        JsonArray values = object.getAsJsonArray(key);
        float[] result = new float[values.size()];
        for (int i = 0; i < result.length; i++) result[i] = values.get(i).getAsFloat();
        return result;
    }

    private static float radians(float degrees) {
        return degrees * (float) Math.PI / 180;
    }

    @Override
    public void setupAnim(SentinelRenderer.State state) {
        super.setupAnim(state);
        if (!state.awake) {
            play("guard_pose", 0, 1);
            return;
        }
        play("aggro_pose", 0, 1);
        if (state.attack != 0) {
            String name = state.attack == 1 ? "attack1" : "attack2";
            float duration =
                    state.attack == 1
                            ? SentinelEntity.SLASH_DURATION
                            : SentinelEntity.THRUST_DURATION;
            play(name, (1 - state.attackRemaining / duration) * clips.get(name).length(), 1);
        } else if (state.awakeTime < SentinelEntity.AWAKEN_DURATION) {
            play("aggro", state.awakeTime / SentinelEntity.AWAKEN_DURATION, 1);
        } else {
            play(
                    "walk",
                    ((state.walkAnimationPos / ((float) Math.PI * 2)) % 1)
                            * clips.get("walk").length(),
                    Math.min(1, state.walkAnimationSpeed));
        }
        ModelPart head = root.getChild("main").getChild("body").getChild("head");
        head.xRot += radians(state.xRot);
        head.yRot += radians(state.yRot);
    }

    private void play(String name, float time, float weight) {
        for (Track track : clips.get(name).tracks()) {
            float[] value = track.sample(time);
            ModelPart part = track.part();
            if (track.rotation()) {
                PartPose origin = part.getInitialPose();
                part.xRot =
                        Mth.lerp(weight, part.xRot, origin.xRot() + radians(value[0]));
                part.yRot = Mth.lerp(weight, part.yRot, origin.yRot() + radians(value[1]));
                part.zRot = Mth.lerp(weight, part.zRot, origin.zRot() + radians(value[2]));
            } else {
                PartPose origin = part.getInitialPose();
                part.x = Mth.lerp(weight, part.x, origin.x() + value[0]);
                part.y = Mth.lerp(weight, part.y, origin.y() + value[1]);
                part.z = Mth.lerp(weight, part.z, origin.z() + value[2]);
            }
        }
    }

    private record Clip(float length, List<Track> tracks) {}

    private record Frame(float time, float[] value, boolean smooth) {}

    private record Track(ModelPart part, boolean rotation, List<Frame> frames) {
        float[] sample(float time) {
            if (time <= frames.getFirst().time()) return frames.getFirst().value();
            if (time >= frames.getLast().time()) return frames.getLast().value();
            int i = 0;
            while (i + 1 < frames.size() && frames.get(i + 1).time() < time) i++;
            Frame first = frames.get(i), second = frames.get(i + 1);
            float t = (time - first.time()) / (second.time() - first.time());
            float[] value = new float[3];
            for (int axis = 0; axis < 3; axis++) {
                if (first.smooth()) {
                    float a = frames.get(Math.max(0, i - 1)).value()[axis], b = first.value()[axis];
                    float c = second.value()[axis],
                            d = frames.get(Math.min(frames.size() - 1, i + 2)).value()[axis];
                    value[axis] =
                            .5f
                                    * ((2 * b)
                                            + (-a + c) * t
                                            + (2 * a - 5 * b + 4 * c - d) * t * t
                                            + (-a + 3 * b - 3 * c + d) * t * t * t);
                } else value[axis] = Mth.lerp(t, first.value()[axis], second.value()[axis]);
            }
            return value;
        }
    }
}
