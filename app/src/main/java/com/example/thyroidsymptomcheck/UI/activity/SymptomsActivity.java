package com.example.thyroidsymptomcheck.UI.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.icu.text.SimpleDateFormat;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.thyroidsymptomcheck.R;
import com.example.thyroidsymptomcheck.data.ViewModel.SymptomViewModel;
import com.example.thyroidsymptomcheck.data.ViewModel.UserViewModel;
import com.example.thyroidsymptomcheck.data.entities.Symptom;
import com.example.thyroidsymptomcheck.data.entities.UserSymptom;

import java.util.Date;
import java.util.List;
import java.util.Locale;

public class SymptomsActivity extends AppCompatActivity {

    private SymptomViewModel symptomViewModel;
    private UserViewModel userViewModel;

    private int userId;
    private LinearLayout symptomContainer;
    private Button btnSaveSymptoms;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_symptoms);

        // Взимаме userId веднага
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        userId = prefs.getInt("logged_user_id", -1);

        if (userId == -1) {
            Toast.makeText(this, "Грешка: няма логнат потребител!", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        symptomContainer = findViewById(R.id.symptomContainer);
        btnSaveSymptoms = findViewById(R.id.btnSaveSymptoms);

        // Инициализация на ViewModel-ите
        symptomViewModel = new ViewModelProvider(this).get(SymptomViewModel.class);
        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);

        // Наблюдаваме симптомите асинхронно
        symptomViewModel.getAllSymptoms().observe(this, symptoms -> {
            if (symptoms != null) {
                displaySymptoms(symptoms);
            }
        });

        btnSaveSymptoms.setOnClickListener(v -> saveSelectedSymptoms());
    }

    private void displaySymptoms(List<Symptom> symptoms) {
        symptomContainer.removeAllViews(); // Изчистваме старите, ако има такива
        for (Symptom s : symptoms) {
            CheckBox cb = new CheckBox(this);
            cb.setText(s.symptomName);
            cb.setTextSize(18);
            cb.setTag(s.symptomId); // Пазим ID-то на симптома
            symptomContainer.addView(cb);
        }
    }

    private void saveSelectedSymptoms() {
        String now = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                .format(new Date());

        boolean atLeastOneSelected = false;

        for (int i = 0; i < symptomContainer.getChildCount(); i++) {
            CheckBox cb = (CheckBox) symptomContainer.getChildAt(i);

            if (cb.isChecked()) {
                atLeastOneSelected = true;
                int symptomId = (int) cb.getTag();

                // Създаваме обекта за запис
                UserSymptom us = new UserSymptom();
                us.userId = userId;
                us.symptomId = symptomId;
                us.date = now;

                // Записваме (UserViewModel вече работи асинхронно след нашата поправка)
                userViewModel.insertUserSymptom(us);
            }
        }

        if (atLeastOneSelected) {
            Toast.makeText(this, "Симптомите са записани!", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, RecommendationActivity.class);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Моля, изберете поне един симптом", Toast.LENGTH_SHORT).show();
        }
    }
}