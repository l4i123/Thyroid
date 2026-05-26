package com.example.thyroidsymptomcheck.UI.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.SwitchCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.thyroidsymptomcheck.R;
import com.example.thyroidsymptomcheck.data.dto.UserMedWithDetails;

import java.util.List;

public class UserMedAdapter extends RecyclerView.Adapter<UserMedAdapter.ViewHolder> {

    private List<UserMedWithDetails> medicines;
    private final OnEditListener editListener;
    private final OnDeleteListener deleteListener;
    private final OnToggleListener toggleListener;

    public interface OnEditListener { void onEdit(UserMedWithDetails m); }
    public interface OnDeleteListener { void onDelete(UserMedWithDetails m); }
    public interface OnToggleListener { void onToggle(UserMedWithDetails m, boolean isChecked); }

    public UserMedAdapter(List<UserMedWithDetails> meds,
                          OnEditListener editListener,
                          OnDeleteListener deleteListener,
                          OnToggleListener toggleListener) {
        this.medicines = meds;
        this.editListener = editListener;
        this.deleteListener = deleteListener;
        this.toggleListener = toggleListener;
    }

    public void setMeds(List<UserMedWithDetails> newMeds) {
        this.medicines = newMeds;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_user_med, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        UserMedWithDetails m = medicines.get(position);

        holder.tvName.setText(m.medName);
        holder.tvDose.setText("Доза: " + m.dose);
        holder.tvTime.setText(m.reminderTime != null ? m.reminderTime : "--:--");

        holder.switchReminder.setOnCheckedChangeListener(null);
        holder.switchReminder.setChecked(m.isReminderEnabled);
        
        holder.switchReminder.setOnCheckedChangeListener((buttonView, isChecked) -> 
            toggleListener.onToggle(m, isChecked)
        );

        holder.btnEdit.setOnClickListener(v -> editListener.onEdit(m));
        holder.btnDelete.setOnClickListener(v -> deleteListener.onDelete(m));
    }

    @Override
    public int getItemCount() {
        return medicines != null ? medicines.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvDose, tvTime;
        View btnEdit, btnDelete;
        SwitchCompat switchReminder;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvUserMedName);
            tvDose = itemView.findViewById(R.id.tvUserMedDose);
            tvTime = itemView.findViewById(R.id.tvReminderTime);
            btnEdit = itemView.findViewById(R.id.btnEditUserMed);
            btnDelete = itemView.findViewById(R.id.btnDeleteUserMed);
            switchReminder = itemView.findViewById(R.id.switchReminder);
        }
    }
}
