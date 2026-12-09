package com.example.theatre;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class EventManager {

    private static final String FILE = "events.txt";
    private static final List<TheatreEvent> events = new ArrayList<>();

    public static List<TheatreEvent> getAll() {
        load();
        return events;
    }

    public static void load() {
        events.clear();

        for (String line : TextFile.read(FILE)) {
            String[] parts = line.split(";", -1);

            try {
                if (parts.length >= 8) {
                    LocalDate premiereDate = null;

                    if (!parts[4].isBlank()) {
                        premiereDate = LocalDate.parse(parts[4]);
                    }

                    TheatreEvent event = new TheatreEvent(
                            Integer.parseInt(parts[0]),
                            parts[1],
                            parts[2],
                            parts[3],
                            premiereDate,
                            parts[5],
                            LocalDateTime.parse(parts[6]),
                            parts[7]
                    );

                    events.add(event);
                }
            } catch (Exception e) {
                System.out.println("Не удалось прочитать мероприятие: " + line);
            }
        }
    }

    private static String toFileLine(TheatreEvent event) {
        return event.getId() + ";"
                + TextFile.clean(event.getTitle()) + ";"
                + event.getType() + ";"
                + TextFile.clean(event.getDirector()) + ";"
                + (event.getPremiereDate() == null ? "" : event.getPremiereDate()) + ";"
                + TextFile.clean(event.getDescription()) + ";"
                + event.getDateTime() + ";"
                + event.getHallId();
    }

    public static void save() {
        List<String> lines = new ArrayList<>();

        for (TheatreEvent event : events) {
            lines.add(toFileLine(event));
        }

        TextFile.write(FILE, lines);
    }

    public static void add(TheatreEvent event) {
        load();
        events.add(event);
        save();
    }

    public static void update(TheatreEvent event) {
        load();

        for (int i = 0; i < events.size(); i++) {
            if (events.get(i).getId() == event.getId()) {
                events.set(i, event);
                break;
            }
        }

        save();
    }

    public static void delete(int id) {
        load();
        events.removeIf(event -> event.getId() == id);
        save();
    }

    public static TheatreEvent find(int id) {
        for (TheatreEvent event : getAll()) {
            if (event.getId() == id) {
                return event;
            }
        }

        return null;
    }

    public static int nextId() {
        return TextFile.nextId(FILE);
    }
}
