package com.example.thyroidsymptomcheck.UI.activity;


import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.thyroidsymptomcheck.R;
import com.example.thyroidsymptomcheck.data.ViewModel.MedicalReasoning;
import com.example.thyroidsymptomcheck.data.ViewModel.UserViewModel;
import com.example.thyroidsymptomcheck.data.database.AppDatabase;
import com.example.thyroidsymptomcheck.data.dto.LabResultFullInfo;
import com.example.thyroidsymptomcheck.data.dto.UserSymptomWithDetails;
import com.example.thyroidsymptomcheck.data.entities.User;
import com.example.thyroidsymptomcheck.data.model.ConditionScore;

import java.util.List;

public class ProfileActivity extends AppCompatActivity {

    private UserViewModel userViewModel;

    private TextView tvName, tvEmail, tvGender, tvAge, tvLastCondition, tvLastSymptoms;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        AppDatabase db = AppDatabase.getInstance(this);
        userViewModel = new UserViewModel(db);


        tvEmail = findViewById(R.id.tvEmail);
        tvGender = findViewById(R.id.tvGender);
        tvAge = findViewById(R.id.tvAge);
        tvLastCondition = findViewById(R.id.tvLastCondition);
        tvLastSymptoms = findViewById(R.id.tvLastSymptoms);

        Button btnHistory = findViewById(R.id.btnHistory);
        Button btnEdit = findViewById(R.id.btnEditProfile);

        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        int userId = prefs.getInt("logged_user_id", -1);
        String gender = prefs.getString("logged_user_gender", "female");
        int age = prefs.getInt("logged_user_age", 30);

        // ✔ Зареждаме потребителя
        User user = userViewModel.getUser(userId);

        tvEmail.setText("Имейл: " + user.email);
        tvGender.setText("Пол: " + gender);
        tvAge.setText("Възраст: " + age);

        // ✔ Последни симптоми
        List<String> dates = userViewModel.getAllSymptomDates(userId);
        if (!dates.isEmpty()) {
            List<UserSymptomWithDetails> symptoms =
                    userViewModel.getLatestSymptoms(userId);


            StringBuilder sb = new StringBuilder();
            for (UserSymptomWithDetails s : symptoms) {
                sb.append("• ").append(s.symptomName).append("\n");
            }
            tvLastSymptoms.setText(sb.toString());

            // ✔ Последен анализ
            List<LabResultFullInfo> labs =
                    userViewModel.getUserLabs(userId, gender, age);

            ConditionScore score =
                    MedicalReasoning.evaluate(symptoms, labs).get(0);

            tvLastCondition.setText(score.condition + " (оценка: " + score.score + ")");
        }

        // ✔ Бутон към историята
        btnHistory.setOnClickListener(v -> {
            startActivity(new Intent(this, HistoryActivity.class));
        });

        // ✔ Бутон за редакция (може да направим EditProfileActivity)
        btnEdit.setOnClickListener(v -> {
            // TODO: EditProfileActivity
        });
    }
}
