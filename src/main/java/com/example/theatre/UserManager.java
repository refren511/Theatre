package com.example.theatre;
import java.util.*;
public class UserManager {
    public static void initialize(){if(TextFile.read("users.txt").isEmpty())TextFile.write("users.txt",List.of("admin;admin;admin;false","cashier;cashier;cashier;false","viewer;viewer;viewer;false"));}
    public static List<User> getAll(){List<User>a=new ArrayList<>();for(String l:TextFile.read("users.txt")){String[]p=l.split(";",-1);if(p.length>=3)a.add(new User(p[0],p[1],p[2],p.length>3&&Boolean.parseBoolean(p[3])));}return a;}
    public static User authenticate(String login,String password){for(User u:getAll())if(u.getLogin().equals(login)&&u.getPassword().equals(password)){if(u.isBlocked())throw new IllegalStateException("Учётная запись заблокирована администратором.");return u;}return null;}
    public static boolean exists(String login){for(User u:getAll())if(u.getLogin().equalsIgnoreCase(login))return true;return false;}
    public static void register(String login,String password){if(login==null||login.isBlank()||password==null||password.length()<4)throw new IllegalArgumentException("Логин обязателен, пароль должен содержать не менее 4 символов.");if(exists(login))throw new IllegalArgumentException("Такой логин уже занят.");TextFile.append("users.txt",TextFile.clean(login)+";"+TextFile.clean(password)+";viewer;false");}
    public static void setBlocked(String login,boolean blocked){List<User>a=getAll();List<String>lines=new ArrayList<>();for(User u:a){boolean b=u.getLogin().equals(login)?blocked:u.isBlocked();lines.add(u.getLogin()+";"+u.getPassword()+";"+u.getRole()+";"+b);}TextFile.write("users.txt",lines);}
}