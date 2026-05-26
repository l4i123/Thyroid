package com.example.thyroidsymptomcheck.UI.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.thyroidsymptomcheck.R;
import com.example.thyroidsymptomcheck.data.entities.LabResult;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class LabStatsAdapter extends RecyclerView.Adapter<LabStatsAdapter.ViewHolder> {

    private List<LabResult> results;
    private String unit = "";

    public LabStatsAdapter(List<LabResult> results) {
        this.results = results;
    }

    public void updateData(List<LabResult> newResults, String unit) {
        this.results = newResults;
        this.unit = unit;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_lab_stat, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        LabResult result = results.get(position);
        
        // Форматиране на датата от Timestamp към yyyy-MM-dd
        String displayDate = result.date;
        try {
            long timestamp = Long.parseLong(result.date);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            displayDate = sdf.format(new Date(timestamp));
        } catch (NumberFormatException e) {
            // Ако датата вече е във формат yyyy-MM-dd (от стара версия или seed), оставяме я така
        }
        
        holder.tvDate.setText(displayDate);
        holder.tvValue.setText(String.valueOf(result.value));
        holder.tvUnit.setText(unit);
    }

    @Override
    public int getItemCount() {
        return results != null ? results.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvDate, tvValue, tvUnit;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDate = itemView.findViewById(R.id.tvStatDate);
            tvValue = itemView.findViewById(R.id.tvStatValue);
            tvUnit = itemView.findViewById(R.id.tvStatUnit);
        }
    }
}
