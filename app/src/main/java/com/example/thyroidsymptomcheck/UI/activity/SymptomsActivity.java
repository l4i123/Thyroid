package com.example.thyroidsymptomcheck.UI.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.icu.text.SimpleDateFormat;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.thyroidsymptomcheck.R;
import com.example.thyroidsymptomcheck.data.ViewModel.SymptomViewModel;
import com.example.thyroidsymptomcheck.data.ViewModel.UserViewModel;
import com.example.thyroidsymptomcheck.data.database.AppDatabase;
import com.example.thyroidsymptomcheck.data.entities.Symptom;
import com.example.thyroidsymptomcheck.data.entities.UserSymptom;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

public class SymptomsActivity extends AppCompatActivity {

    private SymptomViewModel symptomViewModel;
    private UserViewModel userViewModel;

    private List<Symptom> allSymptoms;
    private int userId;

    private LinearLayout symptomContainer;
    private Button btnSaveSymptoms;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_symptoms);

        symptomContainer = findViewById(R.id.symptomContainer);
        btnSaveSymptoms = findViewById(R.id.btnSaveSymptoms);

        // Инициализация на базата и ViewModel-ите
        AppDatabase db = AppDatabase.getInstance(this);
        symptomViewModel = new SymptomViewModel(db);
        userViewModel = new UserViewModel(db);

        // Взимаме userId
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        userId = prefs.getInt("logged_user_id", -1);

        // Зареждаме симптомите от базата
        allSymptoms = symptomViewModel.getAllSymptoms();

        loadSymptoms();

        btnSaveSymptoms.setOnClickListener(v -> saveSelectedSymptoms());

    }

    private void loadSymptoms() {
        for (Symptom s : allSymptoms) {
            CheckBox cb = new CheckBox(this);
            cb.setText(s.symptomName);
            cb.setTextSize(18);
            cb.setTag(s.symptomId); // пазим ID-то
            symptomContainer.addView(cb);
        }
    }

    private void saveSelectedSymptoms() {

        String now = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                .format(new java.util.Date());


        for (int i = 0; i < symptomContainer.getChildCount(); i++) {
            CheckBox cb = (CheckBox) symptomContainer.getChildAt(i);

            if (cb.isChecked()) {

                int symptomId = (int) cb.getTag();

                // Проверка дали вече е записан
                if (userViewModel.exists(userId, symptomId, now) == 0) {

                    UserSymptom us = new UserSymptom();
                    us.userSymptomId = 0;
                    us.userId = userId;
                    us.symptomId = symptomId;
                    us.date = now;

                    userViewModel.insertUserSymptom(us);
                }
            }
        }

        Toast.makeText(this, "Симптомите са записани!", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(this, RecommendationActivity.class);
        startActivity(intent);

    }

}
