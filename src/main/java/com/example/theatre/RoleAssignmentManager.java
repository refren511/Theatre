package com.example.theatre;

import java.util.ArrayList;
import java.util.List;

public class RoleAssignmentManager {

    private static final String FILE = "roles.txt";

    public static List<RoleAssignment> getAll() {
        List<RoleAssignment> assignments = new ArrayList<>();

        for (String line : TextFile.read(FILE)) {
            String[] parts = line.split(";", -1);

            try {
                if (parts.length >= 4) {
                    RoleAssignment assignment = new RoleAssignment(
                            Integer.parseInt(parts[0]),
                            Integer.parseInt(parts[1]),
                            Integer.parseInt(parts[2]),
                            parts[3]
                    );

                    assignments.add(assignment);
                }
            } catch (Exception e) {
                System.out.println("Не удалось прочитать назначение: " + line);
            }
        }

        return assignments;
    }

    public static void assign(int eventId, int actorId, String role) {
        if (role == null || role.isBlank()) {
            throw new IllegalArgumentException("Укажите название роли.");
        }

        for (RoleAssignment assignment : getAll()) {
            if (assignment.getEventId() == eventId
                    && assignment.getActorId() == actorId) {

                if (assignment.getRoleName().equalsIgnoreCase(role)) {
                    throw new IllegalStateException("Актёр уже назначен на эту роль.");
                }

                throw new IllegalStateException(
                        "Актёр уже занят в этом спектакле на другой роли."
                );
            }
        }

        String line = TextFile.nextId(FILE) + ";"
                + eventId + ";"
                + actorId + ";"
                + TextFile.clean(role);

        TextFile.append(FILE, line);
    }

    public static List<RoleAssignment> forEvent(int eventId) {
        List<RoleAssignment> result = new ArrayList<>();

        for (RoleAssignment assignment : getAll()) {
            if (assignment.getEventId() == eventId) {
                result.add(assignment);
            }
        }

        return result;
    }

    public static void remove(int eventId, int actorId, String role) {
        List<String> lines = TextFile.read(FILE);
        List<String> result = new ArrayList<>();

        for (String line : lines) {
            String[] parts = line.split(";", -1);

            try {
                boolean sameAssignment = Integer.parseInt(parts[1]) == eventId
                        && Integer.parseInt(parts[2]) == actorId
                        && parts[3].equals(role);

                if (!sameAssignment) {
                    result.add(line);
                }
            } catch (Exception e) {
                result.add(line);
            }
        }

        TextFile.write(FILE, result);
    }

    public static boolean actorAssigned(int actorId) {
        for (RoleAssignment assignment : getAll()) {
            if (assignment.getActorId() == actorId) {
                return true;
            }
        }

        return false;
    }
}
