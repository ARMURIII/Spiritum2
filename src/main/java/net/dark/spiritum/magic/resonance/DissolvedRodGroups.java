package net.dark.spiritum.magic.resonance;

import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

import net.dark.spiritum.Spiritum;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

public final class DissolvedRodGroups extends SavedData {
    private static final Codec<DissolvedRodGroups> CODEC =
            Codec.STRING
                    .listOf()
                    .xmap(
                            saved -> new DissolvedRodGroups(new HashSet<>(saved)),
                            state -> new ArrayList<>(state.groups));
    public static final SavedDataType<DissolvedRodGroups> TYPE =
            new SavedDataType<>(
                    Spiritum.id("spiritum_dissolved_rod_groups"),
                    () -> new DissolvedRodGroups(new HashSet<>()),
                    CODEC,
                    null);
    private final Set<String> groups;

    private DissolvedRodGroups(Set<String> groups) {
        this.groups = groups;
    }

    public boolean contains(String group) {
        return groups.contains(group);
    }

    public void add(String group) {
        if (groups.add(group)) setDirty();
    }
}
