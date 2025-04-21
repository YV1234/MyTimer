package com.example.mytimer;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class TimeAdapter extends RecyclerView.Adapter<TimeAdapter.TimeViewHolder> {

    private List<String> times;
    private List<String> dates;

    public TimeAdapter(List<String> times, List<String> dates) {
        this.times = times;
        this.dates = dates;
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
    public void onBindViewHolder(@NonNull TimeViewHolder holder, int position) {
        holder.textTime.setText(times.get(position));
        holder.dateText.setText(dates.get(position));
    }

    @Override
    public int getItemCount() {
        return times.size();
    }

    public void addTime(String time, String date) {
        times.add(0, time); // newest on top
        dates.add(0, date);
        notifyItemInserted(0);
    }
}
