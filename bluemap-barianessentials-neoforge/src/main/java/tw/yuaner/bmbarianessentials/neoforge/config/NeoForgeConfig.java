package tw.yuaner.bmbarianessentials.neoforge.config;

import net.neoforged.neoforge.common.ModConfigSpec;
import org.apache.commons.lang3.tuple.Pair;
import tw.yuaner.bmbarianessentials.core.api.IBarianEssentialsConfig;

public class NeoForgeConfig implements IBarianEssentialsConfig {
    public static final ModConfigSpec SPEC;
    public static final NeoForgeConfig INSTANCE;

    public final ModConfigSpec.LongValue updateInterval;
    public final ModConfigSpec.BooleanValue storeIconsPerMap;

    // Warps
    public final ModConfigSpec.BooleanValue warpsEnabled;
    public final ModConfigSpec.ConfigValue<String> warpLabelFormat;
    public final ModConfigSpec.BooleanValue warpsToggleable;
    public final ModConfigSpec.BooleanValue warpsDefaultHidden;
    public final ModConfigSpec.IntValue warpsSorting;
    public final ModConfigSpec.DoubleValue warpsMinDistance;
    public final ModConfigSpec.DoubleValue warpsMaxDistance;

    // DimWarps (Dimension spawns)
    public final ModConfigSpec.BooleanValue dimWarpsEnabled;
    public final ModConfigSpec.ConfigValue<String> dimWarpLabelFormat;

    // Homes
    public final ModConfigSpec.BooleanValue homesEnabled;
    public final ModConfigSpec.ConfigValue<String> homeLabelFormat;
    public final ModConfigSpec.BooleanValue homesOnlinePlayersOnly;
    public final ModConfigSpec.BooleanValue homesToggleable;
    public final ModConfigSpec.BooleanValue homesDefaultHidden;
    public final ModConfigSpec.IntValue homesSorting;
    public final ModConfigSpec.DoubleValue homesMinDistance;
    public final ModConfigSpec.DoubleValue homesMaxDistance;

    static {
        Pair<NeoForgeConfig, ModConfigSpec> pair = new ModConfigSpec.Builder().configure(NeoForgeConfig::new);
        INSTANCE = pair.getLeft();
        SPEC = pair.getRight();
    }

    public NeoForgeConfig(ModConfigSpec.Builder builder) {
        builder.comment("General settings").push("general");
        updateInterval = builder.comment("Update interval in seconds")
                .defineInRange("updateInterval", 300L, 1L, Long.MAX_VALUE);
        storeIconsPerMap = builder.comment("Store icons per map instead of globally in webapp")
                .define("storeIconsPerMap", false);
        builder.pop();

        builder.comment("Warp markers settings").push("warps");
        warpsEnabled = builder.comment("Enable warp markers")
                .define("enabled", true);
        warpLabelFormat = builder.comment("Warp label format (%warp%)")
                .define("label", "%warp%");
        warpsToggleable = builder.comment("Whether warp markers can be toggled on/off in map UI")
                .define("toggleable", true);
        warpsDefaultHidden = builder.comment("Whether warp markers are hidden by default")
                .define("defaultHidden", false);
        warpsSorting = builder.comment("Sorting order of warps layer")
                .defineInRange("sorting", 0, 0, Integer.MAX_VALUE);
        warpsMinDistance = builder.comment("Minimum view distance for warps")
                .defineInRange("minDistance", 0.0, 0.0, Double.MAX_VALUE);
        warpsMaxDistance = builder.comment("Maximum view distance for warps")
                .defineInRange("maxDistance", (double) Integer.MAX_VALUE, 0.0, Double.MAX_VALUE);
        builder.pop();

        builder.comment("Dimension warp markers settings").push("dimwarps");
        dimWarpsEnabled = builder.comment("Enable dimension warp (spawn) markers")
                .define("enabled", true);
        dimWarpLabelFormat = builder.comment("Dimension warp label format (%dimwarp%)")
                .define("label", "[Dim] %dimwarp%");
        builder.pop();

        builder.comment("Home markers settings").push("homes");
        homesEnabled = builder.comment("Enable home markers")
                .define("enabled", true);
        homeLabelFormat = builder.comment("Home label format (%home%, %player%)")
                .define("label", "%home% (%player%'s home)");
        homesOnlinePlayersOnly = builder.comment("Only show homes for online players")
                .define("onlinePlayersOnly", true);
        homesToggleable = builder.comment("Whether home markers can be toggled on/off in map UI")
                .define("toggleable", true);
        homesDefaultHidden = builder.comment("Whether home markers are hidden by default")
                .define("defaultHidden", false);
        homesSorting = builder.comment("Sorting order of homes layer")
                .defineInRange("sorting", 0, 0, Integer.MAX_VALUE);
        homesMinDistance = builder.comment("Minimum view distance for homes")
                .defineInRange("minDistance", 0.0, 0.0, Double.MAX_VALUE);
        homesMaxDistance = builder.comment("Maximum view distance for homes")
                .defineInRange("maxDistance", (double) Integer.MAX_VALUE, 0.0, Double.MAX_VALUE);
        builder.pop();
    }

    @Override
    public long getUpdateInterval() {
        return updateInterval.get();
    }

    @Override
    public boolean isStoreIconsPerMap() {
        return storeIconsPerMap.get();
    }

    @Override
    public boolean isWarpsEnabled() {
        return warpsEnabled.get();
    }

    @Override
    public String getWarpLabelFormat() {
        return warpLabelFormat.get();
    }

    @Override
    public boolean isWarpsToggleable() {
        return warpsToggleable.get();
    }

    @Override
    public boolean isWarpsDefaultHidden() {
        return warpsDefaultHidden.get();
    }

    @Override
    public int getWarpsSorting() {
        return warpsSorting.get();
    }

    @Override
    public double getWarpsMinDistance() {
        return warpsMinDistance.get();
    }

    @Override
    public double getWarpsMaxDistance() {
        return warpsMaxDistance.get();
    }

    @Override
    public boolean isDimWarpsEnabled() {
        return dimWarpsEnabled.get();
    }

    @Override
    public String getDimWarpLabelFormat() {
        return dimWarpLabelFormat.get();
    }

    @Override
    public boolean isHomesEnabled() {
        return homesEnabled.get();
    }

    @Override
    public String getHomeLabelFormat() {
        return homeLabelFormat.get();
    }

    @Override
    public boolean isHomesOnlinePlayersOnly() {
        return homesOnlinePlayersOnly.get();
    }

    @Override
    public boolean isHomesToggleable() {
        return homesToggleable.get();
    }

    @Override
    public boolean isHomesDefaultHidden() {
        return homesDefaultHidden.get();
    }

    @Override
    public int getHomesSorting() {
        return homesSorting.get();
    }

    @Override
    public double getHomesMinDistance() {
        return homesMinDistance.get();
    }

    @Override
    public double getHomesMaxDistance() {
        return homesMaxDistance.get();
    }
}
