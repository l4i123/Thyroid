package com.example.thyroidsymptomcheck.UI.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.thyroidsymptomcheck.R;
import com.example.thyroidsymptomcheck.data.ViewModel.UserViewModel;

public class HomeActivity extends AppCompatActivity {

    private UserViewModel userViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Правилна инициализация чрез ViewModelProvider
        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);

        int userId = getLoggedUserId();

        if (userId == -1) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        // Бутони и навигация
        setupButtons();

        // Ако искаш да покажеш името на потребителя (по избор):
        // За целта ще използваме getUserByEmail или ще добавим LiveData за ID
        // Засега само оправяме грешката с нишките
    }

    private void setupButtons() {
        Button btnSymptoms = findViewById(R.id.btnSymptoms);
        btnSymptoms.setOnClickListener(v -> {
            startActivity(new Intent(HomeActivity.this, SymptomsActivity.class));
        });

        Button btnLabResult = findViewById(R.id.btnLabResults);
        btnLabResult.setOnClickListener(v -> {
            startActivity(new Intent(HomeActivity.this, LabResultActivity.class));
        });

        Button btnMedicine = findViewById(R.id.btnMedicines);
        btnMedicine.setOnClickListener(v -> {
            startActivity(new Intent(HomeActivity.this, MedicineActivity.class));
        });

        Button btnRecommendations = findViewById(R.id.btnRecommendations);
        btnRecommendations.setOnClickListener(v -> {
            startActivity(new Intent(this, RecommendationActivity.class));
        });

        Button btnProfile = findViewById(R.id.btnProfile);
        btnProfile.setOnClickListener(v -> {
            startActivity(new Intent(this, ProfileActivity.class));
        });
        Button btnReminders = findViewById(R.id.btnReminders); // Трябва да го добавиш в XML-а
        btnReminders.setOnClickListener(v -> {
            startActivity(new Intent(this, UserMedicationActivity.class));
        });
    }

    private int getLoggedUserId() {
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        return prefs.getInt("logged_user_id", -1);
    }
}