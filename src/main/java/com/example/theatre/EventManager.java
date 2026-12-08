package com.example.theatre;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class EventManager {
    private static final String FILE_NAME="events.txt";
    private static final ObservableList<TheatreEvent> events=FXCollections.observableArrayList();
    public static ObservableList<TheatreEvent> getAllEvents(){return events;}

    public static void loadEvents(){
        events.clear();
        List<String> lines=TextFile.read(FILE_NAME);
        if(lines.isEmpty()){
            events.add(new TheatreEvent(1,"Ревизор","Спектакль",LocalDateTime.of(2026,12,12,19,0),"Большой зал","И. Петров","2024-10-12","Комедия по пьесе Н. В. Гоголя",120,1200));
            events.add(new TheatreEvent(2,"Чайка","Спектакль",LocalDateTime.of(2026,12,17,18,30),"Малый зал","А. Смирнова","2023-05-20","Драма по пьесе А. П. Чехова",70,900));
            events.add(new TheatreEvent(3,"Вечер симфонической музыки","Концерт",LocalDateTime.of(2026,12,20,19,0),"Большой зал","","","Произведения русских и зарубежных композиторов",120,1500));
            saveEvents(); return;
        }
        for(String line:lines)try{
            String[] p=line.split(";",-1);
            events.add(new TheatreEvent(Long.parseLong(p[0]),p[1],p[2],LocalDateTime.parse(p[3]),p[4],p[5],p[6],p[7],Integer.parseInt(p[8]),Double.parseDouble(p[9])));
        }catch(Exception e){System.out.println("Ошибка чтения мероприятия: "+line);}
    }
    public static void saveEvents(){
        List<String> lines=new ArrayList<>();
        for(TheatreEvent e:events)lines.add(e.getId()+";"+e.getTitle()+";"+e.getType()+";"+e.getDateTime()+";"+e.getHall()+";"+e.getDirector()+";"+e.getPremiereDate()+";"+e.getDescription()+";"+e.getCapacity()+";"+e.getBasePrice());
        TextFile.write(FILE_NAME,lines);
    }
    public static long nextId(){return events.stream().mapToLong(TheatreEvent::getId).max().orElse(0)+1;}
    public static void addEvent(TheatreEvent e){events.add(e);saveEvents();}
    public static void deleteEvent(TheatreEvent e){events.remove(e);saveEvents();}
    public static TheatreEvent findById(long id){return events.stream().filter(e->e.getId()==id).findFirst().orElse(null);}
}