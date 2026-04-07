package com.example.thyroidsymptomcheck.UI.activity;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.thyroidsymptomcheck.R;
import com.example.thyroidsymptomcheck.UI.adapter.MedicineAdapter;
import com.example.thyroidsymptomcheck.data.ViewModel.MedicineViewModel;
import com.example.thyroidsymptomcheck.data.entities.Medicine;

import java.util.ArrayList;

public class MedicineActivity extends AppCompatActivity {

    private MedicineViewModel viewModel;
    private RecyclerView recyclerView;
    private MedicineAdapter adapter;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_medicine);

        progressBar = findViewById(R.id.progressBar);
        recyclerView = findViewById(R.id.recyclerMedicines);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        viewModel = new ViewModelProvider(this).get(MedicineViewModel.class);

        adapter = new MedicineAdapter(new ArrayList<>(), this::showEditDialog, this::deleteMedicine);
        recyclerView.setAdapter(adapter);

        if (progressBar != null) progressBar.setVisibility(View.VISIBLE);

        // Наблюдаваме LiveData - списъкът ще се обнови сам след запис/редакция
        viewModel.getAllMedicines().observe(this, meds -> {
            if (progressBar != null) progressBar.setVisibility(View.GONE);
            if (meds != null) {
                adapter.setMeds(meds);
            }
        });

        findViewById(R.id.btnAddMedicine).setOnClickListener(v -> showAddDialog());
    }

    private void showAddDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_add_medicine, null);
        EditText etName = view.findViewById(R.id.etMedName);
        EditText etDesc = view.findViewById(R.id.etMedDesc);

        builder.setView(view)
                .setPositiveButton("Добави", (dialog, which) -> {
                    String name = etName.getText().toString().trim();
                    String desc = etDesc.getText().toString().trim();
                    if (!name.isEmpty()) {
                        Medicine m = new Medicine();
                        m.medName = name;
                        m.description = desc;
                        viewModel.insertMedicine(m);
                    } else {
                        Toast.makeText(this, "Името е задължително", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Отказ", null).show();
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
                    m.medName = etName.getText().toString().trim();
                    m.description = etDesc.getText().toString().trim();
                    viewModel.updateMedicine(m);
                })
                .setNegativeButton("Отказ", null).show();
    }

    private void deleteMedicine(Medicine m) {
        viewModel.deleteMedicine(m);
    }
}
