package com.example.mytimer;

import android.widget.GridLayout;

public class Solve {
    private String time;
    private String scramble;
    private String date;
    private String hour;
    private String year;
    private String comment;
    private int dnf;
    private int plus;
    private int id;
    private boolean unselect;

    public Solve(String time, String scramble, String date, String hour, String year, String comment, int dnf, int plus, int id) {
        this.time = time;
        this.scramble = scramble;
        this.date = date;
        this.hour = hour;
        this.dnf = dnf;
        this.plus = plus;
        this.year = year;
        this.comment = comment;
        this.id = id;
        this.unselect = true;
    }

    public String getTime() {
        return this.time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getScramble() {
        return this.scramble;
    }

    public String getDate() {
        return this.date;
    }

    public String getHour() {
        return this.hour;
    }

    public String getYear() {
        return this.year;
    }

    public String getComment() {
        return this.comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public int getDnf() {
        return this.dnf;
    }

    public void setDnf(int dnf) {
        this.dnf = dnf;
    }

    public int getPlus() {
        return this.plus;
    }

    public void setPlus(int plus) {
        this.plus = plus;
    }

    public int getId() {
        return this.id;
    }

    public boolean getUnselect() {
        return this.unselect;
    }
    public void setUnselect(boolean unselect) {
        this.unselect = unselect;
    }
}
