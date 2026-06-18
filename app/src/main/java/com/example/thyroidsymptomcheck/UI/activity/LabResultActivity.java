package com.example.thyroidsymptomcheck.UI.activity;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.thyroidsymptomcheck.R;
import com.example.thyroidsymptomcheck.UI.adapter.LabResultAdapter;
import com.example.thyroidsymptomcheck.data.ViewModel.LabViewModel;
import com.example.thyroidsymptomcheck.data.dto.LabResultFullInfo;
import com.example.thyroidsymptomcheck.data.entities.LabParameter;
import com.example.thyroidsymptomcheck.data.entities.LabResult;

import java.util.ArrayList;
import java.util.List;

public class LabResultActivity extends AppCompatActivity {

    private LabViewModel labViewModel;
    private RecyclerView recyclerView;
    private LabResultAdapter adapter;
    private ProgressBar progressBar;

    private int userId;
    private String gender;
    private int age;
    private List<LabParameter> allParameters = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lab_result);

        recyclerView = findViewById(R.id.recyclerLabResults);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        progressBar = findViewById(R.id.progressBar);

        labViewModel = new ViewModelProvider(this).get(LabViewModel.class);

        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        userId = prefs.getInt("logged_user_id", -1);
        gender = prefs.getString("logged_user_gender", "female");
        age = prefs.getInt("logged_user_age", 30);

        if (userId == -1) {
            Toast.makeText(this, "Моля, влезте в профила си", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Наблюдава LiveData за параметрите
        labViewModel.getAllParameters().observe(this, params -> {
            if (params != null) this.allParameters = params;
        });

        // Наблюдава LiveData за резултатите
        labViewModel.getLabResults().observe(this, results -> {
            if (progressBar != null) progressBar.setVisibility(View.GONE);
            if (results != null) {
                adapter = new LabResultAdapter(results, this::showEditDialog, this::deleteResult);
                recyclerView.setAdapter(adapter);
            }
        });

        loadData();

        findViewById(R.id.btnAddLabResult).setOnClickListener(v -> showAddDialog());
    }

    private void loadData() {
        runOnUiThread(() -> {
            if (progressBar != null) progressBar.setVisibility(View.VISIBLE);
        });
        labViewModel.loadData(userId, gender, age);
    }

    private void showAddDialog() {
        if (allParameters.isEmpty()) {
            Toast.makeText(this, "Зареждане на параметри...", Toast.LENGTH_SHORT).show();
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_add_lab_result, null);
        Spinner spinner = view.findViewById(R.id.spinnerParameters);
        EditText etValue = view.findViewById(R.id.etLabValue);

        List<String> names = new ArrayList<>();
        for (LabParameter p : allParameters) names.add(p.name);

        ArrayAdapter<String> adapterSpinner = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, names);
        spinner.setAdapter(adapterSpinner);

        builder.setView(view)
                .setPositiveButton("Запази", (dialog, which) -> {
                    try {
                        int selectedIndex = spinner.getSelectedItemPosition();
                        LabParameter selectedParam = allParameters.get(selectedIndex);

                        LabResult result = new LabResult();
                        result.userId = userId;
                        result.paramId = selectedParam.parameterId;
                        result.value = Double.parseDouble(etValue.getText().toString());
                        if (result.value < 0) {
                            Toast.makeText(this, "Стойността не може да бъде отрицателна", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        result.date = String.valueOf(System.currentTimeMillis());

                        labViewModel.insertLabResult(result, this::loadData);
                    } catch (Exception e) {
                        Toast.makeText(this, "Невалидна стойност", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Отказ", null).show();
    }

    private void showEditDialog(LabResult result) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_add_lab_result, null);
        EditText etValue = view.findViewById(R.id.etLabValue);
        etValue.setText(String.valueOf(result.value));

        builder.setView(view)
                .setPositiveButton("Обнови", (dialog, which) -> {
                    try {
                        result.value = Double.parseDouble(etValue.getText().toString());
                        labViewModel.updateLabResult(result, this::loadData);
                    } catch (Exception e) {
                        Toast.makeText(this, "Невалидна стойност", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Отказ", null).show();
    }

    private void deleteResult(LabResult result) {
        labViewModel.deleteLabResult(result, this::loadData);
    }
}
