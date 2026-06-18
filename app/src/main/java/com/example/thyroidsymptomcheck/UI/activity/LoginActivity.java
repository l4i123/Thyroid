
package com.example.thyroidsymptomcheck.UI.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.thyroidsymptomcheck.R;
import com.example.thyroidsymptomcheck.data.ViewModel.UserViewModel;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin, btnGoToRegister;
    private UserViewModel userViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnGoToRegister = findViewById(R.id.btnGoToRegister);

        btnLogin.setOnClickListener(v -> doLogin());
        btnGoToRegister.setOnClickListener(v -> goToRegister());
    }

    private void doLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Моля, попълни email и парола", Toast.LENGTH_SHORT).show();
            return;
        }

        // Използваме синхронна проверка в фонова нишка
        userViewModel.getUserByEmailSync(email, user -> {
            runOnUiThread(() -> {
                if (user == null) {
                    Toast.makeText(this, "Няма регистриран потребител с този email", Toast.LENGTH_SHORT).show();
                } else {
                    String hashedInput = hashPassword(password, user.salt);
                    if (hashedInput != null && hashedInput.equals(user.password)) {
                        // Записваме всички нужни данни в SharedPreferences за ProfileActivity
                        saveUserData(user.userId, user.gender, user.age);
                        goToHome();
                    } else {
                        Toast.makeText(this, "Грешна парола", Toast.LENGTH_SHORT).show();
                    }
                }
            });
        });
    }

    private void saveUserData(int userId, String gender, int age) {
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        prefs.edit()
                .putInt("logged_user_id", userId)
                .putString("logged_user_gender", gender != null ? gender : "female")
                .putInt("logged_user_age", age)
                .apply();
    }

    private void goToHome() {
        Intent intent = new Intent(this, HomeActivity.class);
        startActivity(intent);
        finish();
    }

    private void goToRegister() {
        Intent intent = new Intent(this, RegisterActivity.class);
        startActivity(intent);
    }

    private String hashPassword(String password, String salt) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            String text = password + salt;
            byte[] hash = digest.digest(text.getBytes(StandardCharsets.UTF_8));

            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            return null;
        }
    }
}