package com.example.mytimer;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class SharedViewModel extends ViewModel {
    private final MutableLiveData<String> scramble = new MutableLiveData<>();
    private final MutableLiveData<String> lastScramble = new MutableLiveData<>();

    public void setScramble(String value) {
        scramble.postValue(value);
    }

    public LiveData<String> getScramble() {
        return scramble;
    }

    public void setLastScramble(String value) {
        lastScramble.postValue(value);
    }

    public LiveData<String> getLastScramble() {
        return lastScramble;
    }
}
