package com.example.theatre;
import java.util.*;
public class ActorManager {
    private static final String FILE="actors.txt";private static final List<Actor> actors=new ArrayList<>();
    public static List<Actor> getAll(){actors.clear();for(String l:TextFile.read(FILE)){String[] p=l.split(";",-1);try{if(p.length>=4)actors.add(new Actor(Integer.parseInt(p[0]),p[1],Integer.parseInt(p[2]),p[3]));}catch(Exception ignored){}}return actors;}
    public static void save(){List<String>a=new ArrayList<>();for(Actor x:actors)a.add(x.getId()+";"+TextFile.clean(x.getFullName())+";"+x.getExperience()+";"+TextFile.clean(x.getMainRoles()));TextFile.write(FILE,a);}
    public static void add(Actor a){getAll();for(Actor x:actors)if(x.getFullName().equalsIgnoreCase(a.getFullName()))throw new IllegalStateException("Актёр с таким ФИО уже существует.");actors.add(a);save();}
    public static void update(Actor a){getAll();for(Actor x:actors)if(x.getId()!=a.getId()&&x.getFullName().equalsIgnoreCase(a.getFullName()))throw new IllegalStateException("Актёр с таким ФИО уже существует.");for(int i=0;i<actors.size();i++)if(actors.get(i).getId()==a.getId()){actors.set(i,a);break;}save();}
    public static void delete(int id){getAll();actors.removeIf(a->a.getId()==id);save();}
    public static Actor find(int id){for(Actor a:getAll())if(a.getId()==id)return a;return null;}public static int nextId(){return TextFile.nextId(FILE);}
}