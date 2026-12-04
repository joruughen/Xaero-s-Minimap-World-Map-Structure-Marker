package io.github.joruughen.xaerocomplement.client;

import com.mojang.logging.LogUtils;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import org.slf4j.Logger;

/** Client-only setup: shows the markers of {@link ClientMarkerStore} in Xaero's maps. */
public final class ClientModule {
    private static final Logger LOGGER = LogUtils.getLogger();

    private static XaeroWaypoints waypoints;
    private static boolean broken;

    public static void init() {
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent event) -> {
            if (event.phase == TickEvent.Phase.END) {
                guard(XaeroWaypoints::tick);
            }
        });
        MinecraftForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> {
            ClientMarkerStore.clear();
            guard(XaeroWaypoints::logout);
        });
    }

    /** Runs a piece of the Xaero integration, turning it off for good if Xaero's API does not behave as expected. */
    private static void guard(java.util.function.Consumer<XaeroWaypoints> action) {
        if (broken) {
            return;
        }
        try {
            if (waypoints == null) {
                waypoints = new XaeroWaypoints();
            }
            action.accept(waypoints);
        } catch (LinkageError | RuntimeException e) {
            broken = true;
            LOGGER.error("Xaero integration failed, structure waypoints are disabled until the game restarts", e);
        }
    }

    private ClientModule() {
    }
}
