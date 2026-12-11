package net.syrupstudios.syruplibrary.api.client;

/**
 * The pattern and material of an armor trim.
 *
 * @param patternAssetId trim pattern asset ID
 * @param materialId trim material registry ID
 * @param color RGB color from the material description style, or {@code 0xFFFFFF} if it has no color
 */
public record SyrupArmorTrim(String patternAssetId, String materialId, int color) {}
