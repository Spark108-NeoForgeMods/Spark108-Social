package ru.spark108.core;

import java.io.IOException;
import java.nio.file.Path;

public final class ConfigTestAccess {
    public static void initialize(Path root) {
        ConfigManager.initialize(root);
    }

    public static void reset(ConfigurationSection section, String key) throws IOException {
        section.reset(key);
    }

    public static void reload(ConfigurationSection section) throws IOException {
        section.reload();
    }
}
