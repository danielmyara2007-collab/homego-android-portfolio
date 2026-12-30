package com.daniel.homego.Firebase.HomeRealtime;

import java.util.List;

public class HomePhotos1 {
    private List<Integer> image1, image2;
    public String uId, hId;

    public  HomePhotos1(){
    }
    public HomePhotos1(String uId, String hId, List<Integer> image1, List<Integer> image2){
        this.uId = uId;
        this.hId = hId;
        this.image1 = image1;
        this.image2 = image2;
    }
    public String gethId() {
        return hId;
    }
    public String getuId() {
        return uId;
    }
    public List<Integer> getImage1(){return image1;}
    public List<Integer> getImage2(){return image2;}
    public void setImage1(List<Integer> image1) {
        this.image1 = image1;
    }
    public void setImage2(List<Integer> image2){
        this.image2 = image2;
    }
}
