package com.example.mytimer;

import static android.content.Context.CLIPBOARD_SERVICE;
import static android.widget.Toast.LENGTH_SHORT;
import static androidx.core.content.ContextCompat.getSystemService;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Objects;

public class TimesListFrag extends Fragment {
    private Button shareButton;
    private EditText searchBar;
    private ArrayList timeList;
    private Button pbs;
    private TimeAdapter timeAdapter;
    RecyclerView timeRecyclerView;
    public TimesListFrag(){
        // require a empty public constructor
    }

    @SuppressLint({"MissingInflatedId", "ClickableViewAccessibility"})
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view =  inflater.inflate(R.layout.times_list_frag, container, false);
        shareButton = view.findViewById(R.id.shareButton);
        pbs = view.findViewById(R.id.pbs);
        searchBar = view.findViewById(R.id.searchBar);
        FrameLayout frameDelete = view.findViewById(R.id.frameDelete);
        DBHandler db = new DBHandler(getContext());


        timeAdapter = db.resetRecycleView(getContext(), searchBar, frameDelete);

        timeRecyclerView = view.findViewById(R.id.recyclerView);
        timeRecyclerView.setLayoutManager(new GridLayoutManager(requireContext(), 3));
        timeRecyclerView.setAdapter(timeAdapter);
        timeRecyclerView.setItemAnimator(null);

//        cpySingle.setOnClickListener(new View.OnClickListener() {
//            @SuppressLint("SetTextI18n")
//            @Override
//            public void onClick(View v) {
//                String single = db.cpySingle(false, 0);
//
//                if(single.isEmpty()) {
//                    cpySingle.setText("Do more solves");
//                    new Handler().postDelayed(() -> {
//                        cpySingle.setText("Single");
//                    }, 600);
//                    return;
//                }
//
//                ClipboardManager clipboard = (ClipboardManager) requireContext().getSystemService(Context.CLIPBOARD_SERVICE);
//                ClipData clip = ClipData.newPlainText("Copied Text", single);
//                clipboard.setPrimaryClip(clip);
//
//                cpySingle.setText("Copied");
//                new Handler().postDelayed(() -> {
//                    cpySingle.setText("Single");
//                }, 600);
//            }
//        });

        shareButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hideFrame(frameDelete);
                View solvesShare = inflater.inflate(R.layout.share_solves_dialog, null);
                AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
                builder.setView(solvesShare);
                AlertDialog dialogShare = builder.create();
                dialogShare.show();

                Objects.requireNonNull(dialogShare.getWindow()).setBackgroundDrawableResource(android.R.color.transparent);
                dialogShare.getWindow().getDecorView().clearFocus();
                RadioGroup whatToShare = dialogShare.findViewById(R.id.whatSolveToShare);
                Button cancelShare = dialogShare.findViewById(R.id.cancelShare);
                Button copy = dialogShare.findViewById(R.id.copySolves);
                Button shareSolves = dialogShare.findViewById(R.id.shareSolves);
                CheckBox shareScrambles = dialogShare.findViewById(R.id.checkBox);

                cancelShare.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        dialogShare.dismiss();
                    }
                });

                copy.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        boolean scrambles = true;
                        if(!shareScrambles.isChecked()) {
                            scrambles = false;
                        }

                        if(whatToShare.getCheckedRadioButtonId() == R.id.cpySingle) {
                            String single = db.cpySingle(false, 0, scrambles);
                            if(single.isEmpty()) {
                                copy.setText("Do more solves");
                                new Handler().postDelayed(() -> {
                                    copy.setText("COPY");
                                }, 600);
                                return;
                            }
                            ClipboardManager clipboard = (ClipboardManager) requireContext().getSystemService(Context.CLIPBOARD_SERVICE);
                            ClipData clip = ClipData.newPlainText("Copied Text", single);
                            clipboard.setPrimaryClip(clip);
                            copy.setText("COPIED");
                            new Handler().postDelayed(() -> {
                                copy.setText("COPY");
                            }, 600);
                        } else if(whatToShare.getCheckedRadioButtonId() == R.id.cpyAo5) {
                            getAverageOfNum(5, copy, true, scrambles);
                        } else if(whatToShare.getCheckedRadioButtonId() == R.id.cpyAo12) {
                            getAverageOfNum(12, copy, true, scrambles);
                        } else if (whatToShare.getCheckedRadioButtonId() == R.id.cpyAo50) {
                            getAverageOfNum(50, copy, true, scrambles);
                        } else if (whatToShare.getCheckedRadioButtonId() == R.id.cpyAo100) {
                            getAverageOfNum(100, copy, true, scrambles);
                        }
                    }
                });

                shareSolves.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        boolean scrambles = true;
                        if(!shareScrambles.isChecked()) {
                            scrambles = false;
                        }
                        String text = "";
                        if(whatToShare.getCheckedRadioButtonId() == R.id.cpySingle) {
                            text = db.cpySingle(false, 0, scrambles);
                            if(text.isEmpty()) {
                                return;
                            }
                        } else if(whatToShare.getCheckedRadioButtonId() == R.id.cpyAo5) {
                            text = getAverageOfNum(5, copy, false, scrambles);
                        } else if(whatToShare.getCheckedRadioButtonId() == R.id.cpyAo12) {
                            text = getAverageOfNum(12, copy, false, scrambles);
                        } else if (whatToShare.getCheckedRadioButtonId() == R.id.cpyAo50) {
                            text = getAverageOfNum(50, copy, false, scrambles);
                        } else if (whatToShare.getCheckedRadioButtonId() == R.id.cpyAo100) {
                            text = getAverageOfNum(100, copy, false, scrambles);
                        }

                        if(text.isEmpty()) {
                            Toast.makeText(getContext(), "Do more solves", LENGTH_SHORT).show();
                            return;
                        }

                        Intent shareIntent = new Intent(Intent.ACTION_SEND);
                        shareIntent.setType("text/plain");
                        shareIntent.putExtra(Intent.EXTRA_TEXT, text);
                        startActivity(Intent.createChooser(shareIntent, "Share Result"));
                    }
                });
            }
        });


        pbs.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hideFrame(frameDelete);
                View pbs = inflater.inflate(R.layout.pbs_dialog, null);
                AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
                builder.setView(pbs);
                AlertDialog dialogPbs = builder.create();
                dialogPbs.show();
                Objects.requireNonNull(dialogPbs.getWindow()).setBackgroundDrawableResource(android.R.color.transparent);
                dialogPbs.getWindow().getDecorView().clearFocus();
            }
        });




        return view;
    }

    private String getAverageOfNum(int num, Button button, boolean copy, boolean scrambles) {
        DBHandler db = new DBHandler(getContext());
        String average = db.cpyAverageOfNum(num, scrambles);

        if(average.isEmpty()) {
            if(copy) {
                button.setText("FAILED");
                new Handler().postDelayed(() -> {
                    button.setText("COPY");
                }, 600);
            }
            return "";
        }

        if(!copy) return average;

        ClipboardManager clipboard = (ClipboardManager) requireContext().getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("Copied Text", average);
        clipboard.setPrimaryClip(clip);

        button.setText("COPIED");
        new Handler().postDelayed(() -> {
            button.setText("COPY");
        }, 600);

        return "";
    }

    private void hideFrame(FrameLayout frameDelete) {
        if(frameDelete.getVisibility() == View.VISIBLE) {
            frameDelete.findViewById(R.id.abortDelete).performClick();
        }
    }
}
