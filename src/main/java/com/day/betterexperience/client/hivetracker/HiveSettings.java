package com.day.betterexperience.client.hivetracker;

import java.io.File;
import java.util.EnumSet;
import java.util.Locale;

import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;

import cpw.mods.fml.common.Loader;

final class HiveSettings {

    private final Configuration config = new Configuration(
        new File(
            Loader.instance()
                .getConfigDir(),
            "hivetracker.cfg"));
    final EnumSet<HiveType> selected = EnumSet.noneOf(HiveType.class);
    boolean nearestOnly;

    HiveSettings() {
        for (HiveType type : HiveType.values()) {
            if (property(type).getBoolean(true)) selected.add(type);
        }
        nearestOnly = config.get("display", "nearestOnly", false)
            .getBoolean(false);
    }

    private Property property(HiveType type) {
        return config.get(
            "hives",
            type.name()
                .toLowerCase(Locale.ROOT),
            true);
    }

    void save() {
        for (HiveType type : HiveType.values()) {
            property(type).setValue(selected.contains(type));
        }
        config.get("display", "nearestOnly", false)
            .setValue(nearestOnly);
        config.save();
    }
}
