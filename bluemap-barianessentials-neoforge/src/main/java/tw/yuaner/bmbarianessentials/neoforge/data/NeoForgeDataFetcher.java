package tw.yuaner.bmbarianessentials.neoforge.data;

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
import java.lang.reflect.Field;
import java.lang.reflect.Method;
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

        // 1. Try reflection to ServerDataManager.getServerData().warps
        try {
            Class<?> serverDataManagerClz = Class.forName("com.barianesss.essentialsforge.data.ServerDataManager");
            Method getServerDataMethod = serverDataManagerClz.getMethod("getServerData");
            Object serverData = getServerDataMethod.invoke(null);
            if (serverData != null) {
                Field warpsField = serverData.getClass().getField("warps");
                Object warpsObj = warpsField.get(serverData);
                if (warpsObj instanceof Map<?, ?> warpsMap && !warpsMap.isEmpty()) {
                    for (Map.Entry<?, ?> entry : warpsMap.entrySet()) {
                        String name = String.valueOf(entry.getKey());
                        Object pos = entry.getValue();
                        if (pos != null) {
                            WarpEntry warp = extractWarp(name, pos);
                            if (warp != null) warps.add(warp);
                        }
                    }
                    return warps;
                }
            }
        } catch (Throwable t) {
            LOGGER.debug("Direct ServerDataManager reflection failed: {}", t.getMessage());
        }

        // 2. Disk fallback from server_data.json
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

        // 1. Try reflection to ServerDataManager.getServerData().dimWarps
        try {
            Class<?> serverDataManagerClz = Class.forName("com.barianesss.essentialsforge.data.ServerDataManager");
            Method getServerDataMethod = serverDataManagerClz.getMethod("getServerData");
            Object serverData = getServerDataMethod.invoke(null);
            if (serverData != null) {
                Field dimWarpsField = serverData.getClass().getField("dimWarps");
                Object dimWarpsObj = dimWarpsField.get(serverData);
                if (dimWarpsObj instanceof Map<?, ?> dimWarpsMap && !dimWarpsMap.isEmpty()) {
                    for (Map.Entry<?, ?> entry : dimWarpsMap.entrySet()) {
                        String name = String.valueOf(entry.getKey());
                        Object pos = entry.getValue();
                        if (pos != null) {
                            WarpEntry warp = extractWarp(name, pos);
                            if (warp != null) dimWarps.add(warp);
                        }
                    }
                    return dimWarps;
                }
            }
        } catch (Throwable t) {
            LOGGER.debug("Direct ServerDataManager dimWarps reflection failed: {}", t.getMessage());
        }

        // 2. Disk fallback from server_data.json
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
                fetchHomesForPlayer(player.getUUID(), player.getGameProfile().getName(), homes);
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
                            fetchHomesForPlayer(uuid, playerName, homes);
                        } catch (Exception e) {
                            LOGGER.debug("Skipping invalid player file {}: {}", fileName, e.getMessage());
                        }
                    }
                }
            }
        }

        return homes;
    }

    private void fetchHomesForPlayer(UUID uuid, String playerName, List<HomeEntry> homes) {
        // 1. Try reflection on DataManager.getPlayerData(uuid)
        try {
            Class<?> dataManagerClz = Class.forName("com.barianesss.essentialsforge.data.DataManager");
            Method getPlayerDataMethod = dataManagerClz.getMethod("getPlayerData", UUID.class);
            Object playerData = getPlayerDataMethod.invoke(null, uuid);
            if (playerData != null) {
                Field homesField = playerData.getClass().getField("homes");
                Object homesObj = homesField.get(playerData);
                if (homesObj instanceof Map<?, ?> homesMap && !homesMap.isEmpty()) {
                    for (Map.Entry<?, ?> entry : homesMap.entrySet()) {
                        String homeName = String.valueOf(entry.getKey());
                        Object pos = entry.getValue();
                        if (pos != null) {
                            HomeEntry home = extractHome(homeName, playerName, uuid, pos);
                            if (home != null) homes.add(home);
                        }
                    }
                    return;
                }
            }
        } catch (Throwable ignored) {
        }

        // 2. Disk fallback from <UUID>.json
        File playerFile = new File(getEssentialsDataDir(), uuid + ".json");
        if (playerFile.exists()) {
            try (FileReader reader = new FileReader(playerFile)) {
                JsonObject root = GSON.fromJson(reader, JsonObject.class);
                if (root != null && root.has("homes")) {
                    JsonObject homesObj = root.getAsJsonObject("homes");
                    for (Map.Entry<String, JsonElement> entry : homesObj.entrySet()) {
                        JsonObject posObj = entry.getValue().getAsJsonObject();
                        String dim = posObj.has("dimension") ? posObj.get("dimension").getAsString() : "minecraft:overworld";
                        double x = posObj.get("x").getAsDouble();
                        double y = posObj.get("y").getAsDouble();
                        double z = posObj.get("z").getAsDouble();
                        homes.add(new HomeEntry(entry.getKey(), playerName, uuid, dim, x, y, z));
                    }
                }
            } catch (Exception e) {
                LOGGER.debug("Failed to read homes for {} from file: {}", uuid, e.getMessage());
            }
        }
    }

    private WarpEntry extractWarp(String name, Object posObj) {
        try {
            Field dimField = posObj.getClass().getField("dimension");
            Field xField = posObj.getClass().getField("x");
            Field yField = posObj.getClass().getField("y");
            Field zField = posObj.getClass().getField("z");

            String dim = (String) dimField.get(posObj);
            double x = xField.getDouble(posObj);
            double y = yField.getDouble(posObj);
            double z = zField.getDouble(posObj);
            return new WarpEntry(name, dim, x, y, z);
        } catch (Exception e) {
            return null;
        }
    }

    private HomeEntry extractHome(String homeName, String playerName, UUID uuid, Object posObj) {
        try {
            Field dimField = posObj.getClass().getField("dimension");
            Field xField = posObj.getClass().getField("x");
            Field yField = posObj.getClass().getField("y");
            Field zField = posObj.getClass().getField("z");

            String dim = (String) dimField.get(posObj);
            double x = xField.getDouble(posObj);
            double y = yField.getDouble(posObj);
            double z = zField.getDouble(posObj);
            return new HomeEntry(homeName, playerName, uuid, dim, x, y, z);
        } catch (Exception e) {
            return null;
        }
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
