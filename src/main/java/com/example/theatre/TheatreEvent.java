package com.example.theatre;
import java.time.LocalDate;
import java.time.LocalDateTime;
public class TheatreEvent {
    private int id; private String title,type,director,description,hallId; private LocalDate premiereDate; private LocalDateTime dateTime;
    public TheatreEvent(int id,String title,String type,String director,LocalDate premiereDate,String description,LocalDateTime dateTime,String hallId){
        this.id=id;this.title=title;this.type=type;this.director=director;this.premiereDate=premiereDate;this.description=description;this.dateTime=dateTime;this.hallId=hallId;
    }
    public int getId(){return id;} public String getTitle(){return title;} public String getType(){return type;} public String getDirector(){return director;}
    public LocalDate getPremiereDate(){return premiereDate;} public String getDescription(){return description;} public LocalDateTime getDateTime(){return dateTime;} public String getHallId(){return hallId;}
    public String getDateText(){return dateTime.toString().replace('T',' ');}
    public void update(String t,String ty,String d,LocalDate p,String desc,LocalDateTime dt,String h){title=t;type=ty;director=d;premiereDate=p;description=desc;dateTime=dt;hallId=h;}
    @Override public String toString(){return title+" — "+getDateText();}
}