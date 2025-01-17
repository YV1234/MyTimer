package com.example.mytimer;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.provider.ContactsContract;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.animation.ObjectAnimator;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.view.WindowManager;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

public class MainActivity extends AppCompatActivity {
    private View screen;
    private Button button;
    private ImageButton add;
    private ImageButton next;
    private ImageButton last;
    private TextView scramble;
    private ImageButton settings;
    private ImageButton times;
    private ImageButton timerB;
    private final Boolean[] running = {false};
    private StopWatch stopWatch;
    private String currentT = "0.00";
    
    @SuppressLint({"ClickableViewAccessibility", "WrongViewCast"})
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

        screen = findViewById(android.R.id.content);
        button = findViewById(R.id.timer);
        next = findViewById(R.id.next);
        last = findViewById(R.id.last);
        add = findViewById(R.id.add);
        scramble = findViewById(R.id.scramble);
        settings = findViewById(R.id.settings);
        times = findViewById(R.id.times);
        timerB = findViewById(R.id.mainTimer);

        screen.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if(running[0] && !button.isPressed()) {
                    running[0] = false;
                    stopWatch.stop();
                    getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                    bigTime(button, 80, 70, 300);
                    slideAllIn();
                    disableButton(button, 300);
                }
                return false;
            }
        });
        button.setOnTouchListener(new View.OnTouchListener() {
            @SuppressLint("SetTextI18n")
            @Override
            public boolean onTouch(View v, MotionEvent event) {

                if(event.getAction() == MotionEvent.ACTION_DOWN) {
                    if(!running[0]) {
                        button.setTextColor(Color.YELLOW);
                        button.setText("0.00");
                    }
                }

                if(event.getAction() == MotionEvent.ACTION_UP) {
                    button.setTextColor(Color.WHITE);
                    if (!button.isPressed()) {
                        button.setText(currentT);
                    }
                }
                return false;
            }
        });

        stopWatch = new StopWatch();
        stopWatch.setWatchListener(new WatchListener() {
            @SuppressLint("DefaultLocale")
            @Override
            public void onUpdateWatch(float seconds) {
                String text;
                text = fixTime(seconds);
                button.setText(text);
                currentT = text;
            }
        });


        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                running[0] = !running[0];
                if(running[0]) {
                    stopWatch.start();
                    getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                    bigTime(button, 70, 80, 300);
                    slideAllUp();
                } else {
                    stopWatch.stop();
                    getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                    bigTime(button, 80, 70, 300);
                    slideAllIn();
                    disableButton(button, 300);
                }

            }
        });
    }

    private void bigTime(Button button, float startSize, float endSize, int duration) {
        ObjectAnimator animator = ObjectAnimator.ofFloat(button,
                "textSize", startSize, endSize);
        animator.setDuration(duration);
        animator.start();
    }

    private void slideUp(View view, int duration, int multi) {
        ObjectAnimator animator = ObjectAnimator.ofFloat(view, "translationY", 0f, -multi*view.getHeight());
        animator.setDuration(duration);
        animator.start();
    }

    private void slideIn(View view, int duration, int multi) {
        ObjectAnimator animator = ObjectAnimator.ofFloat(view, "translationY", -multi*view.getHeight(), 0f);
        animator.setDuration(duration);
        animator.start();
    }

    private void slideAllIn() {
        slideIn(add, 300, 2);
        slideIn(next, 300, 2);
        slideIn(last, 300, 2);
        slideIn(scramble, 300, 3);
        slideIn(settings, 300, -2);
        slideIn(timerB, 300, -2);
        slideIn(times, 300, -2);
    }

    private void slideAllUp() {
        slideUp(add, 300, 2);
        slideUp(next, 300, 2);
        slideUp(last, 300, 2);
        slideUp(scramble, 300, 3);
        slideUp(settings, 300, -2);
        slideUp(timerB, 300, -2);
        slideUp(times, 300, -2);
    }

    @SuppressLint("DefaultLocale")
    private String fixTime(float seconds) {
        String text;
        int minutes;

        if(seconds > 60) {
            minutes = (int) (seconds/60);
            seconds -= minutes*60;
            text = Integer.toString(minutes) + ':';
            if(seconds < 10) {
                text += '0';
            }
            text += String.format("%.2f", seconds);

        } else {
            text = String.format("%.2f", seconds);
        }

        return text;
    }
    private void disableButton(Button button, int duration) {
        button.setEnabled(false);
        button.setClickable(false);
        new Handler().postDelayed(() -> {
            button.setEnabled(true);
            button.setClickable(true);
        }, duration);
    }
    private void replaceFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }
}