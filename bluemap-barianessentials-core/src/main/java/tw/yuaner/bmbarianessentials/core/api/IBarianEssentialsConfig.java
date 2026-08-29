package tw.yuaner.bmbarianessentials.core.api;

/**
 * Common configuration interface for BlueMap Barian Essentials.
 */
public interface IBarianEssentialsConfig {
    long getUpdateInterval();

    boolean isStoreIconsPerMap();

    // Warps
    boolean isWarpsEnabled();

    String getWarpLabelFormat();

    boolean isWarpsToggleable();

    boolean isWarpsDefaultHidden();

    int getWarpsSorting();

    double getWarpsMinDistance();

    double getWarpsMaxDistance();

    // DimWarps (Dimension spawns)
    boolean isDimWarpsEnabled();

    String getDimWarpLabelFormat();

    // Homes
    boolean isHomesEnabled();

    String getHomeLabelFormat();

    boolean isHomesOnlinePlayersOnly();

    boolean isHomesToggleable();

    boolean isHomesDefaultHidden();

    int getHomesSorting();

    double getHomesMinDistance();

    double getHomesMaxDistance();
}
