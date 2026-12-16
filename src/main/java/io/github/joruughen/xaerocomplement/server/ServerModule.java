package io.github.joruughen.xaerocomplement.server;

import com.mojang.logging.LogUtils;
import io.github.joruughen.xaerocomplement.network.ModNetwork;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.server.ServerLifecycleHooks;
import org.slf4j.Logger;

import java.util.List;

/** Server-side logic: config, structure detection, persistence and sync. */
public final class ServerModule {
    private static final Logger LOGGER = LogUtils.getLogger();

    @SuppressWarnings("removal") // the replacements are missing from older 47.x releases
    public static void init() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, ServerConfig.SPEC, ServerConfig.FILE_NAME);
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        modBus.addListener((ModConfigEvent.Loading event) -> {
            if (event.getConfig().getFileName().equals(ServerConfig.FILE_NAME)) {
                ServerConfig.refresh();
            }
        });
        modBus.addListener((ModConfigEvent.Reloading event) -> {
            if (event.getConfig().getFileName().equals(ServerConfig.FILE_NAME)) {
                onConfigReloaded();
            }
        });

        MinecraftForge.EVENT_BUS.addListener((ServerStartedEvent event) -> warnUnknownStructures(event.getServer()));
        MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                sendAll(player);
            }
        });
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ServerTickEvent event) -> {
            if (event.phase == TickEvent.Phase.END) {
                tick(event.getServer());
            }
        });
    }

    /** Runs on whatever thread noticed the file change. */
    private static void onConfigReloaded() {
        ServerConfig.refresh();
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server != null) {
            server.execute(() -> {
                warnUnknownStructures(server);
                server.getPlayerList().getPlayers().forEach(ServerModule::sendAll);
            });
        }
    }

    private static void warnUnknownStructures(MinecraftServer server) {
        Registry<Structure> registry = server.registryAccess().registryOrThrow(Registries.STRUCTURE);
        for (ResourceLocation id : ServerConfig.settings().whitelist().ids()) {
            if (!registry.containsKey(id)) {
                LOGGER.warn("Unknown structure '{}' in {}: check for typos or missing mods", id, ServerConfig.FILE_NAME);
            }
        }
    }

    /** Replaces everything the player's client holds with what they may currently see. */
    private static void sendAll(ServerPlayer player) {
        ServerConfig.Settings settings = ServerConfig.settings();
        DiscoveryData data = data(player.getServer());
        ModNetwork.send(player, true, settings.showInWorld(), settings.showOnMinimap(), Visibility.visibleMarkers(
                data.all(), player.getUUID(), settings.whitelist(), settings.shareDiscoveries()));
    }

    private static void tick(MinecraftServer server) {
        ServerConfig.Settings settings = ServerConfig.settings();
        if (settings.whitelist().isEmpty() || server.getTickCount() % settings.checkIntervalTicks() != 0) {
            return;
        }
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (!player.isSpectator()) {
                StructureDetector.forEachAt(player.serverLevel(), player.blockPosition(), settings.whitelist(),
                        (structure, start) -> discover(player, structure, start, settings));
            }
        }
    }

    private static void discover(ServerPlayer player, ResourceLocation structure, StructureStart start,
                                 ServerConfig.Settings settings) {
        MinecraftServer server = player.getServer();
        DiscoveryData data = data(server);
        Discovery.Key key = new Discovery.Key(player.level().dimension().location(), structure, start.getChunkPos());
        DiscoveryData.Result result = data.record(key, start.getBoundingBox().getCenter(), player.getUUID());
        Visibility.Audience audience = Visibility.audience(result, settings.shareDiscoveries());
        if (audience == Visibility.Audience.NOBODY) {
            return;
        }
        List<ServerPlayer> recipients = audience == Visibility.Audience.EVERYONE
                ? server.getPlayerList().getPlayers()
                : List.of(player);
        var markers = List.of(Visibility.marker(data.get(key), settings.whitelist()));
        for (ServerPlayer recipient : recipients) {
            ModNetwork.send(recipient, false, settings.showInWorld(), settings.showOnMinimap(), markers);
        }
    }

    private static DiscoveryData data(MinecraftServer server) {
        return server.overworld().getDataStorage()
                .computeIfAbsent(DiscoveryData::load, DiscoveryData::new, DiscoveryData.NAME);
    }

    private ServerModule() {
    }
}
