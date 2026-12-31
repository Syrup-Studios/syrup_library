package net.syrupstudios.syruplibrary.api.client;

/**
 * An item equipped in an armor slot.
 *
 * @param slot occupied armor slot
 * @param itemId item registry ID
 * @param assetId armor material or equipment asset ID, or null if no armor asset is available for this slot
 * @param armorPoints armor points the item gives in this slot, or zero if it is not armor for this slot
 * @param glint whether the item has a glint
 * @param damage current item damage
 * @param dyeColor leather armor RGB color, including the default for undyed leather, or null for other items
 * @param trim armor trim, or null if there is no trim
 */
public record SyrupArmorPiece(
        SyrupArmorSlot slot,
        String itemId,
        String assetId,
        int armorPoints,
        boolean glint,
        int damage,
        Integer dyeColor,
        SyrupArmorTrim trim) {}
