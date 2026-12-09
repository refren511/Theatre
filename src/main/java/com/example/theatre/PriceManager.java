package com.example.theatre;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PriceManager {

    private static final String FILE = "event_prices.txt";

    public static double getPrice(int eventId, String category) {
        for (String line : TextFile.read(FILE)) {
            String[] parts = line.split(";", -1);

            try {
                int savedEventId = Integer.parseInt(parts[0]);

                if (savedEventId == eventId && parts[1].equals(category)) {
                    return Double.parseDouble(parts[2]);
                }
            } catch (Exception e) {
                System.out.println("Не удалось прочитать цену: " + line);
            }
        }

        return 0;
    }

    public static void setPrice(int eventId, String category, double price) {
        List<String> lines = TextFile.read(FILE);
        boolean priceFound = false;

        for (int i = 0; i < lines.size(); i++) {
            String[] parts = lines.get(i).split(";", -1);

            try {
                int savedEventId = Integer.parseInt(parts[0]);

                if (savedEventId == eventId && parts[1].equals(category)) {
                    lines.set(
                            i,
                            eventId + ";" + TextFile.clean(category) + ";" + price
                    );
                    priceFound = true;
                    break;
                }
            } catch (Exception e) {
                // Некорректная строка не мешает сохранению остальных цен.
            }
        }

        if (!priceFound) {
            lines.add(eventId + ";" + TextFile.clean(category) + ";" + price);
        }

        TextFile.write(FILE, lines);
    }

    public static Map<String, Double> getPrices(int eventId) {
        Map<String, Double> prices = new LinkedHashMap<>();

        for (String category : HallManager.getCategories()) {
            prices.put(category, getPrice(eventId, category));
        }

        return prices;
    }
}
