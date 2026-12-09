package com.example.theatre;
import java.time.*;import java.util.*;
public class TicketManager {
    private static final String FILE="tickets.txt";private static final List<Ticket> tickets=new ArrayList<>();
    public static List<Ticket> getAll(){tickets.clear();for(String l:TextFile.read(FILE)){String[]p=l.split(";",-1);try{if(p.length>=7)tickets.add(new Ticket(Integer.parseInt(p[0]),Integer.parseInt(p[1]),p[2],p[3],Double.parseDouble(p[4]),p[5],LocalDateTime.parse(p[6])));}catch(Exception ignored){}}return tickets;}
    public static void save(){List<String>a=new ArrayList<>();for(Ticket t:tickets)a.add(t.getId()+";"+t.getEventId()+";"+t.getSeatId()+";"+t.getBuyerLogin()+";"+t.getPrice()+";"+t.getStatus()+";"+t.getPurchaseDate());TextFile.write(FILE,a);}
    public static boolean isTaken(int eventId,String seatId){for(Ticket t:getAll())if(t.getEventId()==eventId&&t.getSeatId().equals(seatId)&&t.getStatus().equals("Продан"))return true;return false;}
    public static List<Ticket> forEvent(int eventId){List<Ticket>a=new ArrayList<>();for(Ticket t:getAll())if(t.getEventId()==eventId)a.add(t);return a;}
    public static void buy(int eventId,String seatId,String login,double price){if(isTaken(eventId,seatId))throw new IllegalStateException("Это место уже занято.");getAll();tickets.add(new Ticket(TextFile.nextId(FILE),eventId,seatId,login,price,"Продан",LocalDateTime.now()));save();}
    public static boolean refund(int id,String login,boolean cashier){getAll();for(Ticket t:tickets)if(t.getId()==id&&t.getStatus().equals("Продан")&&(cashier||t.getBuyerLogin().equals(login))){TheatreEvent e=EventManager.find(t.getEventId());if(e==null||!e.getDateTime().isAfter(LocalDateTime.now()))throw new IllegalStateException("Возврат после начала мероприятия невозможен.");t.setStatus("Возвращён");save();return true;}return false;}
    public static boolean hasTicketsForEvent(int id){for(Ticket t:getAll())if(t.getEventId()==id)return true;return false;}
    public static boolean hasTicketsForActorEvent(int eventId){return hasTicketsForEvent(eventId);}
    public static boolean hasValidPastTicket(String login,int eventId){TheatreEvent e=EventManager.find(eventId);if(e==null||e.getDateTime().isAfter(LocalDateTime.now()))return false;for(Ticket t:getAll())if(t.getEventId()==eventId&&t.getBuyerLogin().equals(login)&&t.getStatus().equals("Продан"))return true;return false;}
}