package com.example.mytimer;

import static android.content.Context.MODE_PRIVATE;
import static android.widget.Toast.LENGTH_SHORT;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Objects;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class TimesListFrag extends Fragment {
    private Button shareButton;
    private EditText searchBar;
    private ArrayList timeList;
    private Button pbs;
    private TimeAdapter timeAdapter;
    private RecyclerView timeRecyclerView;
    private ProgressBar loading;
    private Spinner spinner;
    private ImageButton more;
    private View screen;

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
        spinner = view.findViewById(R.id.session);
        more = view.findViewById(R.id.moreO);
        DBHandler db = new DBHandler(getContext());
        SharedPreferences prefs = getActivity().getSharedPreferences("app_preferences", MODE_PRIVATE);
        loading = view.findViewById(R.id.loadingSpinner);

        ArrayList<String> items = new ArrayList<>();
        String sessions = prefs.getString("sessions", "Normal|");
        String curSession = "";

        for(int i = 0 ; i < sessions.length() ; i++) {
            if(sessions.charAt(i) == '|') {
                items.add(curSession);
                curSession = "";
                continue;
            }
            curSession += sessions.charAt(i);
        }

        items.add("Add Session");
        ArrayAdapter<String> adapter = new ArrayAdapter<>(getActivity(), R.layout.spinner_session, items);
        adapter.setDropDownViewResource(R.layout.spinner_session);
        spinner.setAdapter(adapter);
        timeAdapter = db.resetRecycleView(getContext(), searchBar, frameDelete, more, items);
        screen = view.findViewById(R.id.screenListTimes);
        timeRecyclerView = view.findViewById(R.id.recyclerView);
        timeRecyclerView.setLayoutManager(new GridLayoutManager(requireContext(), 3));
        timeRecyclerView.setAdapter(timeAdapter);
        timeRecyclerView.setItemAnimator(null);

        String currentOpt = prefs.getString("session", "Normal");

        for(int i = 0 ; i<items.size() ; i++) {
            if(currentOpt.equals(items.get(i))) {
                spinner.setSelection(i);
            }
        }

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


        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                SharedPreferences prefs = getContext().getSharedPreferences("app_preferences", MODE_PRIVATE);
                SharedPreferences.Editor editor = prefs.edit();
                String selectedItem = parent.getItemAtPosition(position).toString();

                if(selectedItem.equals("Add Session")) {
                    String currentOpt = prefs.getString("session", "Normal");

                    for(int i = 0 ; i<items.size() ; i++) {
                        if(currentOpt.equals(items.get(i))) {
                            spinner.setSelection(i);
//                            searchBar.setText(searchBar.getText());
                        }
                    }

                    View sessionDia = inflater.inflate(R.layout.session_dia, null);
                    AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
                    builder.setView(sessionDia);
                    AlertDialog dialogSession = builder.create();
                    dialogSession.show();
                    Objects.requireNonNull(dialogSession.getWindow()).setBackgroundDrawableResource(android.R.color.transparent);
                    dialogSession.getWindow().getDecorView().clearFocus();

                    Button confirm = dialogSession.findViewById(R.id.doneSession);
                    Button cancel = dialogSession.findViewById(R.id.cancelSession);
                    EditText bar = dialogSession.findViewById(R.id.sessionEdit);



                    cancel.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            dialogSession.dismiss();
                        }
                    });


                    confirm.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            if(bar.getText().toString().contains("|") || items.contains(bar.getText().toString())) {
                                return;
                            }
                            items.remove(items.size()-1);
                            items.add(bar.getText().toString());
                            items.add("Add Session");
                            String sessions = prefs.getString("sessions", "Normal|");
                            sessions += bar.getText().toString() + "|";
                            SharedPreferences.Editor editor = prefs.edit();
                            editor.putString("session", bar.getText().toString());
                            editor.putString("sessions", sessions);
                            editor.apply();
                            spinner.setSelection(items.size()-2);
                            dialogSession.dismiss();
                        }
                    });

                    return;
                }
                editor.putString("session", selectedItem);
                editor.apply();

                timeAdapter = db.resetRecycleView(getContext(), searchBar, frameDelete, more, items);
                timeRecyclerView.setAdapter(timeAdapter);
                timeRecyclerView.setItemAnimator(null);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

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
            @SuppressLint("SetTextI18n")
            @Override
            public void onClick(View v) {
                if(loading.getVisibility() == View.VISIBLE) {
                    return;
                }

                BottomNavigationView navigation = requireActivity().findViewById(R.id.bottomNavigationView);
                TimerFrag disableNavi = new TimerFrag();
                SharedViewModel viewModel = new ViewModelProvider(requireActivity()).get(SharedViewModel.class);
                hideFrame(frameDelete);
                View pbs = inflater.inflate(R.layout.pbs_dialog, null);
                String id;
                TextView idTitle = pbs.findViewById(R.id.usernameTitle);
                TextView prsText = pbs.findViewById(R.id.prsText);
                TextView pbsText = pbs.findViewById(R.id.pbsText);
                TextView recordsText = pbs.findViewById(R.id.recordsText);
                AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
                builder.setView(pbs);
                AlertDialog dialogPbs = builder.create();
                //dialogPbs.show();
                Objects.requireNonNull(dialogPbs.getWindow()).setBackgroundDrawableResource(android.R.color.transparent);
                dialogPbs.getWindow().getDecorView().clearFocus();

                pbsText.setText("• Single: " + db.getBestTime() +
                        "\n• Average of 5: " + db.getPbAvgOfNum(false,5) +
                        "\n• Mean of 3: " + db.getPbAvgOfNum(true,3) +
                        "\n• Average of 12: " + db.getPbAvgOfNum(false, 12) +
                        "\n• Average of 50: " + db.getPbAvgOfNum(false,50) +
                        "\n• Average of 100: " + db.getPbAvgOfNum(false,100));
                if(viewModel.getCurrentPrs().getValue() == null || !viewModel.getLastWcaId().getValue().equals(prefs.getString("wcaId", ""))) {
                    disableNavi.disableNavigationButton(navigation);
                    loading.setVisibility(View.VISIBLE);
                    setRecords(prefs, "222", recordsText, prsText, dialogPbs);
                    viewModel.setLastWcaId(prefs.getString("wcaId", ""));
                } else {
                    recordsText.setText(viewModel.getCurrentRecords().getValue());
                    prsText.setText(viewModel.getCurrentPrs().getValue());
                    dialogPbs.show();
                }


                id = prefs.getString("wcaId", "");
                if(id.isEmpty()) {
                    idTitle.setText("Guest");
                } else {
                    idTitle.setText(prefs.getString("wcaId", ""));
                }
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

    public void setPrs(SharedPreferences prefs, String event, TextView prsText, AlertDialog dialogPbs) {
        OkHttpClient client = new OkHttpClient();
        String[] prs = new String[]{"N/A", "N/A"};
        String id = prefs.getString("wcaId", "");
        SharedPreferences.Editor editor = prefs.edit();
        String url = "https://www.worldcubeassociation.org/api/v0/persons/" + id;
        Request request = new Request.Builder().url(url).build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(getContext(), "Couldn't retrieve records", Toast.LENGTH_SHORT).show();
                    dialogPbs.show();

                    BottomNavigationView navigation = requireActivity().findViewById(R.id.bottomNavigationView);
                    TimerFrag enableNavi = new TimerFrag();
                    enableNavi.enableNavigationButton(navigation);
                    loading.setVisibility(View.INVISIBLE);
                });
            }

            @SuppressLint("SetTextI18n")
            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                if (response.isSuccessful()) {
                    String responseData = response.body().string();

                    requireActivity().runOnUiThread(() -> {
                        try {
                            JSONObject json = new JSONObject(responseData);
                            JSONObject personalRecords = json.getJSONObject("personal_records");

                            if (personalRecords.has(event)) {
                                JSONObject eventPRs = personalRecords.getJSONObject(event);
                                int single = eventPRs.getJSONObject("single").getInt("best");
                                int average = -1;
                                if(eventPRs.has("average")) {
                                    average = eventPRs.getJSONObject("average").getInt("best");
                                }

                                double singleSec = single / 100.00;
                                double averageSec = 0;
                                if(average != -1) {
                                    averageSec = average/100.00;
                                }

                                String averagePr = String.valueOf(averageSec);
                                if(averageSec == 0) {
                                    averagePr = "N/A";
                                }

                                prs[0] = String.valueOf(singleSec);
                                prs[1] = averagePr;

                                for(int i = 0 ; i < 2 ; i++) {
                                    if(prs[i].charAt(prs[i].length()-2) == '.') {
                                        prs[i] += "0";
                                    }
                                }
                             }
                    } catch (JSONException e) {
                        }

                        SharedViewModel viewModel = new ViewModelProvider(requireActivity()).get(SharedViewModel.class);
                        String text = "• Single: " + prs[0] + "\n\n• Average of 5: " + prs[1];
                        prsText.setText(text);
                        viewModel.setCurrentPrs(text);
                        dialogPbs.show();

                        BottomNavigationView navigation = requireActivity().findViewById(R.id.bottomNavigationView);
                        TimerFrag enableNavi = new TimerFrag();
                        enableNavi.enableNavigationButton(navigation);
                        loading.setVisibility(View.INVISIBLE);

                    });
                }
            }
        });
    }

    public void setRecords(SharedPreferences prefs, String event, TextView recordsText, TextView prsText, AlertDialog dialogPbs) {
        OkHttpClient client = new OkHttpClient();
        SharedPreferences.Editor editor = prefs.edit();
        String url = "https://www.worldcubeassociation.org/api/v0/records";
        Request request = new Request.Builder().url(url).build();
        double[] records = new double[6];
        String[] sRecords = new String[6];

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(getContext(), "Couldn't retrieve records", Toast.LENGTH_SHORT).show();
                    dialogPbs.show();

                    BottomNavigationView navigation = requireActivity().findViewById(R.id.bottomNavigationView);
                    TimerFrag enableNavi = new TimerFrag();
                    enableNavi.enableNavigationButton(navigation);
                    loading.setVisibility(View.INVISIBLE);
                });
            }

            @SuppressLint("SetTextI18n")
            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                if (response.isSuccessful()) {
                    String responseData = response.body().string();

                    requireActivity().runOnUiThread(() -> {
                        try {
                            JSONObject json = new JSONObject(responseData);
                            JSONObject wrs = json.getJSONObject("world_records");
                            JSONObject eventWrs = wrs.getJSONObject(event);
                            int wrSingle = eventWrs.getInt("single");
                            records[0] = wrSingle/100.00;
                            int wrAverage = eventWrs.getInt("average");
                            records[1] = wrAverage/100.00;

                            JSONObject crs = json.getJSONObject("continental_records");
                            JSONObject eventCrs = crs.getJSONObject(prefs.getString("conti", "Europe")).getJSONObject(event);
                            int crSingle = eventCrs.getInt("single");
                            records[2] = crSingle/100.00;
                            int crAverage = -1;
                            if(eventCrs.has("average")) {
                                crAverage = eventCrs.getInt("average");
                                records[3] = crAverage/100.00;
                            }

                            JSONObject nrs = json.getJSONObject("national_records");
                            JSONObject eventNrs = nrs.getJSONObject(prefs.getString("country", "Israel")).getJSONObject(event);
                            int nrSingle = -1;
                            int nrAverage = -1;
                            if(eventNrs.has("single")) {
                                nrSingle = eventNrs.getInt("single");
                                records[4] = nrSingle/100.00;
                                if(eventNrs.has("average")) {
                                    nrAverage = eventNrs.getInt("average");
                                    records[5] = nrAverage/100.00;
                                }
                            }

                            for(int i = 0 ; i < 6 ; i++) {
                                sRecords[i] = "N/A";
                                if (records[i] != 0) sRecords[i] = String.valueOf(records[i]);

                                if(sRecords[i].charAt(sRecords[i].length()-2) == '.') {
                                    sRecords[i] += "0";
                                }
                            }

                            SharedViewModel viewModel = new ViewModelProvider(requireActivity()).get(SharedViewModel.class);
                            String text = "• WR Single: " + sRecords[0] +
                                    "\n\n• CR Single: " + sRecords[2] +
                                    "\n\n• NR Single: " + sRecords[4] +
                                    "\n\n\n• WR Ao5: " + sRecords[1] +
                                    "\n\n• CR Ao5: " + sRecords[3] +
                                    "\n\n• NR Ao5: " + sRecords[5];
                            recordsText.setText(text);
                            viewModel.setCurrentRecords(text);
                            setPrs(prefs, "222", prsText, dialogPbs);

                        } catch (JSONException e) {
                            setPrs(prefs, "222", prsText, dialogPbs);
                        }
                    });
                }
            }
        });
    }


    public void setSele(int pos) {
        Spinner session = getView().findViewById(R.id.session);
        if (session != null) {
            session.setSelection(pos);
        }
    }

}
