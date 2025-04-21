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

    public TimeAdapter(List<String> times) {
        this.times = times;
    }

    public static class TimeViewHolder extends RecyclerView.ViewHolder {
        TextView textTime;

        public TimeViewHolder(View itemView) {
            super(itemView);
            textTime = itemView.findViewById(R.id.textTime);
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
    }

    @Override
    public int getItemCount() {
        return times.size();
    }

    // Optional: Add a method to update list
    public void addTime(String time) {
        times.add(0, time); // newest on top
        notifyItemInserted(0);
    }
}
