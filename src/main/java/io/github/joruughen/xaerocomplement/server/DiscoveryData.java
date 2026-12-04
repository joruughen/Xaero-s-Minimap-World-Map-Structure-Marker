package io.github.joruughen.xaerocomplement.server;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.saveddata.SavedData;
import org.slf4j.Logger;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Every discovery of a world, in the order they were made. */
final class DiscoveryData extends SavedData {
    /** Saved as {@code <world>/data/<NAME>.dat}. */
    static final String NAME = "xaerocomplement_discoveries";

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String LIST = "discoveries";
    private static final Codec<List<Discovery>> CODEC = Discovery.CODEC.listOf();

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

    static DiscoveryData load(CompoundTag tag) {
        return new DiscoveryData(CODEC.parse(NbtOps.INSTANCE, tag.getList(LIST, Tag.TAG_COMPOUND))
                .resultOrPartial(error -> LOGGER.error("Could not read some structure discoveries: {}", error))
                .orElse(List.of()));
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        CODEC.encodeStart(NbtOps.INSTANCE, List.copyOf(all()))
                .resultOrPartial(error -> LOGGER.error("Could not save structure discoveries: {}", error))
                .ifPresent(list -> tag.put(LIST, list));
        return tag;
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
