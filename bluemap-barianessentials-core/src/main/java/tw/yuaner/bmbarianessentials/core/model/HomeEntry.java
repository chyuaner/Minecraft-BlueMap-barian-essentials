package tw.yuaner.bmbarianessentials.core.model;

import java.util.UUID;

/**
 * Represents a player's home destination.
 *
 * @param homeName The home name
 * @param playerName The player's display/username
 * @param playerUuid The player's unique UUID
 * @param dimension The dimension identifier (e.g. "minecraft:overworld")
 * @param x The X coordinate
 * @param y The Y coordinate
 * @param z The Z coordinate
 */
public record HomeEntry(
        String homeName,
        String playerName,
        UUID playerUuid,
        String dimension,
        double x,
        double y,
        double z
) {
}
