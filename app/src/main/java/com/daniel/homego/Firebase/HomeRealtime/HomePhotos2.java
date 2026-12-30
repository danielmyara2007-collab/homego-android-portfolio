package com.daniel.homego.Firebase.HomeRealtime;

import java.util.List;

public class HomePhotos2 {
    private List<Integer> image3, image4;
    public String uId, hId;

    public HomePhotos2() {

    }

    public HomePhotos2(String uId, String hId, List<Integer> image3, List<Integer> image4){
        this.uId = uId;
        this.hId = hId;
        this.image3 = image3;
        this.image4 = image4;
    }
    public String gethId() {
        return hId;
    }
    public List<Integer> getImage3(){return image3;}
    public List<Integer> getImage4(){return image4;}
    public void setImage3(List<Integer> image3) {
        this.image3 = image3;
    }
    public void setImage4(List<Integer> image4){
        this.image4 = image4;
    }
}
