package net.syrupstudios.syruplibrary.api.client;

import java.util.List;

/** The local client player. */
public interface SyrupClientPlayer {
    /** Returns the player's armor value. */
    int armorValue();

    /** Returns one piece per occupied armor slot in feet, legs, chest, head order. */
    List<SyrupArmorPiece> armor();
}
