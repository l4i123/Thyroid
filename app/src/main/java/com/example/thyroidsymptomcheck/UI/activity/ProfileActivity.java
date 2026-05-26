package com.example.thyroidsymptomcheck.UI.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.thyroidsymptomcheck.R;
import com.example.thyroidsymptomcheck.UI.adapter.LabStatsAdapter;
import com.example.thyroidsymptomcheck.data.ViewModel.MedicalReasoning;
import com.example.thyroidsymptomcheck.data.ViewModel.UserViewModel;
import com.example.thyroidsymptomcheck.data.dto.LabResultFullInfo;
import com.example.thyroidsymptomcheck.data.dto.UserSymptomWithDetails;
import com.example.thyroidsymptomcheck.data.entities.LabParameter;
import com.example.thyroidsymptomcheck.data.entities.LabResult;
import com.example.thyroidsymptomcheck.data.entities.User;
import com.example.thyroidsymptomcheck.data.model.ConditionScore;

// MPAndroidChart imports
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;


import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

public class ProfileActivity extends AppCompatActivity {

    private UserViewModel userViewModel;
    private TextView tvName, tvEmail, tvGender, tvAge, tvLastCondition, tvLastSymptoms;
    private ProgressBar progressBar;
    private Spinner spinnerStatsParam;
    private RecyclerView rvLabStats;
    private LabStatsAdapter labStatsAdapter;
    private LineChart chartLabResults;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);

        tvName = findViewById(R.id.tvName);
        tvEmail = findViewById(R.id.tvEmail);
        tvGender = findViewById(R.id.tvGender);
        tvAge = findViewById(R.id.tvAge);
        tvLastCondition = findViewById(R.id.tvLastCondition);
        tvLastSymptoms = findViewById(R.id.tvLastSymptoms);
        progressBar = findViewById(R.id.progressBar);
        spinnerStatsParam = findViewById(R.id.spinnerStatsParam);
        chartLabResults = findViewById(R.id.chartLabResults);

        // Инициализация на RecyclerView за хоризонтална статистика
        rvLabStats = findViewById(R.id.rvLabStats);
        rvLabStats.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        labStatsAdapter = new LabStatsAdapter(new ArrayList<>());
        rvLabStats.setAdapter(labStatsAdapter);

        Button btnHistory = findViewById(R.id.btnHistory);
        Button btnEdit = findViewById(R.id.btnEditProfile);

        loadProfileData();

        btnHistory.setOnClickListener(v -> startActivity(new Intent(this, HistoryActivity.class)));
        btnEdit.setOnClickListener(v ->
                Toast.makeText(this, "Функцията за редакция ще бъде добавена скоро", Toast.LENGTH_SHORT).show()
        );
    }

    private void loadProfileData() {
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        int userId = prefs.getInt("logged_user_id", -1);
        String gender = prefs.getString("logged_user_gender", "female");
        int age = prefs.getInt("logged_user_age", 30);

        if (userId == -1) {
            Toast.makeText(this, "Грешка: Не сте влезли в профила си", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);

        Executors.newSingleThreadExecutor().execute(() -> {

            User user = userViewModel.getUser(userId);
            List<String> dates = userViewModel.getAllSymptomDates(userId);

            final List<UserSymptomWithDetails> symptoms;
            final ConditionScore score;

            if (!dates.isEmpty()) {
                symptoms = userViewModel.getLatestSymptoms(userId);
                List<LabResultFullInfo> labs = userViewModel.getUserLabs(userId, gender, age);
                List<ConditionScore> scores = MedicalReasoning.evaluate(symptoms, labs);
                score = (scores != null && !scores.isEmpty()) ? scores.get(0) : null;
            } else {
                symptoms = null;
                score = null;
            }

            runOnUiThread(() -> {
                progressBar.setVisibility(View.GONE);

                if (user != null) {
                    tvEmail.setText("Имейл: " + user.email);
                    tvGender.setText("Пол: " + (user.gender != null ? user.gender : gender));
                    tvAge.setText("Възраст: " + (user.age > 0 ? user.age : age));
                }

                if (symptoms != null && !symptoms.isEmpty()) {
                    StringBuilder sb = new StringBuilder();
                    for (UserSymptomWithDetails s : symptoms) {
                        sb.append("• ").append(s.symptomName).append("\n");
                    }
                    tvLastSymptoms.setText(sb.toString());
                } else {
                    tvLastSymptoms.setText("Няма записани симптоми.");
                }

                if (score != null) {
                    tvLastCondition.setText(score.condition + " (оценка: " + score.score + ")");
                } else {
                    tvLastCondition.setText("Няма достатъчно данни за анализ.");
                }

                // Зареждане на параметрите (ASYNC)
                Executors.newSingleThreadExecutor().execute(() -> {
                    List<LabParameter> params = userViewModel.getAllParams();

                    runOnUiThread(() -> {
                        List<String> names = new ArrayList<>();
                        for (LabParameter p : params) {
                            names.add(p.name + " (" + p.unit + ")");
                        }

                        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                                ProfileActivity.this,
                                android.R.layout.simple_spinner_dropdown_item,
                                names
                        );

                        spinnerStatsParam.setAdapter(adapter);

                        spinnerStatsParam.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                            @Override
                            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                                LabParameter selected = params.get(position);
                                loadStats(selected.parameterId, selected.unit);
                                loadChart(selected.parameterId);
                            }

                            @Override
                            public void onNothingSelected(AdapterView<?> parent) {}
                        });
                    });
                });


            });
        });
    }


    private void loadStats(int paramId, String unit) {
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        int userId = prefs.getInt("logged_user_id", -1);

        Executors.newSingleThreadExecutor().execute(() -> {
            List<LabResult> results = userViewModel.getStats(userId, paramId);

            runOnUiThread(() -> {
                labStatsAdapter.updateData(results, unit);
                if (results.isEmpty()) {
                    Toast.makeText(this, "Няма данни за този параметър.", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void loadChart(int paramId) {
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        int userId = prefs.getInt("logged_user_id", -1);

        Executors.newSingleThreadExecutor().execute(() -> {
            List<LabResult> results = userViewModel.getStats(userId, paramId);

            runOnUiThread(() -> {
                if (results.isEmpty()) {
                    chartLabResults.clear();
                    return;
                }

                List<Entry> entries = new ArrayList<>();
                List<String> labels = new ArrayList<>();

                for (int i = 0; i < results.size(); i++) {
                    LabResult r = results.get(i);
                    entries.add(new Entry(i, (float) r.value));
                    labels.add(r.date);
                }

                LineDataSet dataSet = new LineDataSet(entries, "Стойности");
                dataSet.setColor(Color.BLUE);
                dataSet.setCircleColor(Color.RED);
                dataSet.setLineWidth(2f);
                dataSet.setCircleRadius(4f);
                dataSet.setValueTextSize(10f);
                dataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);

                LineData lineData = new LineData(dataSet);
                chartLabResults.setData(lineData);

                XAxis xAxis = chartLabResults.getXAxis();
                xAxis.setGranularity(1f);
                xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
                xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);

                chartLabResults.getDescription().setEnabled(false);
                chartLabResults.invalidate();
            });
        });
    }
}
