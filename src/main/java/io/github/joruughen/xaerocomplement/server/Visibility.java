package io.github.joruughen.xaerocomplement.server;

import io.github.joruughen.xaerocomplement.common.StructureMarker;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

/** Who sees which discovery. */
final class Visibility {
    enum Audience {
        NOBODY,
        DISCOVERER,
        EVERYONE
    }

    static boolean isVisible(Discovery discovery, UUID player, Whitelist whitelist, boolean shared) {
        return whitelist.contains(discovery.structure()) && (shared || discovery.discoverers().contains(player));
    }

    /** Who has to be told right after a discovery was recorded. */
    static Audience audience(DiscoveryData.Result result, boolean shared) {
        if (result == DiscoveryData.Result.KNOWN) {
            return Audience.NOBODY;
        }
        return shared && result == DiscoveryData.Result.NEW_INSTANCE ? Audience.EVERYONE : Audience.DISCOVERER;
    }

    /** The marker for a discovery of a whitelisted structure, named after the current config. */
    static StructureMarker marker(Discovery discovery, Whitelist whitelist) {
        return new StructureMarker(discovery.key().asString(), discovery.dimension(),
                whitelist.name(discovery.structure()), discovery.center());
    }

    static List<StructureMarker> visibleMarkers(Collection<Discovery> discoveries, UUID player, Whitelist whitelist,
                                                boolean shared) {
        List<StructureMarker> markers = new ArrayList<>();
        for (Discovery discovery : discoveries) {
            if (isVisible(discovery, player, whitelist, shared)) {
                markers.add(marker(discovery, whitelist));
            }
        }
        return markers;
    }

    private Visibility() {
    }
}
