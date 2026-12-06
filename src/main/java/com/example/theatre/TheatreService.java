package com.example.theatre;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.*;

public class TheatreService {
    private static final Path DATA_FILE = Path.of(System.getProperty("user.home"), ".theatre-manager", "data.bin");
    private Data data;

    public TheatreService() {
        data = load();
        if (data == null) { data = new Data(); seed(); save(); }
    }

    private Data load() {
        if (!Files.exists(DATA_FILE)) return null;
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(DATA_FILE))) {
            return (Data) in.readObject();
        } catch (Exception ex) { return null; }
    }
    public void save() {
        try {
            Files.createDirectories(DATA_FILE.getParent());
            try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(DATA_FILE))) { out.writeObject(data); }
        } catch (IOException ex) { throw new IllegalStateException("Не удалось сохранить данные: " + ex.getMessage(), ex); }
    }
    private void seed() {
        data.users.add(new UserAccount("admin","admin123",Role.ADMIN));
        data.users.add(new UserAccount("cashier","cashier123",Role.CASHIER));
        data.users.add(new UserAccount("viewer","viewer123",Role.VIEWER));
        data.events.add(new TheatreEvent(nextId(), "Ревизор", "Спектакль", LocalDateTime.now().plusDays(3).withHour(19).withMinute(0), "Большой зал", "И. Петров", "2024-10-12", "Комедия по пьесе Н. В. Гоголя", 120, 1200));
        data.events.add(new TheatreEvent(nextId(), "Чайка", "Спектакль", LocalDateTime.now().plusDays(8).withHour(18).withMinute(30), "Малый зал", "А. Смирнова", "2023-05-20", "Драма по пьесе А. П. Чехова", 70, 900));
        data.events.add(new TheatreEvent(nextId(), "Вечер симфонической музыки", "Концерт", LocalDateTime.now().plusDays(12).withHour(19).withMinute(0), "Большой зал", "", "", "Произведения русских и зарубежных композиторов", 120, 1500));
        data.actors.add(new Actor(nextId(),"Александр Иванов","12 лет","Хлестаков, Треплев"));
        data.actors.add(new Actor(nextId(),"Мария Смирнова","8 лет","Анна Андреевна, Аркадина"));
        data.actors.add(new Actor(nextId(),"Дмитрий Орлов","5 лет","Городничий"));
    }
    private long nextId(){return data.nextId++;}
    public UserAccount login(String username,String password) {
        return data.users.stream().filter(u -> u.getUsername().equals(username) && u.getPassword().equals(password) && !u.isBlocked()).findFirst().orElse(null);
    }
    public boolean register(String username,String password) {
        if(username==null || username.isBlank() || password==null || password.length()<6 ||
           data.users.stream().anyMatch(u -> u.getUsername().equalsIgnoreCase(username.trim()))) return false;
        data.users.add(new UserAccount(username.trim(),password,Role.VIEWER)); save(); return true;
    }
    public List<UserAccount> users(){return data.users;}
    public List<TheatreEvent> events(){return data.events;}
    public List<Actor> actors(){return data.actors;}
    public List<Ticket> tickets(){return data.tickets;}
    public List<Review> reviews(){return data.reviews;}\n    public List<RoleAssignment> assignments(){if(data.assignments==null)data.assignments=new ArrayList<>();return data.assignments;}
    public void addEvent(TheatreEvent e){data.events.add(e);save();}
    public void updateEvent(TheatreEvent e,String title,String type,LocalDateTime date,String hall,String director,String premiere,String desc,int capacity,double price){
        e.update(title,type,date,hall,director,premiere,desc,capacity,price);save();
    }
    public boolean deleteEvent(TheatreEvent e){
        if(data.tickets.stream().anyMatch(t -> t.getEventId()==e.getId() && !t.isReturned())) return false;
        data.events.remove(e);data.reviews.removeIf(r -> r.getEventId()==e.getId());assignments().removeIf(a -> a.getEventId()==e.getId());save();return true;
    }
    public void addActor(Actor a){data.actors.add(a);save();}
    public void updateActor(Actor a,String name,String exp,String roles){a.update(name,exp,roles);save();}
    public boolean deleteActor(Actor a){if(assignments().stream().anyMatch(x->x.getActorId()==a.getId()))return false;data.actors.remove(a);save();return true;}\n    public Actor findActor(long id){return data.actors.stream().filter(a->a.getId()==id).findFirst().orElse(null);}\n    public boolean assignRole(TheatreEvent event,Actor actor,String role){\n        if(role==null||role.isBlank()||assignments().stream().anyMatch(a->a.getEventId()==event.getId()&&(a.getRoleName().equalsIgnoreCase(role.trim())||a.getActorId()==actor.getId())))return false;\n        assignments().add(new RoleAssignment(event.getId(),actor.getId(),role.trim()));save();return true;\n    }
    public long newId(){return nextId();}
    public List<String> freeSeats(TheatreEvent event){
        Set<String> occupied=new HashSet<>();
        for(Ticket t:data.tickets) if(t.getEventId()==event.getId() && !t.isReturned()) occupied.add(t.getSeat());
        List<String> result=new ArrayList<>();
        for(int i=1;i<=event.getCapacity();i++){String seat=seatLabel(i,event.getCapacity());if(!occupied.contains(seat))result.add(seat);}
        return result;
    }
    private String seatLabel(int number,int capacity){int row=(number-1)/10+1;int place=(number-1)%10+1;String category=number<=Math.max(1,capacity/10)?"VIP":number>capacity-Math.max(1,capacity/5)?"Эконом":"Стандарт";return "Ряд "+row+", место "+place+" — "+category;}\n    public double priceForSeat(TheatreEvent event,String seat){if(seat.endsWith("VIP"))return event.getBasePrice()*1.5;if(seat.endsWith("Эконом"))return event.getBasePrice()*0.8;return event.getBasePrice();}\n    public Ticket buy(TheatreEvent event,String username,String seat,double price){
        if(!freeSeats(event).contains(seat)) return null;
        Ticket ticket=new Ticket(nextId(),event.getId(),username,seat,price);data.tickets.add(ticket);save();return ticket;
    }
    public boolean refund(Ticket ticket){
        TheatreEvent e=findEvent(ticket.getEventId());
        if(ticket.isReturned() || e==null || !e.getDateTime().isAfter(LocalDateTime.now())) return false;
        ticket.setReturned(true);save();return true;
    }
    public TheatreEvent findEvent(long id){return data.events.stream().filter(e->e.getId()==id).findFirst().orElse(null);}
    public List<Ticket> userTickets(String username){
        return data.tickets.stream().filter(t->t.getUsername().equals(username)).toList();
    }
    public boolean addReview(TheatreEvent event,String username,int rating,String text){
        if(rating<1||rating>5||text==null||text.isBlank()||event.getDateTime().isAfter(LocalDateTime.now()))return false;
        boolean hasTicket=data.tickets.stream().anyMatch(t->t.getEventId()==event.getId()&&t.getUsername().equals(username)&&!t.isReturned());
        if(!hasTicket)return false;
        Review old=data.reviews.stream().filter(r->r.getEventId()==event.getId()&&r.getUsername().equals(username)).findFirst().orElse(null);
        if(old!=null)return false;
        data.reviews.add(new Review(event.getId(),username,rating,text.trim()));save();return true;
    }
    public double averageRating(long eventId){
        return data.reviews.stream().filter(r->r.getEventId()==eventId).mapToInt(Review::getRating).average().orElse(0);
    }
    public long soldCount(long eventId){return data.tickets.stream().filter(t->t.getEventId()==eventId&&!t.isReturned()).count();}
    public double occupancy(TheatreEvent e){return e.getCapacity()==0?0:100.0*soldCount(e.getId())/e.getCapacity();}
    private static class Data implements Serializable {
        private static final long serialVersionUID=1L;
        long nextId=1;
        List<UserAccount> users=new ArrayList<>();
        List<TheatreEvent> events=new ArrayList<>();
        List<Actor> actors=new ArrayList<>();
        List<Ticket> tickets=new ArrayList<>();
        List<Review> reviews=new ArrayList<>();\n        List<RoleAssignment> assignments=new ArrayList<>();
    }
}
