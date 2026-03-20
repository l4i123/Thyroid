package com.example.thyroidsymptomcheck.UI.activity;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.thyroidsymptomcheck.R;
import com.example.thyroidsymptomcheck.UI.adapter.MedicineAdapter;
import com.example.thyroidsymptomcheck.data.ViewModel.MedicineViewModel;
import com.example.thyroidsymptomcheck.data.database.AppDatabase;
import com.example.thyroidsymptomcheck.data.entities.Medicine;

import java.util.List;

public class MedicineActivity extends AppCompatActivity {

    private MedicineViewModel viewModel;
    private RecyclerView recyclerView;
    private MedicineAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_medicine);

        AppDatabase db = AppDatabase.getInstance(this);
        viewModel = new MedicineViewModel(db);

        recyclerView = findViewById(R.id.recyclerMedicines);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        loadMedicines();

        Button btnAdd = findViewById(R.id.btnAddMedicine);
        btnAdd.setOnClickListener(v -> showAddDialog());
    }

    private void loadMedicines() {
        List<Medicine> meds = viewModel.getAll();
        adapter = new MedicineAdapter(meds,
                this::showEditDialog,
                this::deleteMedicine);
        recyclerView.setAdapter(adapter);
    }

    private void showAddDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_add_medicine, null);

        EditText etName = view.findViewById(R.id.etMedName);
        EditText etDesc = view.findViewById(R.id.etMedDesc);

        builder.setView(view)
                .setPositiveButton("Добави", (dialog, which) -> {
                    Medicine m = new Medicine();
                    m.medName = etName.getText().toString();
                    m.description = etDesc.getText().toString();

                    viewModel.insertMedicine(m);
                    loadMedicines();
                })
                .setNegativeButton("Отказ", null)
                .show();
    }

    private void showEditDialog(Medicine m) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_add_medicine, null);

        EditText etName = view.findViewById(R.id.etMedName);
        EditText etDesc = view.findViewById(R.id.etMedDesc);

        etName.setText(m.medName);
        etDesc.setText(m.description);

        builder.setView(view)
                .setPositiveButton("Обнови", (dialog, which) -> {
                    m.medName = etName.getText().toString();
                    m.description = etDesc.getText().toString();

                    viewModel.updateMedicine(m);
                    loadMedicines();
                })
                .setNegativeButton("Отказ", null)
                .show();
    }

    private void deleteMedicine(Medicine m) {
        viewModel.deleteMedicine(m);
        loadMedicines();
    }
}
