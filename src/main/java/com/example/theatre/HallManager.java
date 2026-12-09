package com.example.theatre;

import java.util.ArrayList;
import java.util.List;

public class HallManager {

    public static List<Hall> getHalls() {
        List<Hall> halls = new ArrayList<>();

        for (String line : TextFile.read("halls.txt")) {
            String[] parts = line.split(";", -1);

            try {
                Hall hall = new Hall(
                        parts[0],
                        parts[1],
                        Integer.parseInt(parts[2]),
                        Integer.parseInt(parts[3])
                );

                halls.add(hall);
            } catch (Exception e) {
                System.out.println("Не удалось прочитать зал: " + line);
            }
        }

        return halls;
    }

    public static Hall find(String id) {
        for (Hall hall : getHalls()) {
            if (hall.getId().equals(id)) {
                return hall;
            }
        }

        return null;
    }

    public static List<String> getCategories() {
        List<String> categories = new ArrayList<>();

        for (String line : TextFile.read("seat_categories.txt")) {
            String[] parts = line.split(";", -1);

            if (parts.length > 1) {
                categories.add(parts[1]);
            }
        }

        return categories;
    }

    public static List<Seat> getSeats(String hallId) {
        List<Seat> seats = new ArrayList<>();

        for (String line : TextFile.read("seats.txt")) {
            String[] parts = line.split(";", -1);

            try {
                if (parts.length >= 5 && parts[1].equals(hallId)) {
                    Seat seat = new Seat(
                            parts[0],
                            parts[1],
                            Integer.parseInt(parts[2]),
                            Integer.parseInt(parts[3]),
                            parts[4]
                    );

                    seats.add(seat);
                }
            } catch (Exception e) {
                System.out.println("Не удалось прочитать место: " + line);
            }
        }

        return seats;
    }

    public static int capacity(String hallId) {
        return getSeats(hallId).size();
    }
}
