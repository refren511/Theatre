package com.example.theatre;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.util.ArrayList;
import java.util.List;

public class ReviewManager {
    private static final String FILE_NAME="reviews.txt";
    private static final ObservableList<Review> reviews=FXCollections.observableArrayList();
    public static ObservableList<Review> getAllReviews(){return reviews;}
    public static void loadReviews(){
        reviews.clear();
        for(String line:TextFile.read(FILE_NAME))try{
            String[] p=line.split(";",-1);reviews.add(new Review(Long.parseLong(p[0]),p[1],Integer.parseInt(p[2]),p[3]));
        }catch(Exception e){System.out.println("Ошибка чтения отзыва: "+line);}
    }
    public static void saveReviews(){
        List<String> lines=new ArrayList<>();
        for(Review r:reviews)lines.add(r.getEventId()+";"+r.getUsername()+";"+r.getRating()+";"+r.getText());
        TextFile.write(FILE_NAME,lines);
    }
    public static boolean addReview(Review review){
        boolean exists=reviews.stream().anyMatch(r->r.getEventId()==review.getEventId()&&r.getUsername().equals(review.getUsername()));
        if(exists)return false;reviews.add(review);saveReviews();return true;
    }
    public static double averageRating(long eventId){
        return reviews.stream().filter(r->r.getEventId()==eventId).mapToInt(Review::getRating).average().orElse(0);
    }
}