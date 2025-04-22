package com.example.mytimer;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Objects;

public class TimeAdapter extends RecyclerView.Adapter<TimeAdapter.TimeViewHolder> {

    private List<Solve> solves;
    private Context context;
    public TimeAdapter(List<Solve> solves, Context context) {
        this.solves = solves;
        this.context = context;
    }

    public static class TimeViewHolder extends RecyclerView.ViewHolder {
        TextView textTime;
        TextView dateText;

        public TimeViewHolder(View itemView) {
            super(itemView);
            textTime = itemView.findViewById(R.id.textTime);
            dateText = itemView.findViewById(R.id.dateText);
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
        holder.textTime.setText(solves.get(position).getTime());
        holder.dateText.setText(solves.get(position).getDate());

        holder.textTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Solve curSolve = solves.get(position);
                LayoutInflater inflater = LayoutInflater.from(context);
                View dialogView = inflater.inflate(R.layout.time_list_solve, null);
                TextView popUpTime = dialogView.findViewById(R.id.currentTime);
                TextView popUpDate = dialogView.findViewById(R.id.dateSolve);
                TextView popUpScramble = dialogView.findViewById(R.id.scramblePop);
                AlertDialog.Builder builder = new AlertDialog.Builder(context);
                builder.setView(dialogView);

                AlertDialog dialog = builder.create();
                popUpTime.setText(curSolve.getTime());
                popUpDate.setText(curSolve.getDate() + " " + curSolve.getYear() + "\n" + curSolve.getHour());
                popUpScramble.setText(curSolve.getScramble());
                dialog.show();
                Objects.requireNonNull(dialog.getWindow()).setBackgroundDrawableResource(android.R.color.transparent);
                float density = context.getResources().getDisplayMetrics().density;
                int width = (int) (294 * density);  // Convert dp to px for width
                int height = (int) (165 * density); // Convert dp to px for height

                // Set the dialog size (in pixels)
                dialog.getWindow().setLayout(width, height);
                dialog.getWindow().getDecorView().clearFocus();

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
}
