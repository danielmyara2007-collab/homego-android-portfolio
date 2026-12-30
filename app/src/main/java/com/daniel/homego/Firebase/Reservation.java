package com.daniel.homego.Firebase;
public class Reservation {
    private String hId;
    private String startCalendar, endCalendar;

    public Reservation() {
    }

    public Reservation(String hId, String startCalendar, String endCalendar) {
        this.hId = hId;
        this.startCalendar = startCalendar;
        this.endCalendar = endCalendar;
    }

    public String gethId() {
        return hId;
    }


    public String getStartCalendar() {
        return startCalendar;
    }

    public void setStartCalendar(String startCalendar) {
        this.startCalendar = startCalendar;
    }

    public String getEndCalendar() {
        return endCalendar;
    }

    public void setEndCalendar(String endCalendar) {
        this.endCalendar = endCalendar;
    }
}