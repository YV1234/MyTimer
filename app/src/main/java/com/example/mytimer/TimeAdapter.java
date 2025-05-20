package com.example.mytimer;

import static android.content.Context.MODE_PRIVATE;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.media.ImageReader;
import android.os.Build;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.ContextThemeWrapper;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Adapter;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.ViewModelProvider;
import androidx.lifecycle.ViewModelStoreOwner;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Timer;
import java.util.zip.Inflater;

public class TimeAdapter extends RecyclerView.Adapter<TimeAdapter.TimeViewHolder> {
    private List<Solve> solves;
    private List<Solve> backupSolves;
    private List<Solve> selectedSolves = new ArrayList<>();
    private Context context;
    private EditText searchBar;
    private ImageButton moreO;
    private FrameLayout frameDelete;
    private ImageButton abortDelete;
    private TextView howMany;
    private ImageButton deleteAll;
    public TimeAdapter(List<Solve> solves, Context context, EditText searchBar, FrameLayout frameDelete
    , ImageButton moreO, ArrayList<String> items) {
        this.solves = solves;
        this.context = context;
        this.searchBar = searchBar;
        this.backupSolves = new ArrayList<>(solves);
        this.frameDelete = frameDelete;
        this.moreO = moreO;

        abortDelete = frameDelete.findViewById(R.id.abortDelete);
        deleteAll = frameDelete.findViewById(R.id.deleteAll);
        howMany = frameDelete.findViewById(R.id.howMany);


        abortDelete.setOnClickListener(new View.OnClickListener() {
            @SuppressLint({"NotifyDataSetChanged", "SetTextI18n"})
            @Override
            public void onClick(View v) {
                selectedSolves.clear();
                howMany.setText("0 solves selected");
                frameDelete.setVisibility(View.GONE);
                notifyDataSetChanged();
            }
        });

        deleteAll.setOnClickListener(new View.OnClickListener() {
            @SuppressLint({"NotifyDataSetChanged", "SetTextI18n"})
            @Override
            public void onClick(View v) {
                DBHandler db = new DBHandler(context);

                for(int i = 0 ; i < selectedSolves.size() ; i++) {
                    db.deleteSolve(selectedSolves.get(i).getId(), context);
                    howMany.setText((selectedSolves.size()-i) + " solves selected");
                    solves.remove(selectedSolves.get(i));
                    backupSolves.remove(selectedSolves.get(i));
                }
                abortDelete.performClick();
                notifyDataSetChanged();
            }
        });

        searchBar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @SuppressLint("NotifyDataSetChanged")
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                solves.clear();
                for (Solve solve : backupSolves) {
                    if (solve.getComment().contains(s.toString()) || solve.getTime().contains(s.toString())) {
                        solves.add(solve);
                    }
                }

                if(s.toString().isEmpty()) {
                    solves.clear();
                    solves.addAll(backupSolves);
                }
                notifyDataSetChanged();
            }
            @SuppressLint("NotifyDataSetChanged")
            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        moreO.setOnClickListener(new View.OnClickListener() {
            @SuppressLint("NewApi")
            @Override
            public void onClick(View v) {
                PopupMenu popup = new PopupMenu(context, moreO);
                popup.getMenuInflater().inflate(R.menu.popup_more, popup.getMenu());


                popup.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
                    @SuppressLint({"SetTextI18n", "NotifyDataSetChanged"})
                    @Override
                    public boolean onMenuItemClick(MenuItem item) {
                        if(item.getItemId() == R.id.removeSItem) {
                            LayoutInflater inflater = LayoutInflater.from(context);
                            View timesList = inflater.inflate(R.layout.times_list_frag, null);
                            View sessionDia = inflater.inflate(R.layout.session_dia, null);
                            AlertDialog.Builder builder = new AlertDialog.Builder(context);
                            builder.setView(sessionDia);
                            AlertDialog dialogSession = builder.create();
                            dialogSession.show();
                            int size = items.size();
                            Objects.requireNonNull(dialogSession.getWindow()).setBackgroundDrawableResource(android.R.color.transparent);
                            dialogSession.getWindow().getDecorView().clearFocus();
                            Spinner session = timesList.findViewById(R.id.session);
                            Button confirm = dialogSession.findViewById(R.id.doneSession);
                            Button cancel = dialogSession.findViewById(R.id.cancelSession);
                            EditText bar = dialogSession.findViewById(R.id.sessionEdit);
                            TextView title = dialogSession.findViewById(R.id.sessionTitle);
                            title.setText("Remove Session");

                            cancel.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    dialogSession.dismiss();
                                }
                            });


                            confirm.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    SharedPreferences prefs = context.getSharedPreferences("app_preferences", MODE_PRIVATE);
                                    if(items.contains(bar.getText().toString()) &&
                                    !bar.getText().toString().equals("Normal") && !bar.getText().toString().equals("Add Session")) {
                                        dialogSession.dismiss();
                                        items.remove(bar.getText().toString());

                                        SharedPreferences.Editor editor = prefs.edit();
                                        String sessions = prefs.getString("sessions", "Normal|");
                                        sessions = sessions.replace(bar.getText().toString() + "|", "");
                                        DBHandler db = new DBHandler(context);
                                        db.resetDb(new String[]{bar.getText().toString()});
                                        editor.putString("sessions", sessions);
                                        editor.putString("session", "Normal");
                                        editor.apply();
                                    }
                                }
                            });

                            dialogSession.setOnDismissListener(dialog -> {
                                if (size != items.size()) {
                                    FragmentManager fm = ((AppCompatActivity) context).getSupportFragmentManager();
                                    TimesListFrag fragment = (TimesListFrag) fm.findFragmentById(R.id.fragmentContainer); // use your actual container ID

                                    if (fragment != null && fragment.getView() != null) {
                                        fragment.setSele(0);
                                    }
                                }
                            });

                        } else {
                            if(solves.size() == 0) return false;

                            selectedSolves.clear();
                            selectedSolves.addAll(solves);
                            backupSolves.addAll(solves);
                            notifyDataSetChanged();
                            frameDelete.setVisibility(View.VISIBLE);
                            if(selectedSolves.size() != 1) {
                                howMany.setText(selectedSolves.size() + " solves selected");
                            } else {
                                howMany.setText("1 solve selected");
                            }

                        }

                        return false;
                    }
                });

                popup.setForceShowIcon(true);
                popup.show();
            }
        });
    }

    public static class TimeViewHolder extends RecyclerView.ViewHolder {
        TextView textTime;
        TextView dateText;
        ImageView plusImage;
        ImageView commentImage;
        FrameLayout itemLay;

        public TimeViewHolder(View itemView) {
            super(itemView);
            textTime = itemView.findViewById(R.id.textTime);
            dateText = itemView.findViewById(R.id.dateText);
            plusImage = itemView.findViewById(R.id.plus2item);
            commentImage = itemView.findViewById(R.id.commentIcon);
            itemLay = itemView.findViewById(R.id.itemFrame);
        }
    }

    @NonNull
    @Override
    public TimeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_time, parent, false);
        return new TimeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TimeViewHolder holder, @SuppressLint("RecyclerView") int position) {
        holder.textTime.setSelected(false);
        holder.textTime.setText(solves.get(position).getTime());
        holder.dateText.setText(solves.get(position).getDate());
        FrameLayout itemLayout = holder.itemLay;
        int isDnf = solves.get(position).getDnf();
        int isPlus = solves.get(position).getPlus();
        final boolean[] longClicked = {false};
//        boolean show = solves.get(position).getShow();
//
//        if(!show) {
//            holder.itemView.setVisibility(View.GONE);
//        } else {
//            holder.itemView.setVisibility(View.VISIBLE);
//        }
        if(isPlus == 1) {
            holder.plusImage.setVisibility(View.VISIBLE);
        } else {
            holder.plusImage.setVisibility(View.INVISIBLE);
        }

        if(isDnf == 1) {
            holder.textTime.setText("DNF");
        }

        if(solves.get(position).getComment().isEmpty()) {
            holder.commentImage.setVisibility(View.INVISIBLE);
        } else {
            holder.commentImage.setVisibility(View.VISIBLE);
        }

        if (selectedSolves.contains(solves.get(position))) {
            holder.itemLay.setBackground(ContextCompat.getDrawable(context, R.drawable.border_for_times_long_click));
            holder.textTime.setSelected(true);
            holder.textTime.setLongClickable(false);
            solves.get(position).setUnselect(true);

        } else {
            holder.itemLay.setBackground(ContextCompat.getDrawable(context, R.drawable.border_for_times));
            holder.textTime.setSelected(false);
            holder.textTime.setLongClickable(true);
            solves.get(position).setUnselect(false);
        }


        holder.textTime.setOnLongClickListener(new View.OnLongClickListener() {
            @SuppressLint("SetTextI18n")
            @Override
            public boolean onLongClick(View v) {
                if(!selectedSolves.isEmpty()) return true;
                frameDelete.setVisibility(View.VISIBLE);
                selectedSolves.add(solves.get(position));
                howMany.setText(selectedSolves.size() + " solve selected");
                itemLayout.setBackground(ContextCompat.getDrawable(context, R.drawable.border_for_times_long_click));
                holder.textTime.setSelected(true);
                longClicked[0] = true;
                return false;
            }
        });

        holder.textTime.setOnClickListener(new View.OnClickListener() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onClick(View v) {
                if(!selectedSolves.isEmpty() && !selectedSolves.contains(solves.get(position))) {
                    selectedSolves.add(solves.get(position));
                    itemLayout.setBackground(ContextCompat.getDrawable(context, R.drawable.border_for_times_long_click));
                    holder.textTime.setSelected(true);
                    holder.textTime.setLongClickable(false);
                    howMany.setText(selectedSolves.size() + " solves selected");
                    return;
                }

                if(!holder.textTime.isLongClickable() || solves.get(position).getUnselect()) {
                    itemLayout.setBackground(ContextCompat.getDrawable(context, R.drawable.border_for_times));
                    holder.textTime.setLongClickable(true);
                    holder.textTime.setSelected(false);
                    solves.get(position).setUnselect(false);
                    selectedSolves.remove(solves.get(position));
                    if(selectedSolves.size() == 1) {
                        howMany.setText(selectedSolves.size() + " solve selected");
                    } else {
                        howMany.setText(selectedSolves.size() + " solves selected");
                    }

                    if(selectedSolves.isEmpty()) {
                        frameDelete.setVisibility(View.GONE);
                    }
                    return;
                } else if(longClicked[0]) {
                    longClicked[0] = false;
                    holder.textTime.setLongClickable(false);
                    return;
                }
                SharedViewModel viewModel = new ViewModelProvider((ViewModelStoreOwner) context).get(SharedViewModel.class);
                TimerFrag timeFix = new TimerFrag();
                Solve curSolve = solves.get(position);
                DBHandler db = new DBHandler(context);
                LayoutInflater inflater = LayoutInflater.from(context);
                View dialogView = inflater.inflate(R.layout.time_list_solve, null);
                TextView popUpTime = dialogView.findViewById(R.id.currentTime);
                TextView popUpDate = dialogView.findViewById(R.id.dateSolve);
                TextView dnfing = dialogView.findViewById(R.id.dnfIcon);
                ImageView plusing = dialogView.findViewById(R.id.timePlusIcon);
                ImageButton penalty = dialogView.findViewById(R.id.flag);
                ImageButton comment = dialogView.findViewById(R.id.comment);
                ImageButton more = dialogView.findViewById(R.id.more);
                GridLayout cubeLayout = dialogView.findViewById(R.id.cubeLayoutList);
                TextView popUpScramble = dialogView.findViewById(R.id.scramblePop);
                Scramble scrambler = new Scramble();
                AlertDialog.Builder builder = new AlertDialog.Builder(context);
                builder.setView(dialogView);
                AlertDialog dialog = builder.create();
                scrambler.generate(curSolve.getScramble());
                popUpTime.setText(curSolve.getTime());
                popUpDate.setText(curSolve.getDate() + " " + curSolve.getYear() + "\n" + curSolve.getHour());
                popUpScramble.setText(curSolve.getScramble());
                if(isDnf == 0) {
                    dnfing.setVisibility(View.INVISIBLE);
                }

                if(isPlus == 0) {
                    plusing.setVisibility(View.INVISIBLE);
                }

                dialog.show();
                Objects.requireNonNull(dialog.getWindow()).setBackgroundDrawableResource(android.R.color.transparent);
                float density = context.getResources().getDisplayMetrics().density;
                int width = (int) (320 * density);  // Convert dp to px for width
//                int height = (int) (165 * density); // Convert dp to px for height

                // Set the dialog size (in pixels)
                dialog.getWindow().setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
                dialog.getWindow().getDecorView().clearFocus();

                popUpScramble.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        createLayout(scrambler, dialogView);
                        if(cubeLayout.getVisibility() == View.GONE) {
                            cubeLayout.setVisibility(View.VISIBLE);
                        } else {
                            cubeLayout.setVisibility(View.GONE);
                        }
                    }
                });

                penalty.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        View penaltyView = inflater.inflate(R.layout.penalty_dia, null);
                        AlertDialog.Builder builderPenalty = new AlertDialog.Builder(context);
                        builderPenalty.setView(penaltyView);
                        AlertDialog dialogPenalty = builderPenalty.create();
                        dialogPenalty.show();

                        Objects.requireNonNull(dialogPenalty.getWindow()).setBackgroundDrawableResource(android.R.color.transparent);
                        dialogPenalty.getWindow().getDecorView().clearFocus();
                        RadioGroup choiceGroup = dialogPenalty.findViewById(R.id.choiceGroup);
                        RadioButton dnfSolve = dialogPenalty.findViewById(R.id.dnfChoice);
                        RadioButton plusSolve = dialogPenalty.findViewById(R.id.plusChoice);
                        RadioButton noPenalty = dialogPenalty.findViewById(R.id.noPenalty);
                        Button cancel = dialogPenalty.findViewById(R.id.cancelPenalty);

                        if(curSolve.getPlus() == 1) {
                            plusSolve.toggle();
                        } else if (curSolve.getDnf() == 1) {
                            dnfSolve.toggle();
                        } else {
                            noPenalty.toggle();
                        }

                        cancel.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                dialogPenalty.dismiss();
                            }
                        });

                        choiceGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
                            @Override
                            public void onCheckedChanged(RadioGroup group, int checkedId) {
                                dialog.dismiss();
                                dialogPenalty.dismiss();
                                if(checkedId == R.id.noPenalty) {
                                    if(curSolve.getDnf() == 1) {
                                        curSolve.setDnf(0);
                                    } else if(curSolve.getPlus() == 1) {
                                        curSolve.setPlus(0);
                                        curSolve.setTime(timeFix.fixEnteredTimeLive(curSolve.getTime(), false, true));
                                        curSolve.setTime(timeFix.fixEnteredTimeFinal(curSolve.getTime()));
                                    }
                                } else if(checkedId == R.id.dnfChoice) {
                                    if(curSolve.getPlus() == 1) {
                                        curSolve.setPlus(0);
                                        curSolve.setTime(timeFix.fixEnteredTimeLive(curSolve.getTime(), false, true));
                                        curSolve.setTime(timeFix.fixEnteredTimeFinal(curSolve.getTime()));
                                    }

                                    curSolve.setDnf(1);
                                } else {
                                    if(curSolve.getDnf() == 1) {
                                        curSolve.setDnf(0);
                                    }
                                    curSolve.setPlus(1);
                                    curSolve.setTime(timeFix.fixEnteredTimeLive(curSolve.getTime(), true, false));
                                    curSolve.setTime(timeFix.fixEnteredTimeFinal(curSolve.getTime()));
                                }

                                db.updateSolveTime(curSolve.getPlus(), curSolve.getDnf(), curSolve.getTime(), curSolve.getId());
                                if(curSolve.getId() == db.getLastId()) {
                                    if(curSolve.getDnf() == 1) {
                                        viewModel.setLastTime("DNF");
                                    } else if(curSolve.getPlus() == 1) {
                                        viewModel.setLastTime(curSolve.getTime() + "+");
                                    } else {
                                        viewModel.setLastTime(curSolve.getTime());
                                    }
                                }
                                notifyItemChanged(position);
                            }
                        });
                    }
                });

                comment.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        View commentView = inflater.inflate(R.layout.comment_dia, null);
                        AlertDialog.Builder builderComment = new AlertDialog.Builder(context);
                        builderComment.setView(commentView);
                        AlertDialog dialogComment = builderComment.create();
                        dialogComment.show();

                        Objects.requireNonNull(dialogComment.getWindow()).setBackgroundDrawableResource(android.R.color.transparent);
                        dialogComment.getWindow().getDecorView().clearFocus();

                        Button done = dialogComment.findViewById(R.id.doneComment);
                        Button cancelComment = dialogComment.findViewById(R.id.cancelComment);
                        EditText commentEdit = dialogComment.findViewById(R.id.commentEdit);
                        commentEdit.setText(curSolve.getComment());
                        commentEdit.requestFocus();
                        cancelComment.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                dialogComment.dismiss();
                            }
                        });

                        done.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                String newComment = String.valueOf(commentEdit.getText());
                                curSolve.setComment(newComment);
                                db.updateComment(newComment, curSolve.getId());
                                notifyItemChanged(position);
                                dialog.dismiss();
                                dialogComment.dismiss();
                            }
                        });
                    }
                });

                more.setOnClickListener(new View.OnClickListener() {
                    @SuppressLint("NewApi")
                    @Override
                    public void onClick(View v) {
                        PopupMenu popup = new PopupMenu(context, more);
                        popup.getMenuInflater().inflate(R.menu.popup_menu, popup.getMenu());


                        popup.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
                            @Override
                            public boolean onMenuItemClick(MenuItem item) {
                                if(item.getItemId() == R.id.item1) {
                                    String single = db.cpySingle(true, curSolve.getId(), true);
                                    Intent shareIntent = new Intent(Intent.ACTION_SEND);
                                    shareIntent.setType("text/plain");
                                    shareIntent.putExtra(Intent.EXTRA_TEXT, single);
                                    context.startActivity(Intent.createChooser(shareIntent, "Share Result"));
                                    return true;
                                } else if(item.getItemId() == R.id.item2) {
                                    dialog.dismiss();
                                    backupSolves.remove(curSolve);
                                    solves.remove(position);
                                    notifyItemRemoved(position);
                                    db.deleteSolve(curSolve.getId(), context);
                                    return true;
                                }

                                return false;
                            }
                        });


                        popup.setForceShowIcon(true);
                        popup.show();
                    }
                });
            }
        });
    }

    @Override
    public int getItemCount() {
        return solves.size();
    }

    public void addTime(Solve solve) {
        solves.add(0, solve); // newest on top
        notifyItemInserted(0);
    }

    public void createLayout(Scramble scrambler, View itemView) {

        char[] faceU = scrambler.faceU1;
        char[] faceU2 = scrambler.faceU2;
        char[] faceU3 = scrambler.faceU3;
        char[] faceR = scrambler.faceR1;
        char[] faceR2 = scrambler.faceR2;
        char[] faceR3 = scrambler.faceR3;
        char[] faceF = scrambler.faceF1;
        char[] faceF2 = scrambler.faceF2;
        char[] faceF3 = scrambler.faceF3;

        if (faceF == null) return;

        View stickerU1 = itemView.findViewById(R.id.U1);
        View stickerU2 = itemView.findViewById(R.id.U2);
        View stickerU3 = itemView.findViewById(R.id.U3);
        View stickerU4 = itemView.findViewById(R.id.U4);
        View[] Uface = new View[]{stickerU1, stickerU2, stickerU3, stickerU4};
        View stickerR1 = itemView.findViewById(R.id.R1);
        View stickerR2 = itemView.findViewById(R.id.R2);
        View stickerR3 = itemView.findViewById(R.id.R3);
        View stickerR4 = itemView.findViewById(R.id.R4);
        View[] Rface = new View[]{stickerR1, stickerR2, stickerR3, stickerR4};
        View stickerF1 = itemView.findViewById(R.id.F1);
        View stickerF2 = itemView.findViewById(R.id.F2);
        View stickerF3 = itemView.findViewById(R.id.F3);
        View stickerF4 = itemView.findViewById(R.id.F4);
        View[] Fface = new View[]{stickerF1, stickerF2, stickerF3, stickerF4};
        View stickerD1 = itemView.findViewById(R.id.D1);
        View stickerD2 = itemView.findViewById(R.id.D2);
        View stickerD4 = itemView.findViewById(R.id.D4);
        View stickerB1 = itemView.findViewById(R.id.B1);
        View stickerB2 = itemView.findViewById(R.id.B2);
        View stickerB4 = itemView.findViewById(R.id.B4);
        View stickerL1 = itemView.findViewById(R.id.L1);
        View stickerL2 = itemView.findViewById(R.id.L2);
        View stickerL4 = itemView.findViewById(R.id.L4);

        View[] U2face = new View[]{stickerF1, stickerL1, stickerB4, stickerR2};
        View[] U3face = new View[]{stickerF4, stickerL2, stickerB1, stickerR1};
        View[] F2face = new View[]{stickerU1, stickerR4, stickerD2, stickerL1};
        View[] F3face = new View[]{stickerU4, stickerR1, stickerD1, stickerL4};
        View[] R2face = new View[]{stickerU1, stickerB1, stickerD4, stickerF2};
        View[] R3face = new View[]{stickerU4, stickerB2, stickerD1, stickerF1};

        Context context = itemView.getContext();

        for (int i = 0; i < 4; i++) {
            Uface[i].setBackground(whichColorDrawable(context, faceU[i]));
            Rface[i].setBackground(whichColorDrawable(context, faceR[i]));
            Fface[i].setBackground(whichColorDrawable(context, faceF[i]));
            U2face[i].setBackground(whichColorDrawable(context, faceU2[i]));
            U3face[i].setBackground(whichColorDrawable(context, faceU3[i]));
            F2face[i].setBackground(whichColorDrawable(context, faceF2[i]));
            F3face[i].setBackground(whichColorDrawable(context, faceF3[i]));
            R2face[i].setBackground(whichColorDrawable(context, faceR2[i]));
            R3face[i].setBackground(whichColorDrawable(context, faceR3[i]));
        }
    }


    public Drawable whichColorDrawable(Context context, char colorLetter) {
        switch (colorLetter) {
            case 'W':
                return ContextCompat.getDrawable(context, R.drawable.border_sticker_white);
            case 'G':
                return ContextCompat.getDrawable(context, R.drawable.border_sticker_green);
            case 'R':
                return ContextCompat.getDrawable(context, R.drawable.border_sticker_red);
            case 'Y':
                return ContextCompat.getDrawable(context, R.drawable.border_sticker_yellow);
            case 'O':
                return ContextCompat.getDrawable(context, R.drawable.border_sticker_orange);
            default:
                return ContextCompat.getDrawable(context, R.drawable.border_sticker_blue);
        }
    }

    public void refreshBackup() {
        backupSolves.clear();
        backupSolves.addAll(solves);
    }
}
