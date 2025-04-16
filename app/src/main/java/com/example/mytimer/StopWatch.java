package com.example.mytimer;

import android.annotation.SuppressLint;

public class StopWatch {
    private WatchListener watchListener;
    private float seconds;
    private boolean running;
    public void setWatchListener(WatchListener watchListener){
        this.watchListener = watchListener;
    }

    public StopWatch(){
        seconds = 0;
    }

    public void start(boolean inspection){
        seconds = 0;
        this.running = true;
        Thread thread = new Thread(){
            long lastTime = System.nanoTime();
            @SuppressLint("DefaultLocale")
            @Override
            public void run(){
                while(running) {
                    long currentTime = System.nanoTime();
                    float elapsedTime = (currentTime - lastTime)  / 1_000_000_000f;;
                    try {
                        seconds += elapsedTime;
                        lastTime = currentTime;
                        Thread.sleep(10);
                        if(!running) break;
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                    if (watchListener != null) {
                        watchListener.onUpdateWatch(seconds);
                    }
                }
            }
        };thread.start();
    }

    public void stop() {
        this.running = false;
        if (watchListener != null) {
            watchListener.onWatchStop();
        }
    }
}
