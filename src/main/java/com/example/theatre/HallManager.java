package com.example.theatre;
import java.util.*;
public class HallManager {
    public static List<Hall> getHalls(){List<Hall>a=new ArrayList<>();for(String l:TextFile.read("halls.txt")){String[]p=l.split(";",-1);try{a.add(new Hall(p[0],p[1],Integer.parseInt(p[2]),Integer.parseInt(p[3])));}catch(Exception ignored){}}return a;}
    public static Hall find(String id){for(Hall h:getHalls())if(h.getId().equals(id))return h;return null;}
    public static List<String> getCategories(){List<String>a=new ArrayList<>();for(String l:TextFile.read("seat_categories.txt")){String[]p=l.split(";",-1);if(p.length>1)a.add(p[1]);}return a;}
    public static List<Seat> getSeats(String hallId){List<Seat>a=new ArrayList<>();for(String l:TextFile.read("seats.txt")){String[]p=l.split(";",-1);try{if(p.length>=5&&p[1].equals(hallId))a.add(new Seat(p[0],p[1],Integer.parseInt(p[2]),Integer.parseInt(p[3]),p[4]));}catch(Exception ignored){}}return a;}
    public static int capacity(String hallId){return getSeats(hallId).size();}
}