package com.matthewperiut.entris;

import com.matthewperiut.entris.Payloads.Config;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** config/entris/config.txt, re-read on every use so it can be edited while the server runs. */
public class EntrisConfig {
    public static final Config DEFAULTS = new Config(1000, 6, true, "mending,frost_walker,swift_sneak,soul_speed,curse");

    private static Path file;

    public static void init(Path configDir) {
        file = configDir.resolve("entris").resolve("config.txt");
        if (Files.exists(file))
            return;
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, """
                    # Points needed per enchantment level
                    pointsPerEnchant=1000
                    # Seconds of play per XP level spent
                    secondsPerLevel=6
                    # Show the "Take Me Back!" button for vanilla enchanting
                    allowNormalEnchanting=true
                    # Comma separated. Full ids (minecraft:mending) match exactly, anything else matches part of the name
                    disabledEnchantments=mending,frost_walker,swift_sneak,soul_speed,curse
                    """);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static Config load() {
        Properties properties = new Properties();
        try (Reader reader = Files.newBufferedReader(file)) {
            properties.load(reader);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return new Config(
                positive(properties.getProperty("pointsPerEnchant"), DEFAULTS.pointsPerEnchant()),
                positive(properties.getProperty("secondsPerLevel"), DEFAULTS.secondsPerLevel()),
                Boolean.parseBoolean(properties.getProperty("allowNormalEnchanting", "true").trim()),
                properties.getProperty("disabledEnchantments", DEFAULTS.disabledEnchantments()));
    }

    private static int positive(String value, int fallback) {
        try {
            return Math.max(1, Integer.parseInt(value.trim()));
        } catch (RuntimeException e) {
            return fallback;
        }
    }
}
