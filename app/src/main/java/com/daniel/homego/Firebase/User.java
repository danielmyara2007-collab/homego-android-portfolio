package com.daniel.homego.Firebase;

import com.google.firebase.database.IgnoreExtraProperties;

import java.util.List;
import java.util.Map;

@IgnoreExtraProperties
public class User {

    private String uId;
    private String userName;
    private String userFamilyName;
    private String birthDate;
    private String email;
    private String phone;
    private List<String> wishlist;
    private Map<String, Reservation> reservations;
    private List<Integer> photo;
    public User() {}

    public User(String uId, String userName, String userFamilyName, String birthDate, String email, String phone, Map<String, Reservation> reservations, List<String> wishlist, List<Integer> photo) {
        this.uId = uId;
        this.userName = userName;
        this.userFamilyName = userFamilyName;
        this.birthDate = birthDate;
        this.email = email;
        this.phone = phone;
        this.reservations = reservations;
        this.wishlist = wishlist;
        this.photo = photo;
    }

    public String getuId() {
        return uId;
    }

    public List<Integer> getPhoto() {
        return photo;
    }

    public void setPhoto(List<Integer> photo){
        this.photo = photo;
    }
    public List<String> getWishlist() {
        return wishlist;
    }

    public void setWishlist(List<String> wishlist){
        this.wishlist = wishlist;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserFamilyName() {
        return userFamilyName;
    }

    public void setUserFamilyName(String userFamilyName) {
        this.userFamilyName = userFamilyName;
    }

    public String getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(String birthDate) {
        this.birthDate = birthDate;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Map<String, Reservation> getReservations() {
        return reservations;
    }

    public void setReservations(Map<String, Reservation> reservations) {
        this.reservations = reservations;
    }

    @Override
    public String toString() {
        return "User{" +
                "uId='" + uId + '\'' +
                ", userName='" + userName + '\'' +
                ", userFamilyName='" + userFamilyName + '\'' +
                ", birthDate='" + birthDate + '\'' +
                ", email='" + email + '\'' +
                ", phone='" + phone + '\'' +
                ", reservations=" + reservations +
                '}';
    }
}