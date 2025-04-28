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
    private Button cpyAo5;
    private Button cpyAo12;
    private Button cpyAo50;
    private Button cpyAo100;
    private Button shareButton;
    private Button cpySingle;
    private EditText searchBar;
    private ArrayList timeList;
    TimeAdapter timeAdapter;
    RecyclerView timeRecyclerView;
    public TimesListFrag(){
        // require a empty public constructor
    }

    @SuppressLint({"MissingInflatedId", "ClickableViewAccessibility"})
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view =  inflater.inflate(R.layout.times_list_frag, container, false);

        cpyAo5 = view.findViewById(R.id.cpyAo5);
        cpyAo12 = view.findViewById(R.id.cpyAo12);
        cpyAo50 = view.findViewById(R.id.cpyAo50);
        cpyAo100 = view.findViewById(R.id.cpyAo100);
        cpySingle = view.findViewById(R.id.cpySingle);
        shareButton = view.findViewById(R.id.shareButton);
        searchBar = view.findViewById(R.id.searchBar);
        DBHandler db = new DBHandler(getContext());


        timeAdapter = db.resetRecycleView(getContext(), searchBar);

        timeRecyclerView = view.findViewById(R.id.recyclerView);
        timeRecyclerView.setLayoutManager(new GridLayoutManager(requireContext(), 3));
        timeRecyclerView.setAdapter(timeAdapter);
        timeRecyclerView.setItemAnimator(null);

        cpySingle.setOnClickListener(new View.OnClickListener() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onClick(View v) {
                Drawable icon = ContextCompat.getDrawable(getContext(), R.drawable.baseline_content_copy_24);
                String single = db.cpySingle(false, 0);

                if(single.isEmpty()) {
                    cpySingle.setText("Do more solves");
                    cpySingle.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null, null, null);
                    new Handler().postDelayed(() -> {
                        cpySingle.setText("Single");
                        cpySingle.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null, icon, null);
                    }, 400);
                    return;
                }

                ClipboardManager clipboard = (ClipboardManager) requireContext().getSystemService(Context.CLIPBOARD_SERVICE);
                ClipData clip = ClipData.newPlainText("Copied Text", single);
                clipboard.setPrimaryClip(clip);

                cpySingle.setText("Copied");
                cpySingle.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null, null, null);
                new Handler().postDelayed(() -> {
                    cpySingle.setText("Single");
                    cpySingle.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null, icon, null);
                }, 400);
            }
        });

        shareButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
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

                    }
                });

//                ClipboardManager clipboard = (ClipboardManager) requireContext().getSystemService(Context.CLIPBOARD_SERVICE);
//
//                if (clipboard.hasPrimaryClip() && clipboard.getPrimaryClip().getItemCount() > 0) {
//                    ClipData.Item item = clipboard.getPrimaryClip().getItemAt(0);
//                    String copiedText = String.valueOf(item.getText());
//
//                    if (copiedText != null) {
//                        Intent shareIntent = new Intent(Intent.ACTION_SEND);
//                        shareIntent.setType("text/plain");
//                        shareIntent.putExtra(Intent.EXTRA_TEXT, copiedText.toString());
//                        startActivity(Intent.createChooser(shareIntent, "Share Result"));
//                    }
//                }
            }
        });




        return view;
    }

    private String getAverageOfNum(int num, Button button, boolean copy) {
        DBHandler db = new DBHandler(getContext());
        Drawable icon = ContextCompat.getDrawable(getContext(), R.drawable.baseline_content_copy_24);
        String average = db.cpyAverageOfNum(num);

        if(average.isEmpty()) {
            button.setText("Do more solves");
            button.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null, null, null);
            new Handler().postDelayed(() -> {
                button.setText("Ao" + num);
                button.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null, icon, null);
            }, 400);
            return "";
        }

        if(copy) return average;

        ClipboardManager clipboard = (ClipboardManager) requireContext().getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("Copied Text", average);
        clipboard.setPrimaryClip(clip);

        button.setText("Copied");
        button.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null, null, null);
        new Handler().postDelayed(() -> {
            button.setText("Ao" + num);
            button.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null, icon, null);
        }, 400);

        return "";
    }
}
