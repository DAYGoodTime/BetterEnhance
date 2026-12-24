package com.day.betterexperience.client.hivetracker;

import net.minecraft.util.StatCollector;

/** Forestry's world-generation variants. Metadata 0 (legacy) and 8 (swarmer) are deliberately absent. */
enum HiveType {

    FOREST(1, 0x80E68F),
    MEADOWS(2, 0xFFE36F),
    MODEST(3, 0xFFAE59),
    TROPICAL(4, 0xFF8181),
    ENDER(5, 0xD39AFF),
    WINTRY(6, 0x96DCFF),
    MARSHY(7, 0x54E2CB);

    final int metadata;
    final int color;

    HiveType(int metadata, int color) {
        this.metadata = metadata;
        this.color = color;
    }

    String displayName() {
        return StatCollector.translateToLocal("tile.for.beehives." + metadata + ".name");
    }

    static HiveType fromMetadata(int metadata) {
        for (HiveType type : values()) {
            if (type.metadata == metadata) return type;
        }
        return null;
    }
}
