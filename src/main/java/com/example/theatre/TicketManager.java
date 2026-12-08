package com.example.theatre;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class TicketManager {
    private static final String FILE_NAME="tickets.txt";
    private static final ObservableList<Ticket> tickets=FXCollections.observableArrayList();
    public static ObservableList<Ticket> getAllTickets(){return tickets;}
    public static void loadTickets(){
        tickets.clear();
        for(String line:TextFile.read(FILE_NAME))try{
            String[] p=line.split(";",-1);
            tickets.add(new Ticket(Long.parseLong(p[0]),Long.parseLong(p[1]),p[2],p[3],Double.parseDouble(p[4]),Boolean.parseBoolean(p[5])));
        }catch(Exception e){System.out.println("Ошибка чтения билета: "+line);}
    }
    public static void saveTickets(){
        List<String> lines=new ArrayList<>();
        for(Ticket t:tickets)lines.add(t.getId()+";"+t.getEventId()+";"+t.getUsername()+";"+t.getSeat()+";"+t.getPrice()+";"+t.isReturned());
        TextFile.write(FILE_NAME,lines);
    }
    public static long nextId(){return tickets.stream().mapToLong(Ticket::getId).max().orElse(0)+1;}
    public static List<String> getFreeSeats(TheatreEvent event){
        Set<String> occupied=new HashSet<>();
        for(Ticket t:tickets)if(t.getEventId()==event.getId()&&!t.isReturned())occupied.add(t.getSeat());
        List<String> free=new ArrayList<>();
        for(int i=1;i<=event.getCapacity();i++){
            int row=(i-1)/10+1,place=(i-1)%10+1;
            String category=i<=Math.max(1,event.getCapacity()/10)?"VIP":i>event.getCapacity()-Math.max(1,event.getCapacity()/5)?"Эконом":"Стандарт";
            String seat="Ряд "+row+", место "+place+" — "+category;
            if(!occupied.contains(seat))free.add(seat);
        }
        return free;
    }
    public static double getPrice(TheatreEvent event,String seat){
        if(seat.endsWith("VIP"))return event.getBasePrice()*1.5;
        if(seat.endsWith("Эконом"))return event.getBasePrice()*0.8;
        return event.getBasePrice();
    }
    public static void buyTicket(Ticket ticket){tickets.add(ticket);saveTickets();}
    public static boolean refundTicket(Ticket ticket){
        TheatreEvent e=EventManager.findById(ticket.getEventId());
        if(ticket.isReturned()||e==null||!e.getDateTime().isAfter(LocalDateTime.now()))return false;
        ticket.setReturned(true);saveTickets();return true;
    }
}