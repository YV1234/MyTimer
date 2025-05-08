package com.example.mytimer;

import static android.content.Context.MODE_PRIVATE;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ToggleButton;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.LifecycleObserver;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.Objects;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

@SuppressLint("UseSwitchCompatOrMaterialCode")
public class Settings extends Fragment {
    @SuppressLint("UseSwitchCompatOrMaterialCode")
    private Switch inspectionTog;
    @SuppressLint("UseSwitchCompatOrMaterialCode")
    private Switch layoutTog;
    private Switch pbAlert;
    private SeekBar sizeScram;
    private TextView sizeText;
    private View screen;
    private ToggleButton modeButton;
    private Button addOne;
    private Button minusOne;
    private Button saveWcaId;
    private EditText editWcaId;
    private ProgressBar loading;


    public Settings(){
        // require a empty public constructor
    }

    @SuppressLint({"MissingInflatedId", "ClickableViewAccessibility", "SetTextI18n"})
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view =  inflater.inflate(R.layout.settings, container, false);
        inspectionTog = view.findViewById(R.id.inspectionTog);
        layoutTog = view.findViewById(R.id.LayoutTog);
        pbAlert = view.findViewById(R.id.pbAlert);
        sizeScram = view.findViewById(R.id.sizeBar);
        loading = view.findViewById(R.id.loadingSpinner2);
        modeButton = view.findViewById(R.id.modeButton);
        sizeText = view.findViewById(R.id.titleSize);
        screen = view.findViewById(R.id.screenSettings);
        addOne = view.findViewById(R.id.addOne);
        minusOne = view.findViewById(R.id.minusOne);
        saveWcaId = view.findViewById(R.id.savewca);
        editWcaId = view.findViewById(R.id.editTextWCAId);
        DBHandler db = new DBHandler(getContext());
        Spinner spinner = view.findViewById(R.id.spinner);
        String[] options = {"Sound", "Vibrate", "Both", "None"};


        ArrayAdapter<String> adapter = new ArrayAdapter<>(getActivity(), R.layout.spinner_dropdown_item, options);
        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spinner.setAdapter(adapter);
        spinner.setDropDownVerticalOffset(80);

        SharedPreferences prefs = getActivity().getSharedPreferences("app_preferences", MODE_PRIVATE);

        sizeText.setText("Scramble Size: " + prefs.getInt("sizeScram", 26));
        sizeScram.setProgress(prefs.getInt("sizeScram", 26));

        String currentOpt = prefs.getString("inspectAlert", "None");

        for(int i = 0 ; i<options.length ; i++) {
            if(currentOpt.equals(options[i].toLowerCase())) {
                spinner.setSelection(i);
            }
        }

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

        if(!prefs.getBoolean("pbAlert", true)) {
            pbAlert.setChecked(false);
            pbAlert.setThumbTintList(ColorStateList.valueOf(Color.RED));
            pbAlert.setTrackTintList(ColorStateList.valueOf(Color.RED));
        }

        if(prefs.getBoolean("mode", true)) {
            modeButton.setChecked(true);
        }

        editWcaId.setText(prefs.getString("wcaId", ""));

        if(!editWcaId.getText().toString().isEmpty()) {
            saveWcaId.setText("EDIT WCA ID");
            editWcaId.setEnabled(false);
            editWcaId.setTypeface(null, Typeface.BOLD);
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


        pbAlert.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                @SuppressLint("CommitPrefEdits") SharedPreferences.Editor editor = prefs.edit();
                if(!isChecked) {
                    editor.putBoolean("pbAlert", false);
                    pbAlert.setThumbTintList(ColorStateList.valueOf(Color.RED));
                    pbAlert.setTrackTintList(ColorStateList.valueOf(Color.RED));
                } else {
                    editor.putBoolean("pbAlert", true);
                    pbAlert.setThumbTintList(ColorStateList.valueOf(Color.GREEN));
                    pbAlert.setTrackTintList(ColorStateList.valueOf(Color.GREEN));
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
                } else {
                    editor.putBoolean("mode", true);
                }

                editor.apply();
            }
        });


        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedItem = spinner.getItemAtPosition(position).toString();

                @SuppressLint("CommitPrefEdits") SharedPreferences.Editor editor = prefs.edit();
                editor.putString("inspectAlert", selectedItem.toLowerCase());
                editor.apply();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });


        sizeScram.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                sizeText.setText("Scramble Size: " + sizeScram.getProgress());
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {

            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                @SuppressLint("CommitPrefEdits") SharedPreferences.Editor editor = prefs.edit();
                editor.putInt("sizeScram", sizeScram.getProgress());
                editor.apply();
            }
        });


        addOne.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                @SuppressLint("CommitPrefEdits") SharedPreferences.Editor editor = prefs.edit();
                if(sizeScram.getProgress()<40) {
                    editor.putInt("sizeScram", sizeScram.getProgress()+1);
                    sizeScram.setProgress(sizeScram.getProgress()+1);
                }

                editor.apply();
            }
        });


        minusOne.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                @SuppressLint("CommitPrefEdits") SharedPreferences.Editor editor = prefs.edit();
                if(sizeScram.getProgress()>16) {
                    editor.putInt("sizeScram", sizeScram.getProgress()-1);
                    sizeScram.setProgress(sizeScram.getProgress()-1);
                }

                editor.apply();
            }
        });


        saveWcaId.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(loading.getVisibility() == View.VISIBLE) {
                    return;
                }
                editWcaId.clearFocus();
                SharedViewModel viewModel = new ViewModelProvider(requireActivity()).get(SharedViewModel.class);

                if(saveWcaId.getText().toString().contains("EDIT")) {
                    saveWcaId.setText("SAVE WCA ID");
                    editWcaId.setEnabled(true);
                    editWcaId.setTypeface(null, Typeface.NORMAL);
                    editWcaId.requestFocus();
                    InputMethodManager imm = (InputMethodManager) requireContext().getSystemService(Context.INPUT_METHOD_SERVICE);
                    imm.showSoftInput(editWcaId, InputMethodManager.SHOW_IMPLICIT);
                    return;
                }

                BottomNavigationView navigation = requireActivity().findViewById(R.id.bottomNavigationView);
                TimerFrag disableNavi = new TimerFrag();
                disableNavi.disableNavigationButton(navigation);
                SharedPreferences.Editor editor = prefs.edit();
                OkHttpClient client = new OkHttpClient();
                String id = editWcaId.getText().toString();

                InputMethodManager imm = (InputMethodManager) requireContext().getSystemService(Context.INPUT_METHOD_SERVICE);
                imm.hideSoftInputFromWindow(editWcaId.getWindowToken(), 0);

                if(id.isEmpty()) {
                    if(!prefs.getString("wcaId", "").isEmpty()) {
                        Toast.makeText(getContext(), "Removed WCA ID", Toast.LENGTH_SHORT).show();
                    }
                    viewModel.setLastWcaId(prefs.getString("wcaId", ""));
                    editor.putString("wcaId", "");
                    editor.apply();
                    disableNavi.enableNavigationButton(navigation);
                    return;
                } else {
                    loading.setVisibility(View.VISIBLE);
                }

                String url = "https://www.worldcubeassociation.org/api/v0/persons/" + id;

                Request request = new Request.Builder().url(url).build();

                client.newCall(request).enqueue(new Callback() {
                    @Override
                    public void onFailure(@NonNull Call call, @NonNull IOException e) {
                        requireActivity().runOnUiThread(() -> {
                                Toast.makeText(getContext(), "No Connection", Toast.LENGTH_SHORT).show();
                                disableNavi.enableNavigationButton(navigation);
                                loading.setVisibility(View.INVISIBLE);
                        });
                    }

                    @Override
                    public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                        BottomNavigationView navigation = requireActivity().findViewById(R.id.bottomNavigationView);
                        TimerFrag enableNavi = new TimerFrag();
                        if (response.isSuccessful()) {
                            String responseData = response.body().string();
                            requireActivity().runOnUiThread(() -> {
                                try {
                                    JSONObject json = new JSONObject(responseData);
                                    String country = json.getJSONObject("person").getJSONObject("country").getString("id");
                                    String conti = json.getJSONObject("person").getJSONObject("country").getString("continent_id");
                                    Toast.makeText(getContext(), "Added WCA ID", Toast.LENGTH_SHORT).show();
                                    viewModel.setLastWcaId(prefs.getString("wcaId", ""));
                                    editor.putString("wcaId", id.toUpperCase());
                                    editor.putString("country", country);
                                    editor.putString("conti", conti);
                                    editor.apply();
                                    saveWcaId.setText("EDIT WCA ID");
                                    editWcaId.setEnabled(false);
                                    editWcaId.setText(id.toUpperCase());
                                    editWcaId.setTypeface(null, Typeface.BOLD);
                                    enableNavi.enableNavigationButton(navigation);
                                    loading.setVisibility(View.INVISIBLE);
                                } catch (JSONException e) {
                                    Toast.makeText(getContext(), "Inactive Competitor", Toast.LENGTH_LONG).show();
                                    enableNavi.enableNavigationButton(navigation);
                                    loading.setVisibility(View.INVISIBLE);
                                }

                            });
                        } else {
                            requireActivity().runOnUiThread(() -> {
                                Toast.makeText(getContext(), "Invalid WCA ID", Toast.LENGTH_SHORT).show();
                                enableNavi.enableNavigationButton(navigation);
                                loading.setVisibility(View.INVISIBLE);
                            });

                        }

                    }
                });

            }
        });

//        resetButton.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                View dialogView = inflater.inflate(R.layout.delete_solve_dialog, null);
//                AlertDialog.Builder builder = new AlertDialog.Builder(requireActivity());
//                builder.setView(dialogView);
//
//                AlertDialog dialog = builder.create();
//                dialog.show();
//                Objects.requireNonNull(dialog.getWindow()).setBackgroundDrawableResource(android.R.color.transparent);
//
//                float density = getResources().getDisplayMetrics().density;
//                int width = (int) (294 * density);  // Convert dp to px for width
//                int height = (int) (165 * density); // Convert dp to px for height
//
//                // Set the dialog size (in pixels)
//                dialog.getWindow().setLayout(width, height);
//                dialog.getWindow().getDecorView().clearFocus();
//                TextView titleDel = dialog.findViewById(R.id.titleDel);
//                Button cancel = dialog.findViewById(R.id.cancel);
//                Button remove = dialog.findViewById(R.id.remove);
//                titleDel.setText("Reset DB?");
//                remove.setText("RESET");
//
//                cancel.setOnClickListener(new View.OnClickListener() {
//                    @Override
//                    public void onClick(View v) {
//                        dialog.dismiss();
//                    }
//                });
//
//                remove.setOnClickListener(new View.OnClickListener() {
//                    @Override
//                    public void onClick(View v) {
//                        db.resetDb();
//                        dialog.dismiss();
//                    }
//                });
//            }
//        });

        return view;
    }
}