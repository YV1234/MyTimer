package com.example.mytimer;
import android.annotation.SuppressLint;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.util.ArraySet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProvider;
import androidx.lifecycle.ViewModelStoreOwner;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Set;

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

        SharedViewModel viewModel = new ViewModelProvider(this).get(SharedViewModel.class);
        SharedPreferences prefs = getSharedPreferences("app_preferences", MODE_PRIVATE);




        viewModel.setDeletedLast(false);

        if (!prefs.contains("is_first_time")) {
            prefs.edit().clear().apply();
            this.deleteDatabase("timeList");
            SharedPreferences.Editor editor = prefs.edit();
            editor.putBoolean("inspection", false);
            editor.putInt("sizeScram", 26);
            editor.putBoolean("showLayout", true);
            editor.putBoolean("mode", true);
            editor.putBoolean("is_first_time", true);
            editor.putBoolean("pbAlert", true);
            editor.putString("inspectAlert", "none");
            editor.putString("wcaId", "");
            editor.putString("session", "Normal");
            editor.putString("sessions", "Normal|");
            editor.putString("country", "Israel");
            editor.putString("conti", "_Europe");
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
        ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) navigation.getLayoutParams();

        int screenHeight = Resources.getSystem().getDisplayMetrics().heightPixels;
        int navHeight = (int) (64 * getResources().getDisplayMetrics().density);


        params.topMargin = screenHeight - navHeight;
        navigation.setLayoutParams(params);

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