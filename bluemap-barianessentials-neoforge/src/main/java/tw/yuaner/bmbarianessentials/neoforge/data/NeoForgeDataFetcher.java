package tw.yuaner.bmbarianessentials.neoforge.data;

import com.barianesss.essentialsforge.data.DataManager;
import com.barianesss.essentialsforge.data.ServerDataManager;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.LevelResource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tw.yuaner.bmbarianessentials.core.api.IEssentialsDataProvider;
import tw.yuaner.bmbarianessentials.core.model.HomeEntry;
import tw.yuaner.bmbarianessentials.core.model.WarpEntry;

import java.io.File;
import java.io.FileReader;
import java.util.*;

public class NeoForgeDataFetcher implements IEssentialsDataProvider {
    private static final Logger LOGGER = LoggerFactory.getLogger("BlueMap-Barian-Essentials");
    private static final Gson GSON = new Gson();

    private final MinecraftServer server;

    public NeoForgeDataFetcher(MinecraftServer server) {
        this.server = server;
    }

    private File getEssentialsDataDir() {
        if (server == null) return null;
        return new File(server.getWorldPath(LevelResource.ROOT).toFile(), "essentialsforge");
    }

    @Override
    public Collection<WarpEntry> getWarps() {
        if (server == null) return Collections.emptyList();
        List<WarpEntry> warps = new ArrayList<>();

        try {
            ServerDataManager.ServerData serverData = ServerDataManager.getServerData();
            if (serverData != null && serverData.warps != null && !serverData.warps.isEmpty()) {
                for (Map.Entry<String, DataManager.TeleportPos> entry : serverData.warps.entrySet()) {
                    DataManager.TeleportPos pos = entry.getValue();
                    if (pos != null) {
                        warps.add(new WarpEntry(entry.getKey(), pos.dimension, pos.x, pos.y, pos.z));
                    }
                }
                return warps;
            }
        } catch (Throwable t) {
            LOGGER.debug("Direct ServerDataManager warp access failed, trying disk fallback: {}", t.getMessage());
        }

        // Disk fallback
        File serverDataFile = new File(getEssentialsDataDir(), "server_data.json");
        if (serverDataFile.exists()) {
            try (FileReader reader = new FileReader(serverDataFile)) {
                JsonObject root = GSON.fromJson(reader, JsonObject.class);
                if (root != null && root.has("warps")) {
                    JsonObject warpsObj = root.getAsJsonObject("warps");
                    for (Map.Entry<String, JsonElement> entry : warpsObj.entrySet()) {
                        JsonObject posObj = entry.getValue().getAsJsonObject();
                        String dim = posObj.has("dimension") ? posObj.get("dimension").getAsString() : "minecraft:overworld";
                        double x = posObj.get("x").getAsDouble();
                        double y = posObj.get("y").getAsDouble();
                        double z = posObj.get("z").getAsDouble();
                        warps.add(new WarpEntry(entry.getKey(), dim, x, y, z));
                    }
                }
            } catch (Exception e) {
                LOGGER.warn("Failed to load warps from server_data.json: {}", e.getMessage());
            }
        }

        return warps;
    }

    @Override
    public Collection<WarpEntry> getDimWarps() {
        if (server == null) return Collections.emptyList();
        List<WarpEntry> dimWarps = new ArrayList<>();

        try {
            ServerDataManager.ServerData serverData = ServerDataManager.getServerData();
            if (serverData != null && serverData.dimWarps != null && !serverData.dimWarps.isEmpty()) {
                for (Map.Entry<String, DataManager.TeleportPos> entry : serverData.dimWarps.entrySet()) {
                    DataManager.TeleportPos pos = entry.getValue();
                    if (pos != null) {
                        dimWarps.add(new WarpEntry(entry.getKey(), pos.dimension, pos.x, pos.y, pos.z));
                    }
                }
                return dimWarps;
            }
        } catch (Throwable t) {
            LOGGER.debug("Direct ServerDataManager dimWarps access failed, trying disk fallback: {}", t.getMessage());
        }

        // Disk fallback
        File serverDataFile = new File(getEssentialsDataDir(), "server_data.json");
        if (serverDataFile.exists()) {
            try (FileReader reader = new FileReader(serverDataFile)) {
                JsonObject root = GSON.fromJson(reader, JsonObject.class);
                if (root != null && root.has("dimWarps")) {
                    JsonObject dimWarpsObj = root.getAsJsonObject("dimWarps");
                    for (Map.Entry<String, JsonElement> entry : dimWarpsObj.entrySet()) {
                        JsonObject posObj = entry.getValue().getAsJsonObject();
                        String dim = posObj.has("dimension") ? posObj.get("dimension").getAsString() : "minecraft:overworld";
                        double x = posObj.get("x").getAsDouble();
                        double y = posObj.get("y").getAsDouble();
                        double z = posObj.get("z").getAsDouble();
                        dimWarps.add(new WarpEntry(entry.getKey(), dim, x, y, z));
                    }
                }
            } catch (Exception e) {
                LOGGER.warn("Failed to load dimWarps from server_data.json: {}", e.getMessage());
            }
        }

        return dimWarps;
    }

    @Override
    public Collection<HomeEntry> getHomes(boolean onlinePlayersOnly) {
        if (server == null) return Collections.emptyList();
        List<HomeEntry> homes = new ArrayList<>();

        if (onlinePlayersOnly) {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                try {
                    DataManager.PlayerData data = DataManager.getPlayerData(player.getUUID());
                    if (data != null && data.homes != null) {
                        String playerName = player.getGameProfile().getName();
                        for (Map.Entry<String, DataManager.TeleportPos> entry : data.homes.entrySet()) {
                            DataManager.TeleportPos pos = entry.getValue();
                            if (pos != null) {
                                homes.add(new HomeEntry(entry.getKey(), playerName, player.getUUID(), pos.dimension, pos.x, pos.y, pos.z));
                            }
                        }
                    }
                } catch (Throwable t) {
                    LOGGER.warn("Failed to get online homes for player {}: {}", player.getName().getString(), t.getMessage());
                }
            }
        } else {
            File dataDir = getEssentialsDataDir();
            if (dataDir != null && dataDir.exists()) {
                File[] files = dataDir.listFiles((dir, name) -> name.endsWith(".json") && !name.equalsIgnoreCase("server_data.json"));
                if (files != null) {
                    for (File file : files) {
                        String fileName = file.getName();
                        String uuidStr = fileName.substring(0, fileName.length() - 5);
                        try {
                            UUID uuid = UUID.fromString(uuidStr);
                            String playerName = resolvePlayerName(uuid);

                            DataManager.PlayerData data = DataManager.getPlayerData(uuid);
                            if (data != null && data.homes != null) {
                                for (Map.Entry<String, DataManager.TeleportPos> entry : data.homes.entrySet()) {
                                    DataManager.TeleportPos pos = entry.getValue();
                                    if (pos != null) {
                                        homes.add(new HomeEntry(entry.getKey(), playerName, uuid, pos.dimension, pos.x, pos.y, pos.z));
                                    }
                                }
                            }
                        } catch (Exception e) {
                            LOGGER.debug("Skipping invalid player file {}: {}", fileName, e.getMessage());
                        }
                    }
                }
            }
        }

        return homes;
    }

    private String resolvePlayerName(UUID uuid) {
        if (server == null) return uuid.toString();
        ServerPlayer player = server.getPlayerList().getPlayer(uuid);
        if (player != null) {
            return player.getGameProfile().getName();
        }
        if (server.getProfileCache() != null) {
            Optional<GameProfile> profile = server.getProfileCache().get(uuid);
            if (profile.isPresent()) {
                return profile.get().getName();
            }
        }
        return uuid.toString();
    }
}
