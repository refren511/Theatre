package com.example.theatre;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class TextFile {
    public static List<String> read(String fileName) {
        Path path = Path.of(fileName);
        if (!Files.exists(path)) return new ArrayList<>();
        try {
            return Files.readAllLines(path, StandardCharsets.UTF_8).stream()\n                    .filter(line -> !line.isBlank() && !line.startsWith("#"))\n                    .toList();
        } catch (IOException e) {
            System.out.println("Ошибка чтения " + fileName + ": " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public static void write(String fileName, List<String> lines) {
        try {
            Files.write(Path.of(fileName), lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.out.println("Ошибка записи " + fileName + ": " + e.getMessage());
        }
    }
}