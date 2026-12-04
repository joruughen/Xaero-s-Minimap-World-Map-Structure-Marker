package io.github.joruughen.xaerocomplement.common;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

/**
 * A discovered structure as the client sees it.
 *
 * @param key       stable, unique id of this structure instance (dimension, structure id and start chunk)
 * @param dimension id of the dimension the structure is in
 * @param name      display name, already resolved by the server from its whitelist
 * @param pos       center of the structure
 */
public record StructureMarker(String key, ResourceLocation dimension, String name, BlockPos pos) {
    /** Keys contain two unbounded identifiers; going over the limit would disconnect the receiving player. */
    public static final int MAX_KEY_LENGTH = 32767;
    public static final int MAX_NAME_LENGTH = 128;

    public void write(FriendlyByteBuf buffer) {
        buffer.writeUtf(key, MAX_KEY_LENGTH);
        buffer.writeResourceLocation(dimension);
        buffer.writeUtf(name, MAX_NAME_LENGTH);
        buffer.writeBlockPos(pos);
    }

    public static StructureMarker read(FriendlyByteBuf buffer) {
        return new StructureMarker(buffer.readUtf(MAX_KEY_LENGTH), buffer.readResourceLocation(),
                buffer.readUtf(MAX_NAME_LENGTH), buffer.readBlockPos());
    }
}
