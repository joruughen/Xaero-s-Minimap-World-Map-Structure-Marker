package io.github.joruughen.xaerocomplement.server;

import com.mojang.serialization.Codec;
import io.github.joruughen.xaerocomplement.XaeroComplement;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Every discovery of a world, in the order they were made. */
final class DiscoveryData extends SavedData {
    static final Codec<DiscoveryData> CODEC = Discovery.CODEC.listOf()
            .fieldOf("discoveries")
            .xmap(DiscoveryData::new, data -> List.copyOf(data.all()))
            .codec();

    // Forge accepts a null DataFixTypes: this format is ours to migrate.
    static final SavedDataType<DiscoveryData> TYPE =
            new SavedDataType<>(XaeroComplement.id("discoveries"), DiscoveryData::new, CODEC, null);

    enum Result {
        /** Nobody had been in this structure before. */
        NEW_INSTANCE,
        /** Others had, but not this player. */
        NEW_DISCOVERER,
        /** This player already had. */
        KNOWN
    }

    private final Map<Discovery.Key, Discovery> discoveries = new LinkedHashMap<>();

    DiscoveryData() {
    }

    private DiscoveryData(List<Discovery> saved) {
        for (Discovery discovery : saved) {
            discoveries.put(discovery.key(), discovery);
        }
    }

    Result record(Discovery.Key key, BlockPos center, UUID player) {
        Discovery discovery = discoveries.get(key);
        if (discovery == null) {
            discoveries.put(key, new Discovery(key.structure(), key.dimension(), key.startChunk(), center, Set.of(player)));
            setDirty();
            return Result.NEW_INSTANCE;
        }
        if (discovery.discoverers().add(player)) {
            setDirty();
            return Result.NEW_DISCOVERER;
        }
        return Result.KNOWN;
    }

    Discovery get(Discovery.Key key) {
        return discoveries.get(key);
    }

    Collection<Discovery> all() {
        return Collections.unmodifiableCollection(discoveries.values());
    }
}
