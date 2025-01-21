package com.example.mytimer;
import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.animation.ObjectAnimator;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.view.WindowManager;
import androidx.fragment.app.Fragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import java.util.Objects;


public class TimerFrag extends Fragment {
    private View screen;
    private AlertDialog.Builder builder;
    private BottomNavigationView navigation;
    private Button button;
    private ImageButton add;
    private ImageButton next;
    private ImageButton last;
    private TextView scramble;
    private final Boolean[] running = {false};
    private StopWatch stopWatch;
    private String currentT = "0.00";

    public TimerFrag(){
        // require a empty public constructor
    }

    @SuppressLint({"MissingInflatedId", "ClickableViewAccessibility"})
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view =  inflater.inflate(R.layout.timer_frag, container, false);
        navigation = requireActivity().findViewById(R.id.bottomNavigationView);
        screen = view.findViewById(R.id.screenTimes);
        button = view.findViewById(R.id.timer);
        next = view.findViewById(R.id.next);
        last = view.findViewById(R.id.last);
        add = view.findViewById(R.id.add);
        builder = new AlertDialog.Builder(requireActivity());
        scramble = view.findViewById(R.id.scramble);
        button.setText(currentT);


        screen.setOnTouchListener(new View.OnTouchListener() {
            @SuppressLint("ClickableViewAccessibility")
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if(running[0] && !button.isPressed()) {
                    running[0] = false;
                    stopWatch.stop();
                    requireActivity().getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                    bigTime(button, 90, 80, 300);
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

        Scramble scrambler = new Scramble();
        scrambler.setScrambleListener(new ScrambleListener() {
            @Override
            public void onGenScramble(String newScramble) {
                scramble.setText(newScramble);
            }
        });

        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                running[0] = !running[0];
                if(running[0]) {
                    stopWatch.start();
                    requireActivity().getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                    bigTime(button, 80, 90, 300);
                    slideAllUp();
                    scrambler.generate();
                } else {
                    stopWatch.stop();
                    requireActivity().getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                    bigTime(button, 90, 80, 300);
                    slideAllIn();
                    disableButton(button, 300);
                }

            }
        });

        next.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                scrambler.generate();
            }
        });

        add.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                LayoutInflater inflater = getLayoutInflater();
                View dialogView = inflater.inflate(R.layout.add_time_popup, null);

                AlertDialog.Builder builder = new AlertDialog.Builder(requireActivity());
                builder.setView(dialogView);

                AlertDialog dialog = builder.create();
                dialog.show();
                Objects.requireNonNull(dialog.getWindow()).setBackgroundDrawableResource(android.R.color.transparent);

                float density = getResources().getDisplayMetrics().density;
                int width = (int) (294 * density);  // Convert dp to px for width
                int height = (int) (165 * density); // Convert dp to px for height

                // Set the dialog size (in pixels)
                dialog.getWindow().setLayout(width, height);
                dialog.getWindow().getDecorView().clearFocus();

                EditText typingBar = dialog.findViewById(R.id.bar_time);
                typingBar.requestFocus();
                dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);

                typingBar.setOnEditorActionListener(new TextView.OnEditorActionListener() {
                    @Override
                    public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                        if(actionId == EditorInfo.IME_ACTION_DONE) {
                            String enteredRes = typingBar.getText().toString();
                            String result = fixEnteredTime(enteredRes);
                            if(!result.equals("DNF")) {
                                button.setText(result);
                                scrambler.generate();
                                dialog.dismiss();
                            }
                            return true;
                        }
                        return false;
                    }
                });
            }


        });

        return view;
    }



    private void bigTime(Button button, float startSize, float endSize, int duration) {
        ObjectAnimator animator = ObjectAnimator.ofFloat(button,
                "textSize", startSize, endSize);
        animator.setDuration(duration);
        animator.start();
    }

    public void slideUp(View view, int duration, int multi) {
        ObjectAnimator animator = ObjectAnimator.ofFloat(view, "translationY", 0f, -multi*view.getHeight());
        animator.setDuration(duration);
        animator.start();
    }

    public void slideIn(View view, int duration, int multi) {
        ObjectAnimator animator = ObjectAnimator.ofFloat(view, "translationY", -multi*view.getHeight(), 0f);
        animator.setDuration(duration);
        animator.start();
    }

    private void slideAllIn() {
        slideIn(add, 300, 2);
        slideIn(next, 300, 2);
        slideIn(last, 300, 2);
        slideIn(scramble, 300, 3);
        slideIn(navigation, 300, -2);
    }

    private void slideAllUp() {
        slideUp(add, 300, 2);
        slideUp(next, 300, 2);
        slideUp(last, 300, 2);
        slideUp(scramble, 300, 3);
        slideUp(navigation, 300, -2);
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

    private String fixEnteredTime(String time) {
        StringBuilder realTime = new StringBuilder();
        boolean nonZero = false;
        for(int i = 0; i < time.length(); i++) {
            if(time.charAt(i) != '.') {
                if(nonZero || time.charAt(i) != '0') {
                    nonZero = true;
                    realTime.append(time.charAt(i));
                }
            }
        }
        int len = realTime.length();
        if(len == 1) {
            realTime.insert(0, "0.0");
        } else if (len == 2){
            realTime.insert(0, "0.");
        } else if (len == 3) {
            realTime = new StringBuilder(realTime.charAt(0) + "." + realTime.substring(1, 3));
        } else if (len == 4) {
            realTime = new StringBuilder(realTime.substring(0, 2) + "." + realTime.substring(2, 4));
        } else {
            return "DNF";
        }

        float checkMinutes = Float.parseFloat(String.valueOf(realTime));

        if(checkMinutes >= 60 && (len == 4 || len == 5)) {
            String fixedTime = fixTime(checkMinutes);
            return fixedTime;
        }
        return realTime.toString();
    }
}