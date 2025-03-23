package com.example.mytimer;
import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.animation.ObjectAnimator;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.view.WindowManager;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.Arrays;
import java.util.Objects;


public class TimerFrag extends Fragment {
    private View screen;
    private AlertDialog.Builder builder;
    private BottomNavigationView navigation;
    private Button button;
    private ImageButton add;
    private ImageButton next;
    private ImageButton last;
    private ImageButton addTwo;
    private ImageButton dnfSolve;
    private ImageButton deleteSolve;
    private ImageButton abort;
    private TextView scramble;
    private final Boolean[] running = {false};
    private StopWatch stopWatch;
    private String currentT = "0.00";
    private String saveTime;
    private boolean isTimerTouched = false;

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
        addTwo = view.findViewById(R.id.addTwo);
        deleteSolve = view.findViewById(R.id.deleteSolve);
        dnfSolve = view.findViewById(R.id.dnfSolve);
        abort = view.findViewById(R.id.abort);
        builder = new AlertDialog.Builder(requireActivity());
        scramble = view.findViewById(R.id.scramble);
        button.setText(currentT);

        hideAll(true);
        hideImageButton(abort, true);

        screen.setOnTouchListener(new View.OnTouchListener() {
            @SuppressLint("ClickableViewAccessibility")
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if(running[0] && !button.isPressed()) {
                    running[0] = false;
                    stopWatch.stop();
                    requireActivity().getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                    bigTime(button, 90, 70, 300);
                    slideAllIn();
                    disableButton(button, 300);
                    showAll(false, 300);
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

            @Override
            public void onCreateLayout(char[] side) {
                Toast.makeText(getActivity() , Arrays.toString(side), Toast.LENGTH_LONG).show();
            }
        });

        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                running[0] = !running[0];
                if(running[0]) {
                    stopWatch.start();
                    requireActivity().getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                    bigTime(button, 70, 90, 300);
                    slideAllUp();
                    hideImageButton(abort, false);
                    hideAll(false);
                    scrambler.generate();
                } else {
                    scrambler.getLayout();
                    stopWatch.stop();
                    requireActivity().getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                    bigTime(button, 90, 70, 300);
                    slideAllIn();
                    showAll(false, 300);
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

        addTwo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveTime = currentT;
                if(!currentT.contains("+")) {
                    String text = currentT;
                    for(int i = 0; i<text.length(); i++) {
                        if(text.charAt(i) == '.') {
                            text = fixEnteredTimeLive(text, true, false);
                            text = fixEnteredTimeFinal(text);
                            saveTime = text;
                            currentT = text + " +";
                            if(!button.isPressed()) button.setText(currentT);
                            hideAll(true);
                            showImageButton(abort, true, 0);
                            break;
                        }
                    }
                }
            }
        });

        dnfSolve.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveTime = currentT;
                currentT = "DNF";
                if(!button.isPressed()) button.setText(currentT);
                hideAll(true);
                showImageButton(abort, true, 0);
            }
        });

        abort.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(currentT.equals("DNF")) {
                    currentT = saveTime;
                } else if(currentT.contains("+")) {
                    currentT = fixEnteredTimeLive(saveTime, false, true);
                    saveTime = currentT;
                }

                if(!button.isPressed()) button.setText(currentT);
                hideImageButton(abort, true);
                showAll(true, 0);
            }
        });



        add.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final boolean[] isPlus = {false};
                final boolean[] isDnf = {false};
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

                Button plusTwo = dialog.findViewById(R.id.plusTwo);
                Button dnf = dialog.findViewById(R.id.dnf);
                Button check = dialog.findViewById(R.id.check);
                EditText typingBar = dialog.findViewById(R.id.bar_time);
                typingBar.requestFocus();
                typingBar.setRawInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
                dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);

                typingBar.setOnEditorActionListener(new TextView.OnEditorActionListener() {
                    @Override
                    public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                        check.performClick();
                        return true;
                    }
                });



                typingBar.addTextChangedListener(new TextWatcher() {
                    private boolean isEditing = false;
                    final String[] originalText = new String[1];

                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                        originalText[0] = s.toString();
                    }
                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {

                    }

                    @Override
                    public void afterTextChanged(Editable s) {
                        if (isEditing) return;

                        isEditing = true;

                        String fixedText = fixEnteredTimeLive(s.toString(), false, false);
                        if(!fixedText.equals(s.toString()) && !fixedText.equals("DNF")) {
                            typingBar.removeTextChangedListener(this);
                            s.replace(0, s.length(), fixedText);
                            typingBar.addTextChangedListener(this);
                        } else {
                            typingBar.setText(originalText[0]);
                            typingBar.setSelection(originalText[0].length()-1);
                        }

                        isEditing = false;
                    }
                });

                check.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        String enteredRes = typingBar.getText().toString();
                        if(enteredRes.isEmpty()) return;
                        if(isDnf[0]) isPlus[0] = false;

                        String result = fixEnteredTimeLive(enteredRes, isPlus[0], false);
                        result = fixEnteredTimeFinal(result);
                        saveTime = result;
                        if(!result.isEmpty() && !result.equals("DNF")) {
                            if(isPlus[0]) result += " +";
                            if(isDnf[0]) result = "DNF";

                            button.setText(result);
                            currentT = result;
                            if(!isPlus[0] && !isDnf[0]) {
                                hideImageButton(abort, true);
                                showAll(true, 300);
                            } else {
                                hideAll(true);
                                showImageButton(abort, true, 300);
                            }
                            scrambler.generate();
                            dialog.dismiss();
                        }
                    }
                });

                plusTwo.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if(isPlus[0]) {
                            plusTwo.setBackgroundColor(Color.BLACK);
                            isPlus[0] = false;
                        } else {
                            plusTwo.setBackgroundColor(Color.RED);
                            isPlus[0] = true;
                            if(isDnf[0]) dnf.performClick();
                        }
                    }
                });

                dnf.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if(isDnf[0]) {
                            dnf.setBackgroundColor(Color.BLACK);
                            isDnf[0] = false;
                        } else {
                            dnf.setBackgroundColor(Color.RED);
                            isDnf[0] = true;
                            if(isPlus[0]) plusTwo.performClick();
                        }
                    }
                });

                typingBar.setFilters(new InputFilter[]{
                        new InputFilter.LengthFilter(8)});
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

        if(seconds >= 60) {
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

    private void hideImageButton(ImageButton button, boolean now) {
        if(button.getAlpha() == 0f) {
            return;
        }
        button.setClickable(false);
        button.setEnabled(false);
        ObjectAnimator fadeOut = ObjectAnimator.ofFloat(button, "alpha", 1f, 0f);
        if(now) {
            fadeOut.setDuration(0);
        } else {
            fadeOut.setDuration(300);
        }
        fadeOut.start();
    }

    private void showImageButton(ImageButton button, boolean now, int time) {
        ObjectAnimator fadeIn = ObjectAnimator.ofFloat(button, "alpha", 0f, 1f);
        if(now) {
            fadeIn.setDuration(0);
        } else {
            fadeIn.setDuration(300);
        }
        if(button.getVisibility() == Button.INVISIBLE) button.setVisibility(View.VISIBLE);
        fadeIn.start();

        new Handler().postDelayed(() -> {
            button.setClickable(true);
            button.setEnabled(true);
        },time);
    }

    private void hideAll(Boolean now) {
        hideImageButton(addTwo, now);
        hideImageButton(dnfSolve, now);
        hideImageButton(deleteSolve, now);
    }

    private void showAll(Boolean now, int time) {
        showImageButton(addTwo, now, time);
        showImageButton(dnfSolve, now, time);
        showImageButton(deleteSolve, now, time);
    }

    @SuppressLint("DefaultLocale")
    private String fixEnteredTimeLive(String time, boolean plusTwo, boolean minusTwo) {
        String realTime;

        if(time.isEmpty()) return "";

        String cleanTime = time.replace(".", "").replace(":", "");
         if(cleanTime.isEmpty() || Integer.parseInt(cleanTime) == 0) return "";

        cleanTime = cleanTime.replaceFirst("^0+", ""); // Remove leading zero

        int decimals = Integer.parseInt(cleanTime);
        if(plusTwo) decimals += 200;
        if(minusTwo) {
            if(decimals%1000 < 200) {
                decimals -= 4200;
            } else {
                decimals -= 200;
            }
        }
        int len = cleanTime.length();


        if(decimals < 100) {
            realTime = "0." + String.format("%02d", decimals);
        } else if (decimals < 10000) {
            realTime = (decimals/ 100) + "." + String.format("%02d", decimals % 100);
        } else if (decimals < 10000) {
            int minutes = decimals / 6000;
            int remaining = decimals % 6000;
            int seconds = remaining / 100;
            int hundredths = remaining % 100;

            realTime = String.format("%d:%02d.%02d", minutes, seconds, hundredths);
        } else if (len == 5) {
            int minutes = decimals / 10000;
            int seconds = (decimals%10000)/100;
            int hundredths = decimals%100;
            realTime = String.format("%d:%02d.%02d", minutes, seconds, hundredths);
        } else if (len == 6 && decimals < 596000) {
            int seconds = (decimals/10000)*60 + (decimals%10000)/100;
            int hundredths = decimals%100;
            realTime = fixTime(Float.parseFloat(String.format("%d.%02d", seconds, hundredths)));
        } else {
            return "DNF";
        }

        return realTime;
    }

    @SuppressLint("DefaultLocale")
    private String fixEnteredTimeFinal(String result) {
        String finalResult = result;
        finalResult = finalResult.replace(":", "").replace(".", "").replaceFirst("^0+", "");;

        int decimals = Integer.parseInt(finalResult);
        if(decimals<6000) {
            return result;
        } else if(decimals < 10000) {
            int minutes = 1;
            int seconds = (decimals/100)-60;
            int hundredths = decimals%100;

            finalResult = String.format("%d:%02d.%02d", minutes, seconds, hundredths);
        } else if (decimals < 100000) {
            int minutes = decimals/10000 + (decimals%10000)/6000;
            int seconds = ((decimals/100)%100)-((decimals%10000)/6000)*60;
            int hundredths = decimals%100;

            finalResult = String.format("%d:%02d.%02d", minutes, seconds, hundredths);
        } else {
            return result;
        }
        return finalResult;
    }
}