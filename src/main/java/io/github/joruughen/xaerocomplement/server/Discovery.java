package io.github.joruughen.xaerocomplement.server;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.ChunkPos;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

/**
 * A structure instance somebody has been in. Its name is not stored: it comes from the current config.
 *
 * @param discoverers every player who has been inside, recorded whether or not discoveries are shared
 */
record Discovery(Identifier structure, Identifier dimension, ChunkPos startChunk, BlockPos center,
                 Set<UUID> discoverers) {
    static final Codec<Discovery> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Identifier.CODEC.fieldOf("structure").forGetter(Discovery::structure),
            Identifier.CODEC.fieldOf("dimension").forGetter(Discovery::dimension),
            ChunkPos.CODEC.fieldOf("start_chunk").forGetter(Discovery::startChunk),
            BlockPos.CODEC.fieldOf("center").forGetter(Discovery::center),
            UUIDUtil.CODEC_LINKED_SET.fieldOf("discoverers").forGetter(Discovery::discoverers)
    ).apply(instance, Discovery::new));

    Discovery {
        discoverers = new LinkedHashSet<>(discoverers);
    }

    /** What makes a structure instance unique. */
    record Key(Identifier dimension, Identifier structure, ChunkPos startChunk) {
        String asString() {
            return dimension + "|" + structure + "|" + startChunk.x() + "," + startChunk.z();
        }
    }

    Key key() {
        return new Key(dimension, structure, startChunk);
    }
}
