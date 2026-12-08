package com.example.theatre;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.util.ArrayList;
import java.util.List;

public class UserManager {
    private static final String FILE_NAME="users.txt";
    private static final ObservableList<UserAccount> users=FXCollections.observableArrayList();
    public static ObservableList<UserAccount> getAllUsers(){return users;}
    public static void loadUsers(){
        users.clear();
        List<String> lines=TextFile.read(FILE_NAME);
        if(lines.isEmpty()){
            users.add(new UserAccount("admin","admin",Role.ADMIN));
            users.add(new UserAccount("cashier","cashier",Role.CASHIER));
            users.add(new UserAccount("viewer","viewer",Role.VIEWER));
            saveUsers();return;
        }
        for(String line:lines)try{
            String[] p=line.split(";",-1);UserAccount u=new UserAccount(p[0],p[1],Role.valueOf(p[2]));
            u.setBlocked(Boolean.parseBoolean(p[3]));users.add(u);
        }catch(Exception e){System.out.println("Ошибка чтения пользователя: "+line);}
    }
    public static void saveUsers(){
        List<String> lines=new ArrayList<>();
        for(UserAccount u:users)lines.add(u.getUsername()+";"+u.getPassword()+";"+u.getRole().name()+";"+u.isBlocked());
        TextFile.write(FILE_NAME,lines);
    }
    public static UserAccount authenticate(String login,String password){
        for(UserAccount u:users)if(u.getUsername().equals(login)&&u.getPassword().equals(password)&&!u.isBlocked())return u;
        return null;
    }
    public static boolean register(String login,String password){
        if(login==null||login.isBlank()||password==null||password.length()<4)return false;
        if(users.stream().anyMatch(u->u.getUsername().equalsIgnoreCase(login.trim())))return false;
        users.add(new UserAccount(login.trim(),password,Role.VIEWER));saveUsers();return true;
    }
}