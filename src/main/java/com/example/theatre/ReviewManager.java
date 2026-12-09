package com.example.theatre;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReviewManager {

    private static final String FILE = "reviews.txt";

    public static List<Review> getAll() {
        List<Review> reviews = new ArrayList<>();

        for (String line : TextFile.read(FILE)) {
            String[] parts = line.split(";", -1);

            try {
                if (parts.length >= 6) {
                    Review review = new Review(
                            Integer.parseInt(parts[0]),
                            Integer.parseInt(parts[1]),
                            parts[2],
                            Integer.parseInt(parts[3]),
                            parts[4],
                            LocalDate.parse(parts[5])
                    );

                    reviews.add(review);
                }
            } catch (Exception e) {
                System.out.println("Не удалось прочитать отзыв: " + line);
            }
        }

        return reviews;
    }

    public static void add(int eventId, String login, int rating, String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Введите текст отзыва.");
        }

        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Оценка должна быть от 1 до 5.");
        }

        if (!TicketManager.hasValidPastTicket(login, eventId)) {
            throw new IllegalStateException(
                    "Оставить отзыв можно после посещения спектакля при наличии билета."
            );
        }

        List<String> lines = TextFile.read(FILE);

        for (int i = 0; i < lines.size(); i++) {
            String[] parts = lines.get(i).split(";", -1);

            if (parts.length >= 6
                    && parts[1].equals(String.valueOf(eventId))
                    && parts[2].equals(login)) {

                lines.set(
                        i,
                        parts[0] + ";"
                                + eventId + ";"
                                + login + ";"
                                + rating + ";"
                                + TextFile.clean(text) + ";"
                                + LocalDate.now()
                );

                TextFile.write(FILE, lines);
                return;
            }
        }

        String newReview = TextFile.nextId(FILE) + ";"
                + eventId + ";"
                + login + ";"
                + rating + ";"
                + TextFile.clean(text) + ";"
                + LocalDate.now();

        TextFile.append(FILE, newReview);
    }

    public static double average(int eventId) {
        int totalRating = 0;
        int reviewCount = 0;

        for (Review review : getAll()) {
            if (review.getEventId() == eventId) {
                totalRating += review.getRating();
                reviewCount++;
            }
        }

        if (reviewCount == 0) {
            return 0;
        }

        return (double) totalRating / reviewCount;
    }

    public static Review findByUser(int eventId, String login) {
        for (Review review : getAll()) {
            if (review.getEventId() == eventId
                    && review.getLogin().equals(login)) {
                return review;
            }
        }

        return null;
    }
}
