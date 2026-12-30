package ru.spark108.social;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.spark108.core.ConfigManager;
import ru.spark108.core.ConfigTestAccess;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static ru.spark108.social.HaloAlignment.*;

class SocialConfigTest {
    @Test
    void importsAllPositionsAndPublishesOnlyValidChanges(@TempDir Path root) throws IOException {
        Path directory = Files.createDirectories(root.resolve("spark108/social"));
        Path legacy = directory.resolve("config.yml");
        Path target = directory.resolve("config.json");
        SocialConfig.migrate(directory);
        assertFalse(Files.exists(target));
        String source = """
                allow_spectator_interaction: true # allow trading
                halo_labels:
                  head_left: right
                  head_right: LEFT
                  body_left: center
                  body_right: right
                  legs_left: invalid
                  legs_right: left
                """;
        Files.writeString(legacy, source);
        var updates = new AtomicInteger();
        ConfigTestAccess.initialize(root);
        SocialConfig.register(root, updates::incrementAndGet);
        var section = ConfigManager.get("social");
        var label = ConfigTestAccess.catalogLabel(section);
        assertEquals("Взаимодействие с игроками", label.title());
        assertFalse(label.description().isEmpty());
        var file = ConfigTestAccess.open(section);
        assertEquals(section.getKeys(), file.labels.keySet());
        assertEquals(section.getKeys(), file.values().keySet());
        var titles = new java.util.HashSet<String>();
        file.labels.values().forEach(field -> {
            assertFalse(field.title().isBlank());
            assertFalse(field.description().isBlank());
            assertTrue(titles.add(field.title()));
        });
        assertEquals(7, section.getKeys().size());
        assertTrue(SocialConfig.spectatorInteraction());
        assertEquals(List.of(RIGHT, LEFT, CENTER, RIGHT, CONTOUR, LEFT), SocialConfig.settings().alignments());
        assertEquals(source, Files.readString(legacy));
        assertEquals(0, updates.get());

        ConfigTestAccess.reset(section, "allow_spectator_interaction");
        ConfigTestAccess.reset(section, "halo_head_left");
        SocialConfig.migrate(directory);
        ConfigTestAccess.reload(section);
        assertFalse(SocialConfig.settings().spectatorInteraction());
        assertEquals(CONTOUR, SocialConfig.settings().alignments().getFirst());
        assertEquals(3, updates.get());

        Files.writeString(target, Files.readString(target).replace("center", "invalid"));
        assertThrows(IOException.class, () -> ConfigTestAccess.reload(section));
        assertEquals(CENTER, SocialConfig.settings().alignments().get(HaloPosition.BODY_LEFT.ordinal()));
        assertEquals(3, updates.get());
    }
}
