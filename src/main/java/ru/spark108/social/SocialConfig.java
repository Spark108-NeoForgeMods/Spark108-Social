package ru.spark108.social;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import net.minecraft.world.entity.player.Player;
import ru.spark108.core.ConfigManager;
import ru.spark108.core.ConfigurationSection;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;

final class SocialConfig {
    private static final String SPECTATOR = "allow_spectator_interaction";
    private static final ConfigurationSection CONFIG = new ConfigurationSection("social")
            .describe("Взаимодействие с игроками", "Доступ наблюдателей к меню и выравнивание подписей вокруг игрока.")
            .add(SPECTATOR, false, "Доступ наблюдателей",
                    "Разрешает наблюдателям открывать меню игрока, переводить деньги и обмениваться предметами при наличии прав.");

    private SocialConfig() {}

    static void register(Path directory, Runnable onChange) {
        for (HaloPosition position : HaloPosition.values()) {
            CONFIG.add(key(position), HaloAlignment.CONTOUR, title(position),
                    "Режим contour повторяет контур игрока, center выравнивает строки по центру, left и right — по левому и правому краю.");
        }
        try {
            migrate(directory.resolve("spark108/social"));
        } catch (IOException failure) {
            throw new UncheckedIOException("Не удалось перенести настройки Spark108-Social", failure);
        }
        ConfigManager.register(CONFIG);
        CONFIG.addChangeListener(section -> onChange.run());
    }

    private static String key(HaloPosition position) {
        return "halo_" + position.configKey();
    }

    private static String title(HaloPosition position) {
        return switch (position) {
            case HEAD_LEFT -> "Подписи слева от головы";
            case HEAD_RIGHT -> "Подписи справа от головы";
            case BODY_LEFT -> "Подписи слева от туловища";
            case BODY_RIGHT -> "Подписи справа от туловища";
            case LEGS_LEFT -> "Подписи слева от ног";
            case LEGS_RIGHT -> "Подписи справа от ног";
        };
    }

    static void migrate(Path directory) throws IOException {
        Path legacy = directory.resolve("config.yml");
        Path target = directory.resolve("config.json");
        if (Files.exists(target) || !Files.isRegularFile(legacy)) return;

        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        JsonObject settings = new JsonObject();
        settings.addProperty(SPECTATOR, false);
        for (HaloPosition position : HaloPosition.values()) {
            settings.add(key(position), gson.toJsonTree(HaloAlignment.CONTOUR));
        }
        boolean labels = false;
        for (String raw : Files.readAllLines(legacy)) {
            String line = raw.split("#", 2)[0].stripTrailing();
            if (line.isBlank()) continue;
            if (!Character.isWhitespace(line.charAt(0))) {
                labels = line.equals("halo_labels:");
                if (line.startsWith(SPECTATOR + ":")) {
                    settings.addProperty(SPECTATOR, Boolean.parseBoolean(line.substring(SPECTATOR.length() + 1).strip()));
                }
            } else if (labels) {
                String[] pair = line.stripLeading().split(":", 2);
                if (pair.length != 2) continue;
                for (HaloPosition position : HaloPosition.values()) {
                    if (pair[0].equals(position.configKey())) {
                        settings.add(key(position), gson.toJsonTree(HaloAlignment.parse(pair[1])));
                    }
                }
            }
        }
        Files.writeString(target, gson.toJson(settings), StandardOpenOption.CREATE_NEW);
    }

    static boolean allows(Player player) {
        return !player.isSpectator() || spectatorInteraction();
    }

    static boolean spectatorInteraction() {
        return CONFIG.get(SPECTATOR, Boolean.class);
    }

    static SocialPackets.ClientSettings settings() {
        var alignments = Arrays.stream(HaloPosition.values())
                .map(position -> CONFIG.get(key(position), HaloAlignment.class)).toList();
        return new SocialPackets.ClientSettings(spectatorInteraction(), alignments);
    }
}
