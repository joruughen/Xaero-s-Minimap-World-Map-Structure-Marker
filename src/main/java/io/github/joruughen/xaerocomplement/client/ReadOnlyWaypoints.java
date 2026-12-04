package io.github.joruughen.xaerocomplement.client;

import io.github.joruughen.xaerocomplement.XaeroComplement;
import net.minecraft.resources.ResourceLocation;

/** Tells our waypoints apart from the player's own, for the mixins that lock Xaero's edit and delete actions. */
public final class ReadOnlyWaypoints {
    /** Xaero's third-party origin under which the structure waypoints are registered. */
    public static final ResourceLocation ORIGIN = XaeroComplement.id("structures");

    public static boolean isStructure(ResourceLocation origin) {
        return ORIGIN.equals(origin);
    }

    private ReadOnlyWaypoints() {
    }
}
