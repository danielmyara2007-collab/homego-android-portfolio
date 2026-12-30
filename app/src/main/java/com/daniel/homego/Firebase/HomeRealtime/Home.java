package com.daniel.homego.Firebase.HomeRealtime;
import com.google.firebase.database.IgnoreExtraProperties;

import java.util.ArrayList;
import java.util.List;

@IgnoreExtraProperties
public class Home {
    private String bedRooms, bathRooms, bed, guests, adress, title, describtion1, hId;
    public String uid;
    private double weekdayPrice, weekendPrice;
    private Boolean wifi, tv, kitchen, washer, freeParking, airConditioning,
            coffeMaker, dryer, pool, bbq, hotTub, oda, elevator, view, poolTable, piano, exerciseEqp,
            outdooorShower, lakeAcces, beachAcces, bcf, religious, fireExtinguisher, smokeAlarm, contact, firstAid;
    private int numPhotos;
    private List<Integer> photos = new ArrayList<>();

    public Home() {
    }

    public Home(String uId,String hId, String bedRooms, String bathRooms, String bed, String guests, String adress, String title, String describtion1,
                double weekdayPrice, double weekendPrice, Boolean wifi, Boolean tv, Boolean kitchen, Boolean washer, Boolean freeParking,
                Boolean airConditioning, Boolean coffeMaker, Boolean dryer, Boolean pool, Boolean bbq, Boolean hotTub, Boolean oda, Boolean elevator,
                Boolean view, Boolean poolTable, Boolean piano, Boolean exerciseEqp, Boolean outdooorShower, Boolean lakeAcces, Boolean beachAcces,
                Boolean bcf, Boolean religious, Boolean fireExtinguisher, Boolean smokeAlarm, Boolean contact, Boolean firstAid, int numPhotos){
        this.uid = uId;
        this.hId = hId;
        this.bedRooms = bedRooms;
        this.bathRooms = bathRooms;
        this.bed = bed;
        this.guests = guests;
        this.adress = adress;
        this.title = title;
        this.describtion1 = describtion1;
        this.weekdayPrice = weekdayPrice;
        this.weekendPrice = weekendPrice;
        this.wifi = wifi;
        this.tv = tv;
        this.kitchen = kitchen;
        this.washer = washer;
        this.freeParking = freeParking;
        this.airConditioning = airConditioning;
        this.coffeMaker = coffeMaker;
        this.dryer = dryer;
        this.pool = pool;
        this.bbq = bbq;
        this.hotTub = hotTub;
        this.oda = oda;
        this.elevator = elevator;
        this.view = view;
        this.poolTable = poolTable;
        this.piano = piano;
        this.exerciseEqp = exerciseEqp;
        this.outdooorShower = outdooorShower;
        this.lakeAcces = lakeAcces;
        this.beachAcces = beachAcces;
        this.bcf = bcf;
        this.religious = religious;
        this.fireExtinguisher = fireExtinguisher;
        this.smokeAlarm = smokeAlarm;
        this.contact = contact;
        this.firstAid = firstAid;
        this.numPhotos = numPhotos;
    }


    public String gethId() {
        return hId;
    }
    public String getBedRooms() {
        return bedRooms;
    }

    public String getBathRooms() {
        return bathRooms;
    }

    public String getBed() {
        return bed;
    }

    public String getGuests() {
        return guests;
    }

    public String getAddress() {
        return adress;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription1() {
        return describtion1;
    }

    public String getUid() {
        return uid;
    }

    public double getWeekdayPrice() {
        return weekdayPrice;
    }

    public double getWeekendPrice() {
        return weekendPrice;
    }

    public Boolean getWifi() {
        return wifi;
    }

    public Boolean getTv() {
        return tv;
    }

    public Boolean getKitchen() {
        return kitchen;
    }

    public Boolean getWasher() {
        return washer;
    }

    public Boolean getFreeParking() {
        return freeParking;
    }

    public Boolean getAirConditioning() {
        return airConditioning;
    }

    public Boolean getCoffeeMaker() {
        return coffeMaker;
    }

    public Boolean getDryer() {
        return dryer;
    }

    public Boolean getPool() {
        return pool;
    }

    public Boolean getBbq() {
        return bbq;
    }

    public Boolean getHotTub() {
        return hotTub;
    }

    public Boolean getOda() {
        return oda;
    }

    public Boolean getElevator() {
        return elevator;
    }

    public Boolean getView() {
        return view;
    }

    public Boolean getPoolTable() {
        return poolTable;
    }

    public Boolean getPiano() {
        return piano;
    }

    public Boolean getExerciseEqp() {
        return exerciseEqp;
    }

    public Boolean getOutdoorShower() {
        return outdooorShower;
    }

    public Boolean getLakeAccess() {
        return lakeAcces;
    }

    public Boolean getBeachAccess() {
        return beachAcces;
    }

    public Boolean getBcf() {
        return bcf;
    }

    public Boolean getReligious() {
        return religious;
    }

    public Boolean getFireExtinguisher() {
        return fireExtinguisher;
    }

    public Boolean getSmokeAlarm() {
        return smokeAlarm;
    }

    public Boolean getContact() {
        return contact;
    }

    public Boolean getFirstAid() {
        return firstAid;
    }

    public int getNumPhotos() {
        return numPhotos;
    }
    public List<Integer> getPhotos() {
        return photos;
    }

    public void setBedRooms(String bedRooms) {
        this.bedRooms = bedRooms;
    }

    public void setBathRooms(String bathRooms) {
        this.bathRooms = bathRooms;
    }

    public void setBed(String bed) {
        this.bed = bed;
    }

    public void setGuests(String guests) {
        this.guests = guests;
    }

    public void setAddress(String address) {
        this.adress = address;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription1(String description1) {
        this.describtion1 = description1;
    }

    public void setWeekdayPrice(double weekdayPrice) {
        this.weekdayPrice = weekdayPrice;
    }

    public void setWeekendPrice(double weekendPrice) {
        this.weekendPrice = weekendPrice;
    }

    public void setWifi(Boolean wifi) {
        this.wifi = wifi;
    }

    public void setTv(Boolean tv) {
        this.tv = tv;
    }

    public void setKitchen(Boolean kitchen) {
        this.kitchen = kitchen;
    }

    public void setWasher(Boolean washer) {
        this.washer = washer;
    }

    public void setFreeParking(Boolean freeParking) {
        this.freeParking = freeParking;
    }

    public void setAirConditioning(Boolean airConditioning) {
        this.airConditioning = airConditioning;
    }

    public void setCoffeeMaker(Boolean coffeeMaker) {
        this.coffeMaker = coffeeMaker;
    }

    public void setDryer(Boolean dryer) {
        this.dryer = dryer;
    }

    public void setPool(Boolean pool) {
        this.pool = pool;
    }

    public void setBbq(Boolean bbq) {
        this.bbq = bbq;
    }

    public void setHotTub(Boolean hotTub) {
        this.hotTub = hotTub;
    }

    public void setOda(Boolean oda) {
        this.oda = oda;
    }

    public void setElevator(Boolean elevator) {
        this.elevator = elevator;
    }

    public void setView(Boolean view) {
        this.view = view;
    }

    public void setPoolTable(Boolean poolTable) {
        this.poolTable = poolTable;
    }

    public void setPiano(Boolean piano) {
        this.piano = piano;
    }

    public void setExerciseEqp(Boolean exerciseEqp) {
        this.exerciseEqp = exerciseEqp;
    }

    public void setOutdoorShower(Boolean outdoorShower) {
        this.outdooorShower = outdoorShower;
    }

    public void setLakeAccess(Boolean lakeAccess) {
        this.lakeAcces = lakeAccess;
    }

    public void setBeachAccess(Boolean beachAccess) {
        this.beachAcces = beachAccess;
    }

    public void setBcf(Boolean bcf) {
        this.bcf = bcf;
    }

    public void setReligious(Boolean religious) {
        this.religious = religious;
    }

    public void setFireExtinguisher(Boolean fireExtinguisher) {
        this.fireExtinguisher = fireExtinguisher;
    }

    public void setSmokeAlarm(Boolean smokeAlarm) {
        this.smokeAlarm = smokeAlarm;
    }

    public void setContact(Boolean contact) {
        this.contact = contact;
    }

    public void setFirstAid(Boolean firstAid) {
        this.firstAid = firstAid;
    }

    public void setNumPhotos(int numPhotos) {
        this.numPhotos = numPhotos;
    }
    public void setPhotos(List<Integer> photos) {
        this.photos = photos;
    }
}
