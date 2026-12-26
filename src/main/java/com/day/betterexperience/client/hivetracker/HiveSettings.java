package com.day.betterexperience.client.hivetracker;

import java.io.File;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;

import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;

import cpw.mods.fml.common.Loader;

final class HiveSettings {

    private final Configuration config = new Configuration(
        new File(
            Loader.instance()
                .getConfigDir(),
            "hivetracker.cfg"));
    private final Set<HiveType> available;
    final EnumSet<HiveType> selected = EnumSet.noneOf(HiveType.class);
    boolean nearestOnly;

    HiveSettings(Set<HiveType> available) {
        this.available = available;
        for (HiveType type : available) {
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
        for (HiveType type : available) {
            property(type).setValue(selected.contains(type));
        }
        config.get("display", "nearestOnly", false)
            .setValue(nearestOnly);
        config.save();
    }
}
