package com.example.theatre;
import java.util.*;
public class RoleAssignmentManager {
    public static List<RoleAssignment> getAll(){List<RoleAssignment>a=new ArrayList<>();for(String l:TextFile.read("roles.txt")){String[]p=l.split(";",-1);try{if(p.length>=4)a.add(new RoleAssignment(Integer.parseInt(p[0]),Integer.parseInt(p[1]),Integer.parseInt(p[2]),p[3]));}catch(Exception ignored){}}return a;}
    public static void assign(int eventId,int actorId,String role){if(role==null||role.isBlank())throw new IllegalArgumentException("Укажите название роли.");for(RoleAssignment a:getAll())if(a.getEventId()==eventId&&a.getActorId()==actorId){if(a.getRoleName().equalsIgnoreCase(role))throw new IllegalStateException("Актёр уже назначен на эту роль.");throw new IllegalStateException("Актёр уже занят в этом спектакле на другой роли.");}TextFile.append("roles.txt",TextFile.nextId("roles.txt")+";"+eventId+";"+actorId+";"+TextFile.clean(role));}
    public static List<RoleAssignment> forEvent(int eventId){List<RoleAssignment>a=new ArrayList<>();for(RoleAssignment r:getAll())if(r.getEventId()==eventId)a.add(r);return a;}
    public static void remove(int eventId,int actorId,String role){List<String>lines=TextFile.read("roles.txt");lines.removeIf(l->{String[]p=l.split(";",-1);try{return Integer.parseInt(p[1])==eventId&&Integer.parseInt(p[2])==actorId&&p[3].equals(role);}catch(Exception e){return false;}});TextFile.write("roles.txt",lines);}
    public static boolean actorAssigned(int actorId){for(RoleAssignment r:getAll())if(r.getActorId()==actorId)return true;return false;}
}