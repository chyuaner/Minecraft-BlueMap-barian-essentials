package tw.yuaner.bmbarianessentials.core.marker;

import com.flowpowered.math.vector.Vector2i;
import com.flowpowered.math.vector.Vector3d;
import de.bluecolored.bluemap.api.BlueMapAPI;
import de.bluecolored.bluemap.api.BlueMapMap;
import de.bluecolored.bluemap.api.BlueMapWorld;
import de.bluecolored.bluemap.api.markers.MarkerSet;
import de.bluecolored.bluemap.api.markers.POIMarker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tw.yuaner.bmbarianessentials.core.api.IBarianEssentialsConfig;
import tw.yuaner.bmbarianessentials.core.api.IEssentialsDataProvider;
import tw.yuaner.bmbarianessentials.core.model.HomeEntry;
import tw.yuaner.bmbarianessentials.core.model.WarpEntry;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * Manages warp and home marker sets on BlueMap.
 */
public class BlueMapMarkerManager {
    private static final Logger LOGGER = LoggerFactory.getLogger("BlueMap-Barian-Essentials");

    public static final String MARKERSET_ID_WARPS = "bluemap_barian_essentials.warps";
    public static final String MARKERSET_LABEL_WARPS = "Warps";

    public static final String MARKERSET_ID_DIMWARPS = "bluemap_barian_essentials.dimwarps";
    public static final String MARKERSET_LABEL_DIMWARPS = "Dimension Warps";

    public static final String MARKERSET_ID_HOMES = "bluemap_barian_essentials.homes";
    public static final String MARKERSET_LABEL_HOMES = "Homes";

    public static final String ICON_RESOURCE_WARPS = "warp.png";
    public static final String ICON_RESOURCE_HOMES = "home.png";

    public static final String ICON_ID_WARPS = "bluemap_barian_essentials_warp.png";
    public static final String ICON_ID_HOMES = "bluemap_barian_essentials_home.png";

    private final IBarianEssentialsConfig config;
    private final IEssentialsDataProvider dataFetcher;

    private BlueMapAPI blueMap;
    private Consumer<BlueMapAPI> onEnableConsumer;
    private Consumer<BlueMapAPI> onDisableConsumer;

    public BlueMapMarkerManager(IBarianEssentialsConfig config, IEssentialsDataProvider dataFetcher) {
        this.config = config;
        this.dataFetcher = dataFetcher;
    }

    public void init() {
        this.onEnableConsumer = api -> {
            this.blueMap = api;
            try {
                loadIcons();
            } catch (IOException e) {
                LOGGER.error("Failed to load marker icons into BlueMap", e);
            }
            refreshMarkers();
        };

        this.onDisableConsumer = api -> {
            this.blueMap = null;
        };

        BlueMapAPI.onEnable(this.onEnableConsumer);
        BlueMapAPI.onDisable(this.onDisableConsumer);

        BlueMapAPI.getInstance().ifPresent(api -> {
            this.blueMap = api;
            try {
                loadIcons();
            } catch (IOException e) {
                LOGGER.error("Failed to load marker icons into BlueMap", e);
            }
            refreshMarkers();
        });
    }

    public void shutdown() {
        if (onEnableConsumer != null) {
            BlueMapAPI.unregisterListener(onEnableConsumer);
        }
        if (onDisableConsumer != null) {
            BlueMapAPI.unregisterListener(onDisableConsumer);
        }
        removeMarkers();
        this.blueMap = null;
    }

    private void loadIcons() throws IOException {
        if (blueMap == null) return;
        if (config.isStoreIconsPerMap()) {
            for (BlueMapWorld world : blueMap.getWorlds()) {
                for (BlueMapMap map : world.getMaps()) {
                    copyResourceToBlueMapMap(map, ICON_RESOURCE_WARPS, ICON_ID_WARPS);
                    copyResourceToBlueMapMap(map, ICON_RESOURCE_HOMES, ICON_ID_HOMES);
                }
            }
        } else {
            copyResourceToBlueMapWebApp(ICON_RESOURCE_WARPS, ICON_ID_WARPS);
            copyResourceToBlueMapWebApp(ICON_RESOURCE_HOMES, ICON_ID_HOMES);
        }
    }

    private void copyResourceToBlueMapWebApp(final String fromResource, final String toAsset) throws IOException {
        java.nio.file.Path toPath = blueMap.getWebApp().getWebRoot().resolve("assets").resolve(toAsset);
        java.nio.file.Files.createDirectories(toPath.getParent());
        try (
                final InputStream in = getResourceStream(fromResource);
                final OutputStream out = java.nio.file.Files.newOutputStream(toPath, java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.TRUNCATE_EXISTING)
        ) {
            if (in == null) throw new IOException("Resource not found: " + fromResource);
            in.transferTo(out);
        }
    }

    private void copyResourceToBlueMapMap(final BlueMapMap map, final String fromResource, final String toAsset) throws IOException {
        try (
                final InputStream in = getResourceStream(fromResource);
                final OutputStream out = map.getAssetStorage().writeAsset(toAsset)
        ) {
            if (in == null) throw new IOException("Resource not found: " + fromResource);
            in.transferTo(out);
        }
    }

    public void refreshMarkers() {
        if (blueMap == null) {
            BlueMapAPI.getInstance().ifPresent(api -> this.blueMap = api);
        }
        if (blueMap == null) return;

        removeMarkers();
        addMarkers();
    }

    public void addMarkers() {
        if (blueMap == null || dataFetcher == null) return;

        if (config.isWarpsEnabled()) {
            addWarpMarkers();
        }
        if (config.isDimWarpsEnabled()) {
            addDimWarpMarkers();
        }
        if (config.isHomesEnabled()) {
            addHomeMarkers();
        }
    }

    private String getMarkerURL(final BlueMapMap map, final String id) {
        if (config.isStoreIconsPerMap()) {
            return map.getAssetStorage().getAssetUrl(id);
        } else {
            return "assets/" + id;
        }
    }

    private void addWarpMarkers() {
        Collection<WarpEntry> warps = dataFetcher.getWarps();
        if (warps == null || warps.isEmpty()) return;

        int count = 0;
        for (final WarpEntry warp : warps) {
            Optional<BlueMapWorld> worldOpt = findBlueMapWorld(warp.dimension());
            if (worldOpt.isPresent()) {
                worldOpt.get().getMaps().forEach(map -> {
                    final MarkerSet markerSetWarps = map.getMarkerSets().computeIfAbsent(MARKERSET_ID_WARPS, k -> MarkerSet.builder()
                            .label(MARKERSET_LABEL_WARPS)
                            .toggleable(config.isWarpsToggleable())
                            .defaultHidden(config.isWarpsDefaultHidden())
                            .sorting(config.getWarpsSorting())
                            .build());

                    String warpMarkerId = String.format("barian_warp:%s:%s", map.getName(), warp.name());
                    Vector3d warpMarkerPos = Vector3d.from(warp.x(), warp.y(), warp.z());
                    POIMarker warpMarker = POIMarker.builder()
                            .label(config.getWarpLabelFormat().replace("%warp%", warp.name()))
                            .icon(getMarkerURL(map, ICON_ID_WARPS), Vector2i.from(19, 19))
                            .position(warpMarkerPos)
                            .minDistance(config.getWarpsMinDistance())
                            .maxDistance(config.getWarpsMaxDistance())
                            .build();

                    markerSetWarps.getMarkers().put(warpMarkerId, warpMarker);
                });
                count++;
            }
        }
        LOGGER.debug("Loaded {} warps onto BlueMap", count);
    }

    private void addDimWarpMarkers() {
        Collection<WarpEntry> dimWarps = dataFetcher.getDimWarps();
        if (dimWarps == null || dimWarps.isEmpty()) return;

        int count = 0;
        for (final WarpEntry dimWarp : dimWarps) {
            Optional<BlueMapWorld> worldOpt = findBlueMapWorld(dimWarp.dimension());
            if (worldOpt.isPresent()) {
                worldOpt.get().getMaps().forEach(map -> {
                    final MarkerSet markerSetDimWarps = map.getMarkerSets().computeIfAbsent(MARKERSET_ID_DIMWARPS, k -> MarkerSet.builder()
                            .label(MARKERSET_LABEL_DIMWARPS)
                            .toggleable(config.isWarpsToggleable())
                            .defaultHidden(config.isWarpsDefaultHidden())
                            .sorting(config.getWarpsSorting() + 1)
                            .build());

                    String dimWarpMarkerId = String.format("barian_dimwarp:%s:%s", map.getName(), dimWarp.name());
                    Vector3d dimWarpMarkerPos = Vector3d.from(dimWarp.x(), dimWarp.y(), dimWarp.z());
                    POIMarker dimWarpMarker = POIMarker.builder()
                            .label(config.getDimWarpLabelFormat().replace("%dimwarp%", dimWarp.name()))
                            .icon(getMarkerURL(map, ICON_ID_WARPS), Vector2i.from(19, 19))
                            .position(dimWarpMarkerPos)
                            .minDistance(config.getWarpsMinDistance())
                            .maxDistance(config.getWarpsMaxDistance())
                            .build();

                    markerSetDimWarps.getMarkers().put(dimWarpMarkerId, dimWarpMarker);
                });
                count++;
            }
        }
        LOGGER.debug("Loaded {} dimension warps onto BlueMap", count);
    }

    private void addHomeMarkers() {
        Collection<HomeEntry> homes = dataFetcher.getHomes(config.isHomesOnlinePlayersOnly());
        if (homes == null || homes.isEmpty()) return;

        int count = 0;
        for (final HomeEntry home : homes) {
            Optional<BlueMapWorld> worldOpt = findBlueMapWorld(home.dimension());
            if (worldOpt.isPresent()) {
                worldOpt.get().getMaps().forEach(map -> {
                    final MarkerSet markerSetHomes = map.getMarkerSets().computeIfAbsent(MARKERSET_ID_HOMES, k -> MarkerSet.builder()
                            .label(MARKERSET_LABEL_HOMES)
                            .toggleable(config.isHomesToggleable())
                            .defaultHidden(config.isHomesDefaultHidden())
                            .sorting(config.getHomesSorting())
                            .build());

                    String homeMarkerId = String.format("barian_home:%s:%s", home.playerName(), home.homeName());
                    Vector3d homeMarkerPos = Vector3d.from(home.x(), home.y(), home.z());
                    POIMarker homeMarker = POIMarker.builder()
                            .label(config.getHomeLabelFormat()
                                    .replace("%home%", home.homeName())
                                    .replace("%player%", home.playerName()))
                            .icon(getMarkerURL(map, ICON_ID_HOMES), Vector2i.from(18, 18))
                            .position(homeMarkerPos)
                            .minDistance(config.getHomesMinDistance())
                            .maxDistance(config.getHomesMaxDistance())
                            .build();

                    markerSetHomes.getMarkers().put(homeMarkerId, homeMarker);
                });
                count++;
            }
        }
        LOGGER.debug("Loaded {} homes onto BlueMap", count);
    }

    public void removeMarkers() {
        if (blueMap == null) return;
        blueMap.getWorlds().forEach(blueMapWorld -> blueMapWorld.getMaps().forEach(map -> {
            map.getMarkerSets().remove(MARKERSET_ID_WARPS);
            map.getMarkerSets().remove(MARKERSET_ID_DIMWARPS);
            map.getMarkerSets().remove(MARKERSET_ID_HOMES);
        }));
    }

    private Optional<BlueMapWorld> findBlueMapWorld(String worldIdentifier) {
        if (worldIdentifier == null || blueMap == null) return Optional.empty();

        // 1. Try UUID
        try {
            UUID uuid = UUID.fromString(worldIdentifier);
            Optional<BlueMapWorld> worldByUuid = blueMap.getWorld(uuid);
            if (worldByUuid.isPresent()) return worldByUuid;
        } catch (IllegalArgumentException ignored) {
        }

        // 2. Direct lookup
        Optional<BlueMapWorld> direct = blueMap.getWorld(worldIdentifier);
        if (direct.isPresent()) return direct;

        // 3. Fallback match by normalized name
        String normalizedId = normalizeDimension(worldIdentifier);
        for (BlueMapWorld world : blueMap.getWorlds()) {
            String wId = world.getId();
            String normalizedWId = normalizeDimension(wId);
            if (wId.equalsIgnoreCase(worldIdentifier) || normalizedWId.equalsIgnoreCase(normalizedId)) {
                return Optional.of(world);
            }
            for (BlueMapMap map : world.getMaps()) {
                if (map.getId().equalsIgnoreCase(worldIdentifier) || map.getId().equalsIgnoreCase(normalizedId)) {
                    return Optional.of(world);
                }
            }
        }

        // 4. Overworld fallback
        if (normalizedId.equals("overworld") || normalizedId.equals("world")) {
            for (BlueMapWorld world : blueMap.getWorlds()) {
                String normalizedWId = normalizeDimension(world.getId());
                if (normalizedWId.contains("overworld") || normalizedWId.equals("world")) {
                    return Optional.of(world);
                }
            }
            if (!blueMap.getWorlds().isEmpty()) {
                return blueMap.getWorlds().stream().findFirst();
            }
        }

        return Optional.empty();
    }

    private String normalizeDimension(String id) {
        if (id == null) return "";
        String s = id.toLowerCase().trim();
        if (s.startsWith("minecraft:")) s = s.substring(10);
        return s.replace("/", "_").replace(":", "_");
    }

    private InputStream getResourceStream(String name) {
        return getClass().getClassLoader().getResourceAsStream(name);
    }
}
