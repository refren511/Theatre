package com.example.theatre;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

public class TextFile {

    public static List<String> read(String name) {
        Path path = Path.of(name);

        try {
            if (!Files.exists(path)) {
                Files.createFile(path);
            }

            return Files.readAllLines(path, StandardCharsets.UTF_8);

        } catch (IOException e) {
            throw new RuntimeException("Не удалось прочитать файл " + name, e);
        }
    }

    public static void write(String name, List<String> lines) {
        Path path = Path.of(name);

        try {
            Files.write(
                    path,
                    lines,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING
            );

        } catch (IOException e) {
            throw new RuntimeException("Не удалось сохранить файл " + name, e);
        }
    }

    public static void append(String name, String line) {
        Path path = Path.of(name);

        try {
            Files.writeString(
                    path,
                    line + System.lineSeparator(),
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );

        } catch (IOException e) {
            throw new RuntimeException("Не удалось записать файл " + name, e);
        }
    }

    public static int nextId(String name) {
        int maxId = 0;

        for (String line : read(name)) {
            String[] parts = line.split(";", -1);

            try {
                int id = Integer.parseInt(parts[0]);

                if (id > maxId) {
                    maxId = id;
                }
            } catch (Exception e) {
                // Пропускаем пустые и некорректные строки.
            }
        }

        return maxId + 1;
    }

    public static String clean(String value) {
        if (value == null) {
            return "";
        }

        return value.replace(";", ",")
                .replace("\n", " ")
                .trim();
    }
}
