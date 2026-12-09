package com.example.theatre;

import java.util.ArrayList;
import java.util.List;

public class ActorManager {

    private static final String FILE = "actors.txt";
    private static final List<Actor> actors = new ArrayList<>();

    public static List<Actor> getAll() {
        actors.clear();

        for (String line : TextFile.read(FILE)) {
            String[] parts = line.split(";", -1);

            try {
                if (parts.length >= 4) {
                    Actor actor = new Actor(
                            Integer.parseInt(parts[0]),
                            parts[1],
                            Integer.parseInt(parts[2]),
                            parts[3]
                    );

                    actors.add(actor);
                }
            } catch (Exception e) {
                System.out.println("Не удалось прочитать актёра: " + line);
            }
        }

        return actors;
    }

    public static void save() {
        List<String> lines = new ArrayList<>();

        for (Actor actor : actors) {
            lines.add(
                    actor.getId() + ";"
                            + TextFile.clean(actor.getFullName()) + ";"
                            + actor.getExperience() + ";"
                            + TextFile.clean(actor.getMainRoles())
            );
        }

        TextFile.write(FILE, lines);
    }

    public static void add(Actor actor) {
        getAll();

        for (Actor savedActor : actors) {
            if (savedActor.getFullName().equalsIgnoreCase(actor.getFullName())) {
                throw new IllegalStateException("Актёр с таким ФИО уже существует.");
            }
        }

        actors.add(actor);
        save();
    }

    public static void update(Actor actor) {
        getAll();

        for (Actor savedActor : actors) {
            if (savedActor.getId() != actor.getId()
                    && savedActor.getFullName().equalsIgnoreCase(actor.getFullName())) {
                throw new IllegalStateException("Актёр с таким ФИО уже существует.");
            }
        }

        for (int i = 0; i < actors.size(); i++) {
            if (actors.get(i).getId() == actor.getId()) {
                actors.set(i, actor);
                break;
            }
        }

        save();
    }

    public static void delete(int id) {
        getAll();
        actors.removeIf(actor -> actor.getId() == id);
        save();
    }

    public static Actor find(int id) {
        for (Actor actor : getAll()) {
            if (actor.getId() == id) {
                return actor;
            }
        }

        return null;
    }

    public static int nextId() {
        return TextFile.nextId(FILE);
    }
}
