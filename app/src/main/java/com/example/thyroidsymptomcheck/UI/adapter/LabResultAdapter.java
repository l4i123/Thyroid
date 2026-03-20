package com.example.thyroidsymptomcheck.UI.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.thyroidsymptomcheck.R;
import com.example.thyroidsymptomcheck.data.dto.LabResultFullInfo;
import com.example.thyroidsymptomcheck.data.entities.LabResult;
import com.example.thyroidsymptomcheck.data.entities.User;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class LabResultAdapter extends RecyclerView.Adapter<LabResultAdapter.ViewHolder> {

    private final List<LabResultFullInfo> results;
    private final OnEditListener editListener;
    private final OnDeleteListener deleteListener;

    public interface OnEditListener {
        void onEdit(LabResult result);
    }

    public interface OnDeleteListener {
        void onDelete(LabResult result);
    }

    public LabResultAdapter(List<LabResultFullInfo> results,
                            OnEditListener editListener,
                            OnDeleteListener deleteListener) {
        this.results = results;
        this.editListener = editListener;
        this.deleteListener = deleteListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_lab_result, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        User user;
        LabResultFullInfo item = results.get(position);

        holder.tvParamName.setText(item.name);

        // Форматиране на стойността
        holder.tvValue.setText("Стойност: " + item.value + " " + item.unit);

        // Оцветяване според нормата
        if (item.value < item.min || item.value > item.max) {
            holder.tvValue.setTextColor(Color.RED);
        } else {
            holder.tvValue.setTextColor(Color.parseColor("#008000")); // зелено
        }

        // Референтни стойности
        holder.tvReference.setText("Референтни: " + item.min + " - " + item.max);

        // Форматиране на датата
        long timestamp = Long.parseLong(item.date);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String formattedDate = sdf.format(new Date(timestamp));
        holder.tvDate.setText("Дата: " + formattedDate);

        // 🔥 Търсим предишен резултат за същия параметър
        Double previousValue = null;
        for (int i = position + 1; i < results.size(); i++) {
            LabResultFullInfo older = results.get(i);
            if (older.parameterId == item.parameterId) {
                previousValue = older.value;
                break;
            }
        }

        // 🔥 Показваме стрелка
        if (previousValue == null) {
            holder.tvTrend.setText("–");
            holder.tvTrend.setTextColor(Color.GRAY);
        } else if (item.value > previousValue) {
            holder.tvTrend.setText("↑");
            holder.tvTrend.setTextColor(Color.parseColor("#008000")); // зелено
        } else if (item.value < previousValue) {
            holder.tvTrend.setText("↓");
            holder.tvTrend.setTextColor(Color.RED);
        } else {
            holder.tvTrend.setText("=");
            holder.tvTrend.setTextColor(Color.GRAY);
        }

        // Подготовка на LabResult за редакция/изтриване
        LabResult result = new LabResult();
        result.labId = item.labId;
        result.paramId = item.parameterId;
        result.value = item.value;
        result.date = item.date;
        result.userId = item.userId;   // ← ДОБАВЕНО


        holder.btnEdit.setOnClickListener(v -> editListener.onEdit(result));
        holder.btnDelete.setOnClickListener(v -> deleteListener.onDelete(result));
    }

    @Override
    public int getItemCount() {
        return results.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvParamName, tvValue, tvReference, tvDate, tvTrend;
        Button btnEdit, btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            tvParamName = itemView.findViewById(R.id.tvParamName);
            tvValue = itemView.findViewById(R.id.tvValue);
            tvReference = itemView.findViewById(R.id.tvReference);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvTrend = itemView.findViewById(R.id.tvTrend);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
