package tw.yuaner.bmbarianessentials.forge.config;

import net.minecraftforge.common.ForgeConfigSpec;
import org.apache.commons.lang3.tuple.Pair;
import tw.yuaner.bmbarianessentials.core.api.IBarianEssentialsConfig;

public class ForgeConfig implements IBarianEssentialsConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfig INSTANCE;

    public final ForgeConfigSpec.LongValue updateInterval;
    public final ForgeConfigSpec.BooleanValue storeIconsPerMap;

    // Warps
    public final ForgeConfigSpec.BooleanValue warpsEnabled;
    public final ForgeConfigSpec.ConfigValue<String> warpLabelFormat;
    public final ForgeConfigSpec.BooleanValue warpsToggleable;
    public final ForgeConfigSpec.BooleanValue warpsDefaultHidden;
    public final ForgeConfigSpec.IntValue warpsSorting;
    public final ForgeConfigSpec.DoubleValue warpsMinDistance;
    public final ForgeConfigSpec.DoubleValue warpsMaxDistance;

    // DimWarps (Dimension spawns)
    public final ForgeConfigSpec.BooleanValue dimWarpsEnabled;
    public final ForgeConfigSpec.ConfigValue<String> dimWarpLabelFormat;

    // Homes
    public final ForgeConfigSpec.BooleanValue homesEnabled;
    public final ForgeConfigSpec.ConfigValue<String> homeLabelFormat;
    public final ForgeConfigSpec.BooleanValue homesOnlinePlayersOnly;
    public final ForgeConfigSpec.BooleanValue homesToggleable;
    public final ForgeConfigSpec.BooleanValue homesDefaultHidden;
    public final ForgeConfigSpec.IntValue homesSorting;
    public final ForgeConfigSpec.DoubleValue homesMinDistance;
    public final ForgeConfigSpec.DoubleValue homesMaxDistance;

    static {
        Pair<ForgeConfig, ForgeConfigSpec> pair = new ForgeConfigSpec.Builder().configure(ForgeConfig::new);
        INSTANCE = pair.getLeft();
        SPEC = pair.getRight();
    }

    public ForgeConfig(ForgeConfigSpec.Builder builder) {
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
