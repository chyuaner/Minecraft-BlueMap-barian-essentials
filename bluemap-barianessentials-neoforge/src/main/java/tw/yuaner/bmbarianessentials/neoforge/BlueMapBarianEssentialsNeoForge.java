package tw.yuaner.bmbarianessentials.neoforge;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tw.yuaner.bmbarianessentials.core.marker.BlueMapMarkerManager;
import tw.yuaner.bmbarianessentials.neoforge.config.NeoForgeConfig;
import tw.yuaner.bmbarianessentials.neoforge.data.NeoForgeDataFetcher;

import java.io.File;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Mod("bluemap_barian_essentials")
public class BlueMapBarianEssentialsNeoForge {
    private static final Logger LOGGER = LoggerFactory.getLogger("BlueMap-Barian-Essentials");

    private MinecraftServer server;
    private BlueMapMarkerManager markerManager;
    private ScheduledExecutorService scheduler;

    public BlueMapBarianEssentialsNeoForge(ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.SERVER, NeoForgeConfig.SPEC, "bluemap_barian_essentials.toml");
        NeoForge.EVENT_BUS.register(this);
        LOGGER.info("BlueMap Barian Essentials (NeoForge) initialized");
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        this.server = event.getServer();
        NeoForgeDataFetcher dataFetcher = new NeoForgeDataFetcher(server);

        this.markerManager = new BlueMapMarkerManager(NeoForgeConfig.INSTANCE, dataFetcher);
        this.markerManager.init();

        long updateInterval = Math.max(1, NeoForgeConfig.INSTANCE.updateInterval.get());
        this.scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "BlueMap-Barian-Essentials-Updater");
            t.setDaemon(true);
            return t;
        });

        this.scheduler.scheduleAtFixedRate(() -> {
            try {
                if (markerManager != null) {
                    markerManager.refreshMarkers();
                }
            } catch (Exception e) {
                LOGGER.error("Error refreshing BlueMap Barian Essentials markers", e);
            }
        }, 5, updateInterval, TimeUnit.SECONDS);

        LOGGER.info("BlueMap Barian Essentials updater scheduled (interval: {}s)", updateInterval);
    }

    @SubscribeEvent
    public void onServerStarted(ServerStartedEvent event) {
        if (this.markerManager != null) {
            LOGGER.info("Server fully started, performing initial BlueMap marker refresh...");
            this.markerManager.refreshMarkers();
        }
    }

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        registerCommand(dispatcher, "bluemap-barian-essentials");
        registerCommand(dispatcher, "bmbe");
    }

    private void registerCommand(CommandDispatcher<CommandSourceStack> dispatcher, String rootLiteral) {
        LiteralArgumentBuilder<CommandSourceStack> command = Commands.literal(rootLiteral)
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("refresh")
                        .executes(context -> {
                            if (markerManager != null) {
                                markerManager.refreshMarkers();
                                context.getSource().sendSuccess(() -> Component.literal("§a[BlueMap-Barian-Essentials] §f地圖標記已立即重新整理至 BlueMap。"), true);
                            } else {
                                context.getSource().sendFailure(Component.literal("§c[BlueMap-Barian-Essentials] 標記管理器尚未初始化。"));
                            }
                            return 1;
                        })
                )
                .then(Commands.literal("reload")
                        .executes(context -> {
                            try {
                                reloadConfigFile();
                                if (markerManager != null) {
                                    markerManager.refreshMarkers();
                                }
                                context.getSource().sendSuccess(() -> Component.literal("§a[BlueMap-Barian-Essentials] §f設定檔已成功重新載入，並同步刷新地圖標記。"), true);
                            } catch (Exception e) {
                                LOGGER.error("Failed to reload config", e);
                                context.getSource().sendFailure(Component.literal("§c[BlueMap-Barian-Essentials] 重新載入設定檔失敗: " + e.getMessage()));
                            }
                            return 1;
                        })
                );

        dispatcher.register(command);
    }

    private void reloadConfigFile() {
        if (server != null) {
            File configFile = new File(server.getWorldPath(LevelResource.ROOT).toFile(), "serverconfig/bluemap_barian_essentials.toml");
            if (!configFile.exists()) {
                configFile = new File("config/bluemap_barian_essentials.toml");
            }
            if (configFile.exists()) {
                CommentedFileConfig configData = CommentedFileConfig.builder(configFile).sync().autosave().build();
                configData.load();
                NeoForgeConfig.SPEC.afterReload();
                LOGGER.info("BlueMap Barian Essentials config reloaded from {}", configFile.getAbsolutePath());
            }
        }
    }

    @SubscribeEvent
    public void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (markerManager != null && NeoForgeConfig.INSTANCE.homesOnlinePlayersOnly.get()) {
            markerManager.refreshMarkers();
        }
    }

    @SubscribeEvent
    public void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (markerManager != null && NeoForgeConfig.INSTANCE.homesOnlinePlayersOnly.get()) {
            markerManager.refreshMarkers();
        }
    }

    @SubscribeEvent
    public void onServerStopping(ServerStoppingEvent event) {
        if (this.scheduler != null) {
            this.scheduler.shutdown();
            try {
                if (!this.scheduler.awaitTermination(3, TimeUnit.SECONDS)) {
                    this.scheduler.shutdownNow();
                }
            } catch (InterruptedException e) {
                this.scheduler.shutdownNow();
            }
            this.scheduler = null;
        }

        if (this.markerManager != null) {
            this.markerManager.shutdown();
            this.markerManager = null;
        }
        this.server = null;
        LOGGER.info("BlueMap Barian Essentials markers stopped");
    }
}
