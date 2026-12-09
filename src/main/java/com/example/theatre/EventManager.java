package com.example.theatre;
import java.time.*;import java.util.*;
public class EventManager {
    private static final String FILE="events.txt"; private static final List<TheatreEvent> events=new ArrayList<>();
    public static List<TheatreEvent> getAll(){load();return events;}
    public static void load(){events.clear();for(String l:TextFile.read(FILE)){String[] p=l.split(";",-1);try{if(p.length>=8)events.add(new TheatreEvent(Integer.parseInt(p[0]),p[1],p[2],p[3],p[4].isBlank()?null:LocalDate.parse(p[4]),p[5],LocalDateTime.parse(p[6]),p[7]));}catch(Exception e){System.out.println("Пропущена запись events.txt: "+l);}}}
    private static String line(TheatreEvent e){return e.getId()+";"+TextFile.clean(e.getTitle())+";"+e.getType()+";"+TextFile.clean(e.getDirector())+";"+(e.getPremiereDate()==null?"":e.getPremiereDate())+";"+TextFile.clean(e.getDescription())+";"+e.getDateTime()+";"+e.getHallId();}
    public static void save(){List<String> a=new ArrayList<>();for(TheatreEvent e:events)a.add(line(e));TextFile.write(FILE,a);}
    public static void add(TheatreEvent e){load();events.add(e);save();}
    public static void update(TheatreEvent e){load();for(int i=0;i<events.size();i++)if(events.get(i).getId()==e.getId()){events.set(i,e);break;}save();}
    public static void delete(int id){load();events.removeIf(e->e.getId()==id);save();}
    public static TheatreEvent find(int id){for(TheatreEvent e:getAll())if(e.getId()==id)return e;return null;}
    public static int nextId(){return TextFile.nextId(FILE);}
}