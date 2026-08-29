package tw.yuaner.bmbarianessentials.core.model;

/**
 * Represents a warp point destination.
 *
 * @param name The warp name
 * @param dimension The dimension identifier (e.g. "minecraft:overworld")
 * @param x The X coordinate
 * @param y The Y coordinate
 * @param z The Z coordinate
 */
public record WarpEntry(String name, String dimension, double x, double y, double z) {
}
