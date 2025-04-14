package com.example.mytimer;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.Toast;
import android.widget.ToggleButton;

import androidx.fragment.app.Fragment;

public class Settings extends Fragment {
    private Switch inspectionTog;
    private Switch layoutTog;
    private SeekBar sizeScram;
    private ToggleButton modeButton;


    public Settings(){
        // require a empty public constructor
    }

    @SuppressLint({"MissingInflatedId", "ClickableViewAccessibility"})
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view =  inflater.inflate(R.layout.settings, container, false);

        inspectionTog = view.findViewById(R.id.inspectionTog);
        layoutTog = view.findViewById(R.id.layoutTog);
        sizeScram = view.findViewById(R.id.sizeBar);
        modeButton = view.findViewById(R.id.modeButton);

        SharedPreferences prefs = getActivity().getSharedPreferences("app_preferences", Context.MODE_PRIVATE);
        if(prefs.getBoolean("inspection", false)) {
            inspectionTog.setChecked(true);
            inspectionTog.setThumbTintList(ColorStateList.valueOf(Color.GREEN));
            inspectionTog.setTrackTintList(ColorStateList.valueOf(Color.GREEN));
        } else {
            inspectionTog.setChecked(false);
            inspectionTog.setThumbTintList(ColorStateList.valueOf(Color.RED));
            inspectionTog.setTrackTintList(ColorStateList.valueOf(Color.RED));
        }

        if(!prefs.getBoolean("showLayout", true)) {
            layoutTog.setChecked(false);
            layoutTog.setThumbTintList(ColorStateList.valueOf(Color.RED));
            layoutTog.setTrackTintList(ColorStateList.valueOf(Color.RED));
        }

        if(prefs.getBoolean("mode", true)) {
            modeButton.setChecked(true);
        }


        inspectionTog.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                @SuppressLint("CommitPrefEdits") SharedPreferences.Editor editor = prefs.edit();
                if(!isChecked) {
                    editor.putBoolean("inspection", false);
                    inspectionTog.setThumbTintList(ColorStateList.valueOf(Color.RED));
                    inspectionTog.setTrackTintList(ColorStateList.valueOf(Color.RED));
                } else {
                    editor.putBoolean("inspection", true);
                    inspectionTog.setThumbTintList(ColorStateList.valueOf(Color.GREEN));
                    inspectionTog.setTrackTintList(ColorStateList.valueOf(Color.GREEN));
                }

                editor.apply();
            }
        });

        layoutTog.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                @SuppressLint("CommitPrefEdits") SharedPreferences.Editor editor = prefs.edit();
                if(!isChecked) {
                    editor.putBoolean("showLayout", false);
                    layoutTog.setThumbTintList(ColorStateList.valueOf(Color.RED));
                    layoutTog.setTrackTintList(ColorStateList.valueOf(Color.RED));
                } else {
                    editor.putBoolean("showLayout", true);
                    layoutTog.setThumbTintList(ColorStateList.valueOf(Color.GREEN));
                    layoutTog.setTrackTintList(ColorStateList.valueOf(Color.GREEN));
                }

                editor.apply();
            }
        });


        modeButton.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                @SuppressLint("CommitPrefEdits") SharedPreferences.Editor editor = prefs.edit();
                if(!isChecked) {
                    editor.putBoolean("mode", false);
                    Toast.makeText(getContext(), "Changed to typing mode", Toast.LENGTH_SHORT).show();
                } else {
                    editor.putBoolean("mode", true);
                    Toast.makeText(getContext(), "Changed to timer mode", Toast.LENGTH_SHORT).show();
                }

                editor.apply();
            }
        });



        return view;
    }
}