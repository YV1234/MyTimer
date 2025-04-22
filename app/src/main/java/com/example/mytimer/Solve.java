package com.example.mytimer;

import android.widget.GridLayout;

public class Solve {
    private String time;
    private String scramble;
    private String date;
    private String hour;
    private String year;
    private int dnf;
    private int plus;


    public Solve(String time, String scramble, String date, String hour, String year, int dnf, int plus) {
        this.time = time;
        this.scramble = scramble;
        this.date = date;
        this.hour = hour;
        this.dnf = dnf;
        this.plus = plus;
        this.year = year;
    }

    public String getTime() {
        return this.time;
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

    public int getDnf() {
        return this.dnf;
    }

    public int getPlus() {
        return this.plus;
    }
}
