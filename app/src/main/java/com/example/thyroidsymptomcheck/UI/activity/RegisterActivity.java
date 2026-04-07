package com.example.thyroidsymptomcheck.UI.activity;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.thyroidsymptomcheck.R;
import com.example.thyroidsymptomcheck.data.database.AppDatabase;
import com.example.thyroidsymptomcheck.data.entities.User;



import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.thyroidsymptomcheck.R;
import com.example.thyroidsymptomcheck.data.ViewModel.UserViewModel;
import com.example.thyroidsymptomcheck.data.entities.User;

public class RegisterActivity extends AppCompatActivity {

    private EditText etEmail, etPassword, etGender, etConfirm, etName, etAge;
    private UserViewModel userViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Инициализация чрез ViewModelProvider
        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etGender = findViewById(R.id.etGender);
        etConfirm = findViewById(R.id.etConfirmPassword);
        etName = findViewById(R.id.etName);
        etAge = findViewById(R.id.etAge);

        findViewById(R.id.btnRegister).setOnClickListener(v -> register());
    }

    private void register() {
        String email = etEmail.getText().toString().trim();
        String pass = etPassword.getText().toString().trim();
        String confirm = etConfirm.getText().toString().trim();
        String name = etName.getText().toString().trim();
        String ageStr = etAge.getText().toString().trim();
        String gender = etGender.getText().toString().trim();

        if (email.isEmpty() || pass.isEmpty() || name.isEmpty() || ageStr.isEmpty()) {
            Toast.makeText(this, "Моля, попълнете всички полета", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!pass.equals(confirm)) {
            Toast.makeText(this, "Паролите не съвпадат", Toast.LENGTH_SHORT).show();
            return;
        }

        // Асинхронна проверка дали имейлът вече съществува
        userViewModel.getUserByEmail(email).observe(this, existingUser -> {
            if (existingUser != null) {
                Toast.makeText(this, "Този email вече е регистриран", Toast.LENGTH_SHORT).show();
            } else {
                // Създаваме новия потребител само ако не съществува такъв
                User user = new User();
                user.email = email;
                user.password = pass;

                user.age = Integer.parseInt(ageStr);
                user.gender = gender;

                // Записваме асинхронно
                userViewModel.insertUser(user, () -> {
                    // Този код се изпълнява след успешния запис
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Успешна регистрация!", Toast.LENGTH_SHORT).show();
                        finish();
                    });
                });
            }

            // Важно: Преставаме да наблюдаваме след първия резултат,
            // за да не се задейства отново при самия запис.
            userViewModel.getUserByEmail(email).removeObservers(this);
        });
    }
}
