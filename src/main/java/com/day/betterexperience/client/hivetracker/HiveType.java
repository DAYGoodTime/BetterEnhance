package com.day.betterexperience.client.hivetracker;

import java.util.Locale;

import net.minecraft.block.Block;
import net.minecraft.util.StatCollector;

import cpw.mods.fml.common.registry.GameRegistry;

enum HiveType {

    // Forestry's legacy (0) and swarmer (8) variants are not tracked.
    FOREST(Source.FORESTRY, 1, 0x80E68F),
    MEADOWS(Source.FORESTRY, 2, 0xFFE36F),
    MODEST(Source.FORESTRY, 3, 0xFFAE59),
    TROPICAL(Source.FORESTRY, 4, 0xFF8181),
    ENDER(Source.FORESTRY, 5, 0xD39AFF),
    WINTRY(Source.FORESTRY, 6, 0x96DCFF),
    MARSHY(Source.FORESTRY, 7, 0x54E2CB),

    WATER(Source.EXTRA_BEES, 0, 0x57B9FF),
    ROCK(Source.EXTRA_BEES, 1, 0xB5BDC9),
    NETHER(Source.EXTRA_BEES, 2, 0xE96760),
    MARBLE(Source.EXTRA_BEES, 3, 0xF4EDDD),

    CURIOUS(Source.MAGIC_BEES, 0, 0xEFBBF4),
    UNUSUAL(Source.MAGIC_BEES, 1, 0x9DCF78),
    RESONANT(Source.MAGIC_BEES, 2, 0xF7D25A),
    DEEP(Source.MAGIC_BEES, 3, 0x779BE6),
    INFERNAL(Source.MAGIC_BEES, 4, 0xFF793F),
    OBLIVION(Source.MAGIC_BEES, 5, 0xAC87E3);

    private final Source source;
    private final String translationKey;
    final int metadata;
    final int color;

    HiveType(Source source, int metadata, int color) {
        this.source = source;
        this.metadata = metadata;
        this.color = color;
        translationKey = switch (source) {
            case FORESTRY -> "tile.for.beehives." + metadata + ".name";
            case EXTRA_BEES -> "extrabees.block.hive." + metadata;
            case MAGIC_BEES -> "tile.hive." + name().toLowerCase(Locale.ROOT) + ".name";
        };
    }

    Block findBlock() {
        return GameRegistry.findBlock(source.modId, source.blockName);
    }

    String displayName() {
        return StatCollector.translateToLocal(translationKey);
    }

    private enum Source {

        FORESTRY("Forestry", "beehives"),
        EXTRA_BEES("ExtraBees", "hive"),
        MAGIC_BEES("MagicBees", "hive");

        private final String modId;
        private final String blockName;

        Source(String modId, String blockName) {
            this.modId = modId;
            this.blockName = blockName;
        }
    }
}
