package ru.spark108.core;

import java.io.IOException;
import java.nio.file.Path;

public final class ConfigTestAccess {
    public static void initialize(Path root) {
        ConfigManager.initialize(root);
    }

    public static ConfigurationSection.Display catalogLabel(ConfigurationSection section) {
        return ConfigEditor.decode(ConfigEditor.catalog(id -> id)).labels.get(section.address());
    }

    public static ConfigEditor.Response open(ConfigurationSection section) {
        String request = ConfigEditor.request(section.address(), -1, null, null);
        return ConfigEditor.decode(ConfigEditor.handle(true, request));
    }

    public static void reset(ConfigurationSection section, String key) throws IOException {
        section.reset(key);
    }

    public static void reload(ConfigurationSection section) throws IOException {
        section.reload();
    }
}
