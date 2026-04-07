package com.example.thyroidsymptomcheck.UI.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.thyroidsymptomcheck.R;
import com.example.thyroidsymptomcheck.data.entities.Medicine;

import java.util.List;

public class MedicineAdapter extends RecyclerView.Adapter<MedicineAdapter.ViewHolder> {

    private List<Medicine> medicines;
    private final OnEditListener editListener;
    private final OnDeleteListener deleteListener;

    public interface OnEditListener { void onEdit(Medicine m); }
    public interface OnDeleteListener { void onDelete(Medicine m); }

    public MedicineAdapter(List<Medicine> medicines,
                           OnEditListener editListener,
                           OnDeleteListener deleteListener) {
        this.medicines = medicines;
        this.editListener = editListener;
        this.deleteListener = deleteListener;
    }

    public void setMeds(List<Medicine> newMeds) {
        this.medicines = newMeds;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_medicine, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Medicine m = medicines.get(position);

        holder.tvMedName.setText(m.medName);
        holder.tvMedDesc.setText(m.description);

        holder.btnEdit.setOnClickListener(v -> editListener.onEdit(m));
        holder.btnDelete.setOnClickListener(v -> deleteListener.onDelete(m));
    }

    @Override
    public int getItemCount() {
        return medicines != null ? medicines.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvMedName, tvMedDesc;
        Button btnEdit, btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            tvMedName = itemView.findViewById(R.id.tvMedName);
            tvMedDesc = itemView.findViewById(R.id.tvMedDesc);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
