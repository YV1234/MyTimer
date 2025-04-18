package com.example.mytimer;
import android.annotation.SuppressLint;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.Arrays;

public class MainActivity extends AppCompatActivity {
    private Fragment currentFragment;
    private BottomNavigationView navigation;

    @SuppressLint({"ClickableViewAccessibility", "WrongViewCast", "NonConstantResourceId", "MissingInflatedId"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        SharedPreferences prefs = getSharedPreferences("app_preferences", MODE_PRIVATE);

        if (!prefs.contains("is_first_time")) {
            SharedPreferences.Editor editor = prefs.edit();
            editor.putBoolean("inspection", false);
            editor.putInt("sizeScram", 26);
            editor.putBoolean("showLayout", true);
            editor.putBoolean("mode", true);
            editor.putBoolean("is_first_time", true);
            editor.putBoolean("singleAlert", true);
            editor.putBoolean("averageAlert", true);
            editor.putString("inspectAlert", "none");
            editor.apply();
        }

        if (savedInstanceState == null) {
            Fragment defaultFragment = new TimerFrag();
            currentFragment = defaultFragment;
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragmentContainer, defaultFragment)
                    .commit();
        } else {
            currentFragment = getSupportFragmentManager().findFragmentById(R.id.fragmentContainer);
        }

        navigation = findViewById(R.id.bottomNavigationView);

        navigation.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            if(item.getItemId() == R.id.timerB) {
                selectedFragment = new TimerFrag();
            } else if(item.getItemId() == R.id.times) {
                selectedFragment = new TimesListFrag();
            } else if(item.getItemId() == R.id.settings) {
                selectedFragment = new Settings();
            }

            if (selectedFragment != null && (currentFragment == null || !currentFragment.getClass().equals(selectedFragment.getClass()))) {

                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragmentContainer, selectedFragment)
                        .setTransition(FragmentTransaction.TRANSIT_FRAGMENT_FADE)
                        .commit();
                currentFragment = selectedFragment;
                return true;
            }



            return false;
        });
    }
}