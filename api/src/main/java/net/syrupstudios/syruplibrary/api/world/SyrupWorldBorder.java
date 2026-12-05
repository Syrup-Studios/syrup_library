package net.syrupstudios.syruplibrary.api.world;

/**
 * The center and bounds of a dimension's world border.
 *
 * @param centerX the X coordinate of the border center
 * @param centerZ the Z coordinate of the border center
 * @param minX the minimum X coordinate inside the border
 * @param maxX the maximum X coordinate inside the border
 * @param minZ the minimum Z coordinate inside the border
 * @param maxZ the maximum Z coordinate inside the border
 */
public record SyrupWorldBorder(
        double centerX,
        double centerZ,
        double minX,
        double maxX,
        double minZ,
        double maxZ
) {
}
