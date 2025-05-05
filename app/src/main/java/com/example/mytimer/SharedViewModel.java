package com.example.mytimer;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class SharedViewModel extends ViewModel {
    private final MutableLiveData<String> scramble = new MutableLiveData<>();
    private final MutableLiveData<String> lastScramble = new MutableLiveData<>();
    private final MutableLiveData<String> lastTime = new MutableLiveData<>();
    private final MutableLiveData<String> currentScramble = new MutableLiveData<>();
    private final MutableLiveData<String> currentPrs = new MutableLiveData<>();
    private final MutableLiveData<String> currentRecords = new MutableLiveData<>();
    private final MutableLiveData<String> lastWcaId = new MutableLiveData<>();
    private final MutableLiveData<Boolean> deletedLast = new MutableLiveData<>();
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

    public void setLastTime(String value) {
        lastTime.postValue(value);
    }

    public LiveData<String> getLastTime() {
        return lastTime;
    }

    public void setCurrentScramble(String value) {
        currentScramble.postValue(value);
    }

    public LiveData<String> getCurrentScramble() {
        return currentScramble;
    }

    public void setCurrentPrs(String value) {
        currentPrs.postValue(value);
    }

    public LiveData<String> getCurrentPrs() {
        return currentPrs;
    }

    public void setCurrentRecords(String value) {
        currentRecords.postValue(value);
    }

    public LiveData<String> getCurrentRecords() {
        return currentRecords;
    }

    public void setLastWcaId(String value) {
        lastWcaId.postValue(value);
    }

    public LiveData<String> getLastWcaId() {
        return lastWcaId;
    }

    public void setDeletedLast(boolean value) {
        deletedLast.postValue(value);
    }

    public LiveData<Boolean> getDeletedLast() {
        return deletedLast;
    }


}
