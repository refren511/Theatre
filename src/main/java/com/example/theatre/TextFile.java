package com.example.theatre;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
public class TextFile {
    public static List<String> read(String name) {
        try { Path p=Path.of(name); if (!Files.exists(p)) Files.createFile(p); return Files.readAllLines(p, StandardCharsets.UTF_8); }
        catch(IOException e) { throw new RuntimeException("Не удалось прочитать "+name, e); }
    }
    public static void write(String name, List<String> lines) {
        try { Files.write(Path.of(name), lines, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING); }
        catch(IOException e) { throw new RuntimeException("Не удалось сохранить "+name, e); }
    }
    public static void append(String name, String line) {
        try { Files.writeString(Path.of(name), line+System.lineSeparator(), StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND); }
        catch(IOException e) { throw new RuntimeException("Не удалось записать "+name, e); }
    }
    public static int nextId(String name) {
        int max=0; for(String s:read(name)) { String[] p=s.split(";",-1); try { max=Math.max(max,Integer.parseInt(p[0])); } catch(Exception ignored){} } return max+1;
    }
    public static String clean(String s) { return s==null ? "" : s.replace(";", ",").replace("\n"," ").trim(); }
}