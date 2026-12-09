package com.example.theatre;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TicketManager {

    private static final String FILE = "tickets.txt";
    private static final List<Ticket> tickets = new ArrayList<>();

    public static List<Ticket> getAll() {
        tickets.clear();

        for (String line : TextFile.read(FILE)) {
            String[] parts = line.split(";", -1);

            try {
                if (parts.length >= 7) {
                    Ticket ticket = new Ticket(
                            Integer.parseInt(parts[0]),
                            Integer.parseInt(parts[1]),
                            parts[2],
                            parts[3],
                            Double.parseDouble(parts[4]),
                            parts[5],
                            LocalDateTime.parse(parts[6])
                    );

                    tickets.add(ticket);
                }
            } catch (Exception e) {
                System.out.println("Не удалось прочитать билет: " + line);
            }
        }

        return tickets;
    }

    public static void save() {
        List<String> lines = new ArrayList<>();

        for (Ticket ticket : tickets) {
            String line = ticket.getId() + ";"
                    + ticket.getEventId() + ";"
                    + ticket.getSeatId() + ";"
                    + ticket.getBuyerLogin() + ";"
                    + ticket.getPrice() + ";"
                    + ticket.getStatus() + ";"
                    + ticket.getPurchaseDate();

            lines.add(line);
        }

        TextFile.write(FILE, lines);
    }

    public static boolean isTaken(int eventId, String seatId) {
        for (Ticket ticket : getAll()) {
            if (ticket.getEventId() == eventId
                    && ticket.getSeatId().equals(seatId)
                    && ticket.getStatus().equals("Продан")) {
                return true;
            }
        }

        return false;
    }

    public static List<Ticket> forEvent(int eventId) {
        List<Ticket> result = new ArrayList<>();

        for (Ticket ticket : getAll()) {
            if (ticket.getEventId() == eventId) {
                result.add(ticket);
            }
        }

        return result;
    }

    public static void buy(int eventId, String seatId, String login, double price) {
        if (isTaken(eventId, seatId)) {
            throw new IllegalStateException("Это место уже занято.");
        }

        getAll();

        Ticket ticket = new Ticket(
                TextFile.nextId(FILE),
                eventId,
                seatId,
                login,
                price,
                "Продан",
                LocalDateTime.now()
        );

        tickets.add(ticket);
        save();
    }

    public static boolean refund(int id, String login, boolean cashier) {
        getAll();

        for (Ticket ticket : tickets) {
            boolean isOwner = ticket.getBuyerLogin().equals(login);
            boolean canReturn = cashier || isOwner;

            if (ticket.getId() == id
                    && ticket.getStatus().equals("Продан")
                    && canReturn) {

                TheatreEvent event = EventManager.find(ticket.getEventId());

                if (event == null
                        || !event.getDateTime().isAfter(LocalDateTime.now())) {
                    throw new IllegalStateException(
                            "Возврат после начала мероприятия невозможен."
                    );
                }

                ticket.setStatus("Возвращён");
                save();
                return true;
            }
        }

        return false;
    }

    public static boolean hasTicketsForEvent(int eventId) {
        for (Ticket ticket : getAll()) {
            if (ticket.getEventId() == eventId) {
                return true;
            }
        }

        return false;
    }

    public static boolean hasTicketsForActorEvent(int eventId) {
        return hasTicketsForEvent(eventId);
    }

    public static boolean hasValidPastTicket(String login, int eventId) {
        TheatreEvent event = EventManager.find(eventId);

        if (event == null || event.getDateTime().isAfter(LocalDateTime.now())) {
            return false;
        }

        for (Ticket ticket : getAll()) {
            if (ticket.getEventId() == eventId
                    && ticket.getBuyerLogin().equals(login)
                    && ticket.getStatus().equals("Продан")) {
                return true;
            }
        }

        return false;
    }
}
