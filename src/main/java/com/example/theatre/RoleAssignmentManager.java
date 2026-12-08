package com.example.theatre;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.util.ArrayList;
import java.util.List;

public class RoleAssignmentManager {
    private static final String FILE_NAME="roles.txt";
    private static final ObservableList<RoleAssignment> assignments=FXCollections.observableArrayList();
    public static ObservableList<RoleAssignment> getAllAssignments(){return assignments;}
    public static void loadAssignments(){
        assignments.clear();
        for(String line:TextFile.read(FILE_NAME))try{
            String[] p=line.split(";",-1);assignments.add(new RoleAssignment(Long.parseLong(p[0]),Long.parseLong(p[1]),p[2]));
        }catch(Exception e){System.out.println("Ошибка чтения назначения роли: "+line);}
    }
    public static void saveAssignments(){
        List<String> lines=new ArrayList<>();
        for(RoleAssignment a:assignments)lines.add(a.getEventId()+";"+a.getActorId()+";"+a.getRoleName());
        TextFile.write(FILE_NAME,lines);
    }
    public static boolean addAssignment(RoleAssignment a){
        boolean duplicate=assignments.stream().anyMatch(x->x.getEventId()==a.getEventId()&&(x.getActorId()==a.getActorId()||x.getRoleName().equalsIgnoreCase(a.getRoleName())));
        if(duplicate)return false;assignments.add(a);saveAssignments();return true;
    }
}