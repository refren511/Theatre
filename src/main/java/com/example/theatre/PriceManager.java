package com.example.theatre;
import java.util.*;
public class PriceManager {
    public static double getPrice(int eventId,String category){for(String l:TextFile.read("event_prices.txt")){String[]p=l.split(";",-1);try{if(Integer.parseInt(p[0])==eventId&&p[1].equals(category))return Double.parseDouble(p[2]);}catch(Exception ignored){}}return 0;}
    public static void setPrice(int eventId,String category,double price){List<String>a=TextFile.read("event_prices.txt");a.removeIf(l->{String[]p=l.split(";",-1);try{return Integer.parseInt(p[0])==eventId&&p[1].equals(category);}catch(Exception e){return false;}});a.add(eventId+";"+TextFile.clean(category)+";"+price);TextFile.write("event_prices.txt",a);}
    public static Map<String,Double> getPrices(int eventId){Map<String,Double>m=new LinkedHashMap<>();for(String c:HallManager.getCategories())m.put(c,getPrice(eventId,c));return m;}
}