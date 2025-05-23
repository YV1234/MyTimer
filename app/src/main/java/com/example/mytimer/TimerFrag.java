package com.example.mytimer;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextWatcher;
import android.text.style.StyleSpan;
import android.text.style.UnderlineSpan;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.animation.ObjectAnimator;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.ImageButton;
import android.widget.TextView;
import android.view.WindowManager;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.Objects;


public class TimerFrag extends Fragment {
    private View screen;
    private AlertDialog.Builder builder;
    private BottomNavigationView navigation;
    private Button button;
    private TextView inspectionButton;
    private TextView averages;
    private TextView stats;
    private TextView pbAvg;
    private TextView pbSingle;
    private ImageButton add;
    private ImageButton next;
    private ImageButton last;
    private ImageButton addTwo;
    private ImageButton dnfSolve;
    private ImageButton deleteSolve;
    private ImageButton abort;
    private TextView scramble;
    private TextView inspecting;
    private final Boolean[] running = {false};
    private StopWatch stopWatch;
    private StopWatch inspectWatch;
    private String currentT = "0.00";
    private String saveTime;
    private String currentScr;
    private SharedViewModel viewModel;
    private boolean isTimerTouched = false;
    private boolean inspection = false;
    private boolean typing = false;
    private Vibrator vibrator;
    private boolean eightWarn = false;
    private boolean twelveWarn = false;
    private boolean inspectionPlus = false;
    private boolean inspectionFinished = false;
    private boolean isInspecting = false;
    private boolean isTiming = false;
    private boolean updating = false;
    private String inspectAlert;
    private GridLayout cubeLayout;

    public TimerFrag(){
        // require a empty public constructor
    }

    @SuppressLint({"MissingInflatedId", "ClickableViewAccessibility", "SetTextI18n"})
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
        inspectionButton = view.findViewById(R.id.inspectionButton);
        builder = new AlertDialog.Builder(requireActivity());
        scramble = view.findViewById(R.id.scramble);
        inspecting = view.findViewById(R.id.inspecting);
        cubeLayout = view.findViewById(R.id.cubeLayout);
        averages = view.findViewById(R.id.averages);
        stats = view.findViewById(R.id.stats);
        pbAvg = view.findViewById(R.id.pbAvg);
        pbSingle = view.findViewById(R.id.pbSingleAlert);
        button.setText(currentT);
        viewModel = new ViewModelProvider(requireActivity()).get(SharedViewModel.class);
        DBHandler db = new DBHandler(getContext());
        vibrator = (Vibrator) requireActivity().getSystemService(Context.VIBRATOR_SERVICE);
        SharedPreferences prefs = getActivity().getSharedPreferences("app_preferences", Context.MODE_PRIVATE);

        if(!prefs.getBoolean("showLayout", true)) {
            cubeLayout.setVisibility(View.INVISIBLE);
        }

        if(!prefs.getBoolean("mode", true)) {
            typing = true;
        } else {
            inspectionButton.setVisibility(View.INVISIBLE);
        }

        if(prefs.getBoolean("inspection", true)) {
            inspection = true;
        } else if(typing) {
            inspectionButton.setVisibility(View.INVISIBLE);
        }

        inspectAlert = prefs.getString("inspectAlert", "none");

        scramble.setTextSize(prefs.getInt("sizeScram", 26));
        inspecting.setVisibility(View.INVISIBLE);
        hideAll(true);
        hideImageButton(abort, true);
        averages.setText("Ao5: " + db.getAverageOfNum(5, false) + "\n" +
                "Ao12: " + db.getAverageOfNum(12, false) + "\n" +
                "Ao50: " + db.getAverageOfNum(50, false) + "\n" +
                "Ao100: " + db.getAverageOfNum(100, false));

        stats.setText("Mean: " + db.getAverageOfNum(-1, true) + "\n" +
                "Mo3: " + db.getAverageOfNum(3, true) + "\n" +
                "Best: " + db.getBestTime() +"\n" +
                "Count: " + db.getSolvesCount());

//        for (int i = 0; i < cubeLayout.getChildCount(); i++) {
//            View sticker = cubeLayout.getChildAt(i);
//            GridLayout.LayoutParams params = (GridLayout.LayoutParams) sticker.getLayoutParams();
//            params.setMargins(5, 5, 5, 5);
//            sticker.setLayoutParams(params);
//        }


        screen.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(typing) {
                    if(isInspecting && !button.isPressed()) {
                        inspectionButton.setVisibility(View.VISIBLE);
                        inspecting.setVisibility(View.INVISIBLE);
                        inspectWatch.stop();
                        isInspecting = false;
                        button.setText(currentT);
                        bigTime(button, 90, 70, 300);
                        slideAllIn();
                        return;
                    }
                    return;
                }

                if(inspection && isInspecting && !isTiming && !button.isPressed()) {
                    inspectWatch.stop();
                    stopWatch.start(false);
                    isTiming = true;
                    isInspecting = false;
                    running[0] = true;
                }
            }
        });



        screen.setOnTouchListener(new View.OnTouchListener() {
            @SuppressLint({"ClickableViewAccessibility", "SetTextI18n"})
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if(typing) {
                    return false;
                }

                if(isInspecting && !button.isPressed()) {
                    if(event.getAction() == MotionEvent.ACTION_DOWN) {
                        if(!running[0] || isInspecting) {
                            button.setTextColor(Color.YELLOW);
                        }
                    }

                    if(event.getAction() == MotionEvent.ACTION_UP) {
                        button.setTextColor(Color.WHITE);
                    }
                    return false;
                }

                if(running[0] && !button.isPressed()) {
                    running[0] = false;

                    stopWatch.stop();
                    isTiming = false;
                    requireActivity().getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                    bigTime(button, 90, 70, 300);
                    slideAllIn();
                    disableButton(button, 300);
                    if(inspectionFinished || inspectionPlus) {
                        showImageButton(abort, false, 300);
                    } else {
                        showAll(false, 300);
                    }
                    new Handler().postDelayed(() -> {
                        db.addSolve(currentScr, saveTime, inspectionFinished, inspectionPlus, getContext());
                        viewModel.setDeletedLast(false);
                        inspectionFinished = false;
                        inspectionPlus = false;
                    }, 100);

                    new Handler().postDelayed(() -> {
                        String ao5 = db.getAverageOfNum(5, false);
                        String ao12 = db.getAverageOfNum(12, false);
                        String ao50 = db.getAverageOfNum(50, false);
                        String ao100 = db.getAverageOfNum(100, false);

                        stats.setText("Mean: " + db.getAverageOfNum(-1, true) + "\n" +
                                "Mo3: " + db.getAverageOfNum(3, true) + "\n" +
                                "Best: " + db.getBestTime() +"\n" +
                                "Count: " + db.getSolvesCount());

                        SpannableStringBuilder builder = new SpannableStringBuilder();

                        wasPb(saveTime, db, 1);

                        if (wasPb(ao5, db, 5)) {
                            SpannableString s = new SpannableString("Ao5: " + ao5 + "\n");
                            s.setSpan(new UnderlineSpan(), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                            s.setSpan(new StyleSpan(Typeface.BOLD), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                            builder.append(s);
                        } else {
                            builder.append("Ao5: " + ao5 + "\n");
                        }

                        if (wasPb(ao12, db, 12)) {
                            SpannableString s = new SpannableString("Ao12: " + ao12 + "\n");
                            s.setSpan(new UnderlineSpan(), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                            s.setSpan(new StyleSpan(Typeface.BOLD), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

                            builder.append(s);
                        } else {
                            builder.append("Ao12: " + ao12 + "\n");
                        }

                        if (wasPb(ao50, db, 50)) {
                            SpannableString s = new SpannableString("Ao50: " + ao50 + "\n");
                            s.setSpan(new UnderlineSpan(), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                            s.setSpan(new StyleSpan(Typeface.BOLD), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                            builder.append(s);
                        } else {
                            builder.append("Ao50: " + ao50 + "\n");
                        }

                        if (wasPb(ao100, db, 100)) {
                            SpannableString s = new SpannableString("Ao100: " + ao100);
                            s.setSpan(new UnderlineSpan(), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                            s.setSpan(new StyleSpan(Typeface.BOLD), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                            builder.append(s);
                        } else {
                            builder.append("Ao100: " + ao100);
                        }

                        averages.setText(builder);

                    }, 100);

                }
                return false;
            }
        });
        button.setOnTouchListener(new View.OnTouchListener() {
            @SuppressLint("SetTextI18n")
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if(typing) return false;

                if(event.getAction() == MotionEvent.ACTION_DOWN) {
                    if(!running[0] || isInspecting) {
                        button.setTextColor(Color.YELLOW);
                        if(!isInspecting) button.setText("0.00");
                    } else if (isTiming) {
                        button.performClick();
                    }
                }

                if(event.getAction() == MotionEvent.ACTION_UP) {
                    button.setTextColor(Color.WHITE);
                    if (!button.isPressed()) {
                        if(!isInspecting) button.setText(currentT);
                    }
                }
                return false;
            }
        });

        inspectWatch = new StopWatch();
        inspectWatch.setWatchListener(new WatchListener() {
            @SuppressLint("DefaultLocale")
            @Override
            public void onUpdateWatch(float seconds) {
                String text;
                text = String.valueOf((int) seconds);

                if(text.equals("8")) {
                    inspecting.setText("8 seconds!");
                    if(!eightWarn) {
                        whatAlert(inspectAlert);
                    }
                    eightWarn = true;
                } else if(text.equals("12")) {
                    inspecting.setText("12 seconds!");
                    if(!twelveWarn) {
                        whatAlert(inspectAlert);
                    }
                    twelveWarn = true;
                } else if(text.equals("15") || text.equals("16")) {
                    inspecting.setText("15 seconds!");
                    text = "+2";
                    inspectionPlus = true;
                } else if(text.equals("17")) {
                    inspecting.setText("DNF");
                    text = "DNF";
                    inspectionPlus = false;
                    inspectionFinished = true;
                    inspectWatch.stop();
                }

                button.setText(text);

            }

            @Override
            public void onWatchStop() {
                inspecting.setVisibility(View.INVISIBLE);
                inspecting.setText("Inspecting");
                twelveWarn = false;
                eightWarn = false;
            }
        });


        stopWatch = new StopWatch();
        stopWatch.setWatchListener(new WatchListener() {
            @SuppressLint("DefaultLocale")
            @Override
            public void onUpdateWatch(float seconds) {
                String text;
                text = fixTime(seconds);

                if(isInspecting) {
                    text = String.valueOf((int) seconds);
                }

                if(updating) {
                    updating = false;
                    return;
                }


                button.setText(text);
                currentT = text;
                saveTime = text;
                viewModel.setLastTime(currentT);

            }

            @Override
            public void onWatchStop() {
                enableNavigationButton(navigation);
                if(inspectionFinished) {
                    updating = true;
                    saveTime = currentT;
                    currentT = "DNF";
                    button.setText(currentT);
                    viewModel.setLastTime(currentT);
                } else if(inspectionPlus) {
                    updating = true;
                    currentT = fixEnteredTimeLive(currentT, true, false);
                    currentT = fixEnteredTimeFinal(currentT);
                    saveTime = currentT;
                    currentT += "+";
                    button.setText(currentT);
                    viewModel.setLastTime(currentT);
                }


            }
        });

        Scramble scrambler = new Scramble();



        scrambler.setScrambleListener(new ScrambleListener() {
            @Override
            public void onGenScramble(String newScramble) {
                currentScr = (String) scramble.getText();
                viewModel.setLastScramble(currentScr);
                viewModel.setScramble(newScramble);
                scramble.setText(newScramble);
                viewModel.setCurrentScramble(newScramble);
            }
        });



        button.setOnClickListener(new View.OnClickListener() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onClick(View v) {
                if(typing) {
                    if(isInspecting) {
                        inspectionButton.setVisibility(View.VISIBLE);
                        inspecting.setVisibility(View.INVISIBLE);
                        inspectWatch.stop();
                        isInspecting = false;
                        button.setText(currentT);
                        bigTime(button, 90, 70, 300);
                        slideAllIn();
                        if(!currentT.contains("+") && !currentT.contains("DNF") && !currentT.equals("0.00")) {
                            showAll(false, 300);
                        } else if(!currentT.equals("0.00")) {
                            showImageButton(abort, false, 300);
                        }
                        return;
                    }
                    add.performClick();
                    return;
                }

                if(pbAvg.getVisibility() == View.VISIBLE) {
                    pbAvg.setVisibility(View.INVISIBLE);
                }

                if(pbSingle.getVisibility() == View.VISIBLE) {
                    pbSingle.setVisibility(View.INVISIBLE);
                }


                disableNavigationButton(navigation);
                running[0] = !running[0];
                if(running[0]) {
                    if(inspection && !isInspecting && !isTiming) {
                        isInspecting = true;
                        inspectWatch.start(true);
                        running[0] = false;
                        inspecting.setVisibility(View.VISIBLE);
                    } else {
                        if(isInspecting) inspectWatch.stop();
                        isInspecting = false;
                        isTiming = true;
                        stopWatch.start(false);
                        if(inspection) return;
                    }

                    disableImageButton(add, 100);
                    requireActivity().getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                    bigTime(button, 70,90, 300);
                    slideAllUp();
                    hideImageButton(abort, false);
                    hideAll(false);
                    scrambler.generate("no");



                    new Handler().postDelayed(() -> {
                        createLayout(scrambler);
                    },100);
                } else {
                    stopWatch.stop();
                    isTiming = false;
                    requireActivity().getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                    bigTime(button, 90, 70, 300);
                    slideAllIn();
                    if(inspectionFinished || inspectionPlus) {
                        showImageButton(abort, false, 300);
                    } else {
                        showAll(false, 300);
                    }
                    disableButton(button, 300);

                    new Handler().postDelayed(() -> {
                        //Toast.makeText(getActivity() , inspectionFinished + " " + inspectionPlus, Toast.LENGTH_SHORT).show();
                        db.addSolve(currentScr, saveTime, inspectionFinished, inspectionPlus, getContext());
                        viewModel.setDeletedLast(false);
                        inspectionFinished = false;
                        inspectionPlus = false;
                    }, 100);



                    new Handler().postDelayed(() -> {
                        String ao5 = db.getAverageOfNum(5, false);
                        String ao12 = db.getAverageOfNum(12, false);
                        String ao50 = db.getAverageOfNum(50, false);
                        String ao100 = db.getAverageOfNum(100, false);

                        stats.setText("Mean: " + db.getAverageOfNum(-1, true) + "\n" +
                                "Mo3: " + db.getAverageOfNum(3, true) + "\n" +
                                "Best: " + db.getBestTime() +"\n" +
                                "Count: " + db.getSolvesCount());

                        SpannableStringBuilder builder = new SpannableStringBuilder();

                        wasPb(saveTime, db, 1);

                        if (wasPb(ao5, db, 5)) {
                            SpannableString s = new SpannableString("Ao5: " + ao5 + "\n");
                            s.setSpan(new UnderlineSpan(), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                            s.setSpan(new StyleSpan(Typeface.BOLD), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                            builder.append(s);
                        } else {
                            builder.append("Ao5: " + ao5 + "\n");
                        }

                        if (wasPb(ao12, db, 12)) {
                            SpannableString s = new SpannableString("Ao12: " + ao12 + "\n");
                            s.setSpan(new UnderlineSpan(), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                            s.setSpan(new StyleSpan(Typeface.BOLD), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

                            builder.append(s);
                        } else {
                            builder.append("Ao12: " + ao12 + "\n");
                        }

                        if (wasPb(ao50, db, 50)) {
                            SpannableString s = new SpannableString("Ao50: " + ao50 + "\n");
                            s.setSpan(new UnderlineSpan(), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                            s.setSpan(new StyleSpan(Typeface.BOLD), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                            builder.append(s);
                        } else {
                            builder.append("Ao50: " + ao50 + "\n");
                        }

                        if (wasPb(ao100, db, 100)) {
                            SpannableString s = new SpannableString("Ao100: " + ao100);
                            s.setSpan(new UnderlineSpan(), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                            s.setSpan(new StyleSpan(Typeface.BOLD), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                            builder.append(s);
                        } else {
                            builder.append("Ao100: " + ao100);
                        }

                        averages.setText(builder);

                    }, 100);

                }

            }
        });

        inspectionButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(!isInspecting) {
                    if(pbAvg.getVisibility() == View.VISIBLE) {
                        pbAvg.setVisibility(View.INVISIBLE);
                    }

                    if(pbSingle.getVisibility() == View.VISIBLE) {
                        pbSingle.setVisibility(View.VISIBLE);
                    }

                    inspectWatch.start(true);
                    isInspecting = true;
                    inspectionButton.setVisibility(View.INVISIBLE);
                    inspecting.setVisibility(View.VISIBLE);
                    bigTime(button, 70,90, 300);
                    slideAllUp();
                    hideImageButton(abort, false);
                    hideAll(false);
                } else {
                    button.performClick();
                }
            }
        });

        next.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                disableImageButton(last, 10);
                if(scramble.getText().equals(viewModel.getLastScramble().getValue())) {
                    String updateScr = viewModel.getScramble().getValue();
                    viewModel.setCurrentScramble(updateScr);
                    scramble.setText(updateScr);
                    scrambler.generate(updateScr);
                    new Handler().postDelayed(() -> {
                        createLayout(scrambler);
                    },100);
                    return;
                }

                scrambler.generate("no");
                new Handler().postDelayed(() -> {
                    createLayout(scrambler);
                },100);
            }
        });

        last.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                disableImageButton(next, 10);
                String updateScr = viewModel.getLastScramble().getValue();

                if(updateScr.equals("R' F R F2 U' F R2 U' F'")) {
                    return;
                }

                scramble.setText(updateScr);
                scrambler.generate(updateScr);
                new Handler().postDelayed(() -> {
                    createLayout(scrambler);
                },100);

                viewModel.setCurrentScramble(updateScr);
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
                            currentT = text + "+";
                            viewModel.setLastTime(currentT);
                            if(!button.isPressed()) button.setText(currentT);
                            hideAll(true);
                            showImageButton(abort, true, 0);
                            break;
                        }
                    }
                    db.updateSolveTime(1, 0, saveTime, 0);
                    new Handler().postDelayed(() -> {
                        String ao5 = db.getAverageOfNum(5, false);
                        String ao12 = db.getAverageOfNum(12, false);
                        String ao50 = db.getAverageOfNum(50, false);
                        String ao100 = db.getAverageOfNum(100, false);

                        stats.setText("Mean: " + db.getAverageOfNum(-1, true) + "\n" +
                                "Mo3: " + db.getAverageOfNum(3, true) + "\n" +
                                "Best: " + db.getBestTime() +"\n" +
                                "Count: " + db.getSolvesCount());

                        SpannableStringBuilder builder = new SpannableStringBuilder();

                        wasPb(saveTime, db, 1);

                        if (wasPb(ao5, db, 5)) {
                            SpannableString s = new SpannableString("Ao5: " + ao5 + "\n");
                            s.setSpan(new UnderlineSpan(), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                            s.setSpan(new StyleSpan(Typeface.BOLD), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                            builder.append(s);
                        } else {
                            builder.append("Ao5: " + ao5 + "\n");
                        }

                        if (wasPb(ao12, db, 12)) {
                            SpannableString s = new SpannableString("Ao12: " + ao12 + "\n");
                            s.setSpan(new UnderlineSpan(), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                            s.setSpan(new StyleSpan(Typeface.BOLD), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

                            builder.append(s);
                        } else {
                            builder.append("Ao12: " + ao12 + "\n");
                        }

                        if (wasPb(ao50, db, 50)) {
                            SpannableString s = new SpannableString("Ao50: " + ao50 + "\n");
                            s.setSpan(new UnderlineSpan(), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                            s.setSpan(new StyleSpan(Typeface.BOLD), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                            builder.append(s);
                        } else {
                            builder.append("Ao50: " + ao50 + "\n");
                        }

                        if (wasPb(ao100, db, 100)) {
                            SpannableString s = new SpannableString("Ao100: " + ao100);
                            s.setSpan(new UnderlineSpan(), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                            s.setSpan(new StyleSpan(Typeface.BOLD), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                            builder.append(s);
                        } else {
                            builder.append("Ao100: " + ao100);
                        }

                        averages.setText(builder);

                    }, 100);
                }
            }
        });

        dnfSolve.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveTime = currentT;
                currentT = "DNF";
                viewModel.setLastTime(currentT);
                if(!button.isPressed()) button.setText(currentT);
                hideAll(true);
                showImageButton(abort, true, 0);

                db.updateSolveTime(0, 1, saveTime, 0);
                new Handler().postDelayed(() -> {
                    String ao5 = db.getAverageOfNum(5, false);
                    String ao12 = db.getAverageOfNum(12, false);
                    String ao50 = db.getAverageOfNum(50, false);
                    String ao100 = db.getAverageOfNum(100, false);

                    stats.setText("Mean: " + db.getAverageOfNum(-1, true) + "\n" +
                            "Mo3: " + db.getAverageOfNum(3, true) + "\n" +
                            "Best: " + db.getBestTime() +"\n" +
                            "Count: " + db.getSolvesCount());

                    SpannableStringBuilder builder = new SpannableStringBuilder();

                    wasPb(saveTime, db, 1);

                    if (wasPb(ao5, db, 5)) {
                        SpannableString s = new SpannableString("Ao5: " + ao5 + "\n");
                        s.setSpan(new UnderlineSpan(), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                        s.setSpan(new StyleSpan(Typeface.BOLD), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                        builder.append(s);
                    } else {
                        builder.append("Ao5: " + ao5 + "\n");
                    }

                    if (wasPb(ao12, db, 12)) {
                        SpannableString s = new SpannableString("Ao12: " + ao12 + "\n");
                        s.setSpan(new UnderlineSpan(), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                        s.setSpan(new StyleSpan(Typeface.BOLD), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

                        builder.append(s);
                    } else {
                        builder.append("Ao12: " + ao12 + "\n");
                    }

                    if (wasPb(ao50, db, 50)) {
                        SpannableString s = new SpannableString("Ao50: " + ao50 + "\n");
                        s.setSpan(new UnderlineSpan(), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                        s.setSpan(new StyleSpan(Typeface.BOLD), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                        builder.append(s);
                    } else {
                        builder.append("Ao50: " + ao50 + "\n");
                    }

                    if (wasPb(ao100, db, 100)) {
                        SpannableString s = new SpannableString("Ao100: " + ao100);
                        s.setSpan(new UnderlineSpan(), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                        s.setSpan(new StyleSpan(Typeface.BOLD), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                        builder.append(s);
                    } else {
                        builder.append("Ao100: " + ao100);
                    }

                    averages.setText(builder);

                }, 100);
            }
        });

        deleteSolve.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                View dialogView = inflater.inflate(R.layout.delete_solve_dialog, null);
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

                Button cancel = dialog.findViewById(R.id.cancel);
                Button remove = dialog.findViewById(R.id.remove);

                cancel.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        dialog.dismiss();
                    }
                });

                remove.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        db.deleteLastSolve();
                        button.setText("0.00");
                        viewModel.setLastTime("0.00");
                        currentT = "0.00";
                        saveTime = "0.00";
                        hideAll(true);

                        new Handler().postDelayed(() -> {
                            String ao5 = db.getAverageOfNum(5, false);
                            String ao12 = db.getAverageOfNum(12, false);
                            String ao50 = db.getAverageOfNum(50, false);
                            String ao100 = db.getAverageOfNum(100, false);

                            stats.setText("Mean: " + db.getAverageOfNum(-1, true) + "\n" +
                                    "Mo3: " + db.getAverageOfNum(3, true) + "\n" +
                                    "Best: " + db.getBestTime() +"\n" +
                                    "Count: " + db.getSolvesCount());

                            SpannableStringBuilder builder = new SpannableStringBuilder();

                            wasPb(saveTime, db, 1);

                            if (wasPb(ao5, db, 5)) {
                                SpannableString s = new SpannableString("Ao5: " + ao5 + "\n");
                                s.setSpan(new UnderlineSpan(), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                                s.setSpan(new StyleSpan(Typeface.BOLD), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                                builder.append(s);
                            } else {
                                builder.append("Ao5: " + ao5 + "\n");
                            }

                            if (wasPb(ao12, db, 12)) {
                                SpannableString s = new SpannableString("Ao12: " + ao12 + "\n");
                                s.setSpan(new UnderlineSpan(), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                                s.setSpan(new StyleSpan(Typeface.BOLD), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

                                builder.append(s);
                            } else {
                                builder.append("Ao12: " + ao12 + "\n");
                            }

                            if (wasPb(ao50, db, 50)) {
                                SpannableString s = new SpannableString("Ao50: " + ao50 + "\n");
                                s.setSpan(new UnderlineSpan(), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                                s.setSpan(new StyleSpan(Typeface.BOLD), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                                builder.append(s);
                            } else {
                                builder.append("Ao50: " + ao50 + "\n");
                            }

                            if (wasPb(ao100, db, 100)) {
                                SpannableString s = new SpannableString("Ao100: " + ao100);
                                s.setSpan(new UnderlineSpan(), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                                s.setSpan(new StyleSpan(Typeface.BOLD), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                                builder.append(s);
                            } else {
                                builder.append("Ao100: " + ao100);
                            }

                            averages.setText(builder);

                        }, 100);

                        dialog.dismiss();
                    }
                });

            }
        });

        abort.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(currentT.equals("DNF")) {
                    currentT = db.getLastTime();
                } else if(currentT.contains("+")) {
                    currentT = fixEnteredTimeLive(db.getLastTime(), false, true);
                    currentT = fixEnteredTimeFinal(currentT);
                }

                saveTime = currentT;
                viewModel.setLastTime(currentT);
                if(!button.isPressed()) button.setText(currentT);
                hideImageButton(abort, true);
                showAll(true, 0);

                db.updateSolveTime(0, 0, saveTime, 0);
                new Handler().postDelayed(() -> {
                    String ao5 = db.getAverageOfNum(5, false);
                    String ao12 = db.getAverageOfNum(12, false);
                    String ao50 = db.getAverageOfNum(50, false);
                    String ao100 = db.getAverageOfNum(100, false);

                    stats.setText("Mean: " + db.getAverageOfNum(-1, true) + "\n" +
                            "Mo3: " + db.getAverageOfNum(3, true) + "\n" +
                            "Best: " + db.getBestTime() +"\n" +
                            "Count: " + db.getSolvesCount());

                    SpannableStringBuilder builder = new SpannableStringBuilder();

                    wasPb(saveTime, db, 1);

                    if (wasPb(ao5, db, 5)) {
                        SpannableString s = new SpannableString("Ao5: " + ao5 + "\n");
                        s.setSpan(new UnderlineSpan(), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                        s.setSpan(new StyleSpan(Typeface.BOLD), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                        builder.append(s);
                    } else {
                        builder.append("Ao5: " + ao5 + "\n");
                    }

                    if (wasPb(ao12, db, 12)) {
                        SpannableString s = new SpannableString("Ao12: " + ao12 + "\n");
                        s.setSpan(new UnderlineSpan(), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                        s.setSpan(new StyleSpan(Typeface.BOLD), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

                        builder.append(s);
                    } else {
                        builder.append("Ao12: " + ao12 + "\n");
                    }

                    if (wasPb(ao50, db, 50)) {
                        SpannableString s = new SpannableString("Ao50: " + ao50 + "\n");
                        s.setSpan(new UnderlineSpan(), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                        s.setSpan(new StyleSpan(Typeface.BOLD), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                        builder.append(s);
                    } else {
                        builder.append("Ao50: " + ao50 + "\n");
                    }

                    if (wasPb(ao100, db, 100)) {
                        SpannableString s = new SpannableString("Ao100: " + ao100);
                        s.setSpan(new UnderlineSpan(), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                        s.setSpan(new StyleSpan(Typeface.BOLD), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                        builder.append(s);
                    } else {
                        builder.append("Ao100: " + ao100);
                    }

                    averages.setText(builder);

                }, 100);
            }
        });



        add.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                disableButton(button, 100);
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
                            if(isPlus[0]) result += "+";
                            if(isDnf[0]) result = "DNF";

                            button.setText(result);
                            currentT = result;
                            viewModel.setLastTime(currentT);
                            if(!isPlus[0] && !isDnf[0]) {
                                hideImageButton(abort, true);
                                showAll(true, 300);
                            } else {
                                hideAll(true);
                                showImageButton(abort, true, 300);
                            }
                            scrambler.generate("no");
                            new Handler().postDelayed(() -> {
                                createLayout(scrambler);
                            },100);
                            dialog.dismiss();

                            if(pbAvg.getVisibility() == View.VISIBLE) {
                                pbAvg.setVisibility(View.INVISIBLE);
                            }

                            if(pbSingle.getVisibility() == View.VISIBLE) {
                                pbSingle.setVisibility(View.INVISIBLE);
                            }

                            db.addSolve(currentScr, saveTime, isDnf[0], isPlus[0], getContext());
                            if(pbAvg.getVisibility() == View.VISIBLE) {
                                pbAvg.setVisibility(View.INVISIBLE);
                            }

                            if(pbSingle.getVisibility() == View.VISIBLE) {
                                pbSingle.setVisibility(View.INVISIBLE);
                            }
                            viewModel.setDeletedLast(false);

                            new Handler().postDelayed(() -> {
                                String ao5 = db.getAverageOfNum(5, false);
                                String ao12 = db.getAverageOfNum(12, false);
                                String ao50 = db.getAverageOfNum(50, false);
                                String ao100 = db.getAverageOfNum(100, false);

                                stats.setText("Mean: " + db.getAverageOfNum(-1, true) + "\n" +
                                        "Mo3: " + db.getAverageOfNum(3, true) + "\n" +
                                        "Best: " + db.getBestTime() +"\n" +
                                        "Count: " + db.getSolvesCount());

                                SpannableStringBuilder builder = new SpannableStringBuilder();

                                wasPb(saveTime, db, 1);

                                if (wasPb(ao5, db, 5)) {
                                    SpannableString s = new SpannableString("Ao5: " + ao5 + "\n");
                                    s.setSpan(new UnderlineSpan(), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                                    s.setSpan(new StyleSpan(Typeface.BOLD), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                                    builder.append(s);
                                } else {
                                    builder.append("Ao5: " + ao5 + "\n");
                                }

                                if (wasPb(ao12, db, 12)) {
                                    SpannableString s = new SpannableString("Ao12: " + ao12 + "\n");
                                    s.setSpan(new UnderlineSpan(), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                                    s.setSpan(new StyleSpan(Typeface.BOLD), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

                                    builder.append(s);
                                } else {
                                    builder.append("Ao12: " + ao12 + "\n");
                                }

                                if (wasPb(ao50, db, 50)) {
                                    SpannableString s = new SpannableString("Ao50: " + ao50 + "\n");
                                    s.setSpan(new UnderlineSpan(), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                                    s.setSpan(new StyleSpan(Typeface.BOLD), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                                    builder.append(s);
                                } else {
                                    builder.append("Ao50: " + ao50 + "\n");
                                }

                                if (wasPb(ao100, db, 100)) {
                                    SpannableString s = new SpannableString("Ao100: " + ao100);
                                    s.setSpan(new UnderlineSpan(), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                                    s.setSpan(new StyleSpan(Typeface.BOLD), 0, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                                    builder.append(s);
                                } else {
                                    builder.append("Ao100: " + ao100);
                                }

                                averages.setText(builder);

                            }, 100);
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

        if(scramble.getText().equals("R' F R F2 U' F R2 U' F'")) {
            String existingScramble = viewModel.getScramble().getValue();
            String lastTime = viewModel.getLastTime().getValue();
            if(existingScramble == null) {
                viewModel.setLastTime("0.00");
                scrambler.generate("no");
                new Handler().postDelayed(() -> {
                    createLayout(scrambler);
                },100);
            } else {
                currentT = lastTime;
                String lastScr = viewModel.getLastScramble().getValue();
                String currentScramble = viewModel.getCurrentScramble().getValue();

                if(lastScr.equals(currentScramble) && lastScr != null) {
                    existingScramble = currentScramble;
                }

                button.setText(lastTime);
                if(db.getSolvesCount() == 0 || viewModel.getDeletedLast().getValue()) {
                    currentT = "0.00";
                    button.setText("0.00");
                }

                if(!lastTime.contains("+") && !lastTime.contains("DNF") && !currentT.equals("0.00") && !(db.getSolvesCount() == 0)) {
                    showAll(true, 0);
                } else if(!currentT.equals("0.00") && !(db.getSolvesCount() == 0)) {
                    showImageButton(abort, true, 0);
                }

                scrambler.generate(existingScramble);
                scramble.setText(existingScramble);
                new Handler().postDelayed(() -> {
                    createLayout(scrambler);
                },20);
            }
        }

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
        slideIn(scramble, 300, 2);
        slideIn(navigation, 300, -2);
        slideIn(cubeLayout, 300, -2);
        slideIn(averages, 300, -3);
        slideIn(stats, 300, -3);
    }

    private void slideAllUp() {
        slideUp(add, 300, 2);
        slideUp(next, 300, 2);
        slideUp(last, 300, 2);
        slideUp(scramble, 300, 2);
        slideUp(navigation, 300, -2);
        slideUp(cubeLayout, 300, -2);
        slideUp(averages, 300, -3);
        slideUp(stats, 300, -3);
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

    private void disableImageButton(ImageButton button, int duration) {
        button.setEnabled(false);
        button.setClickable(false);
        new Handler().postDelayed(() -> {
            button.setEnabled(true);
            button.setClickable(true);
        }, duration);
    }

    public void disableNavigationButton(BottomNavigationView button) {
        for (int i = 0; i < button.getMenu().size(); i++) {
            button.getMenu().getItem(i).setEnabled(false);
        }
    }

    public void enableNavigationButton(BottomNavigationView button) {
        for (int i = 0; i < button.getMenu().size(); i++) {
            button.getMenu().getItem(i).setEnabled(true);
        }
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
    public String fixEnteredTimeLive(String time, boolean plusTwo, boolean minusTwo) {
        String realTime;

        if(time.isEmpty()) return "";

        String cleanTime = time.replace(".", "").replace(":", "");
         if(cleanTime.isEmpty() || Integer.parseInt(cleanTime) == 0) return "";

        cleanTime = cleanTime.replaceFirst("^0+", ""); // Remove leading zero

        int decimals = Integer.parseInt(cleanTime);
        if(plusTwo) decimals += 200;
        if(minusTwo) {
            if(decimals%1000 < 200 && decimals >= 10000) {
                decimals -= 4200; // if it's a minute make sure it doesn't go to 98 seconds instead of 58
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
    public String fixEnteredTimeFinal(String result) {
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

    public void createLayout(Scramble scrambler) {

        char[] faceU = scrambler.faceU1;
        char[] faceU2 = scrambler.faceU2;
        char[] faceU3 = scrambler.faceU3;
        char[] faceR = scrambler.faceR1;
        char[] faceR2 = scrambler.faceR2;
        char[] faceR3 = scrambler.faceR3;
        char[] faceF = scrambler.faceF1;
        char[] faceF2 = scrambler.faceF2;
        char[] faceF3 = scrambler.faceF3;
        //Toast.makeText(getActivity(), Arrays.toString(faceF), Toast.LENGTH_SHORT).show();
        int color;

        if(faceF == null) return;
        View stickerU1 = requireView().findViewById(R.id.U1);
        View stickerU2 = requireView().findViewById(R.id.U2);
        View stickerU3 = requireView().findViewById(R.id.U3);
        View stickerU4 = requireView().findViewById(R.id.U4);
        View[] Uface = new View[]{stickerU1, stickerU2, stickerU3, stickerU4};
        View stickerR1 = requireView().findViewById(R.id.R1);
        View stickerR2 = requireView().findViewById(R.id.R2);
        View stickerR3 = requireView().findViewById(R.id.R3);
        View stickerR4 = requireView().findViewById(R.id.R4);
        View[] Rface = new View[]{stickerR1, stickerR2, stickerR3, stickerR4};
        View stickerF1 = requireView().findViewById(R.id.F1);
        View stickerF2 = requireView().findViewById(R.id.F2);
        View stickerF3 = requireView().findViewById(R.id.F3);
        View stickerF4 = requireView().findViewById(R.id.F4);
        View[] Fface = new View[]{stickerF1, stickerF2, stickerF3, stickerF4};
        View stickerD1 = requireView().findViewById(R.id.D1);
        View stickerD2 = requireView().findViewById(R.id.D2);
        View stickerD4 = requireView().findViewById(R.id.D4);
        View stickerB1 = requireView().findViewById(R.id.B1);
        View stickerB2 = requireView().findViewById(R.id.B2);
        View stickerB4 = requireView().findViewById(R.id.B4);
        View stickerL1 = requireView().findViewById(R.id.L1);
        View stickerL2 = requireView().findViewById(R.id.L2);
        View stickerL4 = requireView().findViewById(R.id.L4);

        View[] U2face = new View[]{stickerF1, stickerL1, stickerB4, stickerR2};
        View[] U3face = new View[]{stickerF4, stickerL2, stickerB1, stickerR1};
        View[] F2face = new View[]{stickerU1, stickerR4, stickerD2, stickerL1};
        View[] F3face = new View[]{stickerU4, stickerR1, stickerD1, stickerL4};
        View[] R2face = new View[]{stickerU1, stickerB1, stickerD4, stickerF2};
        View[] R3face = new View[]{stickerU4, stickerB2, stickerD1, stickerF1};



        for(int i = 0 ; i<4 ; i++) {
            color = whichColor(faceU[i]);
            Uface[i].setBackgroundColor(color);
            color = whichColor(faceR[i]);
            Rface[i].setBackgroundColor(color);
            color = whichColor(faceF[i]);
            Fface[i].setBackgroundColor(color);
            color = whichColor(faceU2[i]);
            U2face[i].setBackgroundColor(color);
            color = whichColor(faceU3[i]);
            U3face[i].setBackgroundColor(color);
            color = whichColor(faceF2[i]);
            F2face[i].setBackgroundColor(color);
            color = whichColor(faceF3[i]);
            F3face[i].setBackgroundColor(color);
            color = whichColor(faceR2[i]);
            R2face[i].setBackgroundColor(color);
            color = whichColor(faceR3[i]);
            R3face[i].setBackgroundColor(color);

        }



    }

    public int whichColor(char colorLetter) {
        if(colorLetter == 'W') return Color.WHITE;
        if(colorLetter == 'G') return Color.GREEN;
        if(colorLetter == 'R') return Color.RED;
        if(colorLetter == 'Y') return Color.YELLOW;
        if(colorLetter == 'O') return 0xFFFF9800; //orange
        else return Color.BLUE;
    }

    public void whatAlert(String whatInspectAlert) {
        if(whatInspectAlert.equals("vibrate") || whatInspectAlert.equals("both")) {
            long[] durations = {0, 400};
            int[] amplitudes = {0, 255};
            VibrationEffect effect = VibrationEffect.createWaveform(durations, amplitudes,  -1);
            vibrator.vibrate(effect);
        }

        if(whatInspectAlert.equals("sound") || whatInspectAlert.equals("both")) {
            MediaPlayer mp = MediaPlayer.create(requireContext(), R.raw.beep);
            mp.setOnCompletionListener(MediaPlayer::release);
            mp.start();

        }
    }

    @SuppressLint("SetTextI18n")
    public boolean wasPb(String avg, DBHandler db, int howMuch) {
        if(howMuch == 1) {
            if (avg.equals(db.getBestTime())) {
                pbSingle.setText("Congratulations, This is a new PB single!");
                pbSingle.setVisibility(View.VISIBLE);
                return true;
            }
        }


        boolean mean = false;
        if(avg.equals(db.getPbAvgOfNum(mean, howMuch)) && !avg.equals("DNF")) {
            pbAvg.setVisibility(View.VISIBLE);
            return true;
        }

        return false;
    }

//    public String wasPb(String avg, DBHandler db, int howMuch) {
//        String result;
//        String msg = "Congratulations!\n You've just beaten your personal best with a time of " + avg + "!";
//
//        if(howMuch == 1){
//            result = db.getBestTime();
//        } else if (howMuch == 3) {
//            result = db.getPbAvgOfNum(true,3);
//        } else {
//            result = db.getPbAvgOfNum(false, howMuch);
//        }
//
//
//        if(result.equals("DNF")) {
//            if(!avg.equals("DNF")) {
//                pbAvg.setVisibility(View.VISIBLE);
//            }
//
//            return avg;
//        }
//
//        if(result.contains(":") && !avg.contains(":")) {
//            pbAvg.setVisibility(View.VISIBLE);
//            return avg;
//        } else if (result.contains(":") && avg.contains(":")) {
//            result = result.replace(":.", "");
//            String average = avg.replace(":.", "");
//
//            if(Integer.parseInt(result) > Integer.parseInt(average)) {
//                pbAvg.setVisibility(View.VISIBLE);
//            }
//
//        } else if (!result.contains(":") && !avg.contains(":")) {
//            float res = Float.parseFloat(result);
//            float average = Float.parseFloat(avg);
//
//            if(average < res) {
//                pbAvg.setVisibility(View.VISIBLE);
//            }
//        }
//
//
//        return avg;
//    }
}