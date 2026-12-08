package com.example.theatre;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.util.ArrayList;
import java.util.List;

public class ActorManager {
    private static final String FILE_NAME="actors.txt";
    private static final ObservableList<Actor> actors=FXCollections.observableArrayList();
    public static ObservableList<Actor> getAllActors(){return actors;}
    public static void loadActors(){
        actors.clear();
        List<String> lines=TextFile.read(FILE_NAME);
        if(lines.isEmpty()){
            actors.add(new Actor(1,"Александр Иванов","12 лет","Хлестаков, Треплев"));
            actors.add(new Actor(2,"Мария Смирнова","8 лет","Анна Андреевна, Аркадина"));
            actors.add(new Actor(3,"Дмитрий Орлов","5 лет","Городничий"));
            saveActors();return;
        }
        for(String line:lines)try{String[] p=line.split(";",-1);actors.add(new Actor(Long.parseLong(p[0]),p[1],p[2],p[3]));}
        catch(Exception e){System.out.println("Ошибка чтения актёра: "+line);}
    }
    public static void saveActors(){
        List<String> lines=new ArrayList<>();
        for(Actor a:actors)lines.add(a.getId()+";"+a.getFullName()+";"+a.getExperience()+";"+a.getMainRoles());
        TextFile.write(FILE_NAME,lines);
    }
    public static long nextId(){return actors.stream().mapToLong(Actor::getId).max().orElse(0)+1;}
    public static void addActor(Actor a){actors.add(a);saveActors();}
    public static void deleteActor(Actor a){actors.remove(a);saveActors();}
}