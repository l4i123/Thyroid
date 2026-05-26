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

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.thyroidsymptomcheck.R;
import com.example.thyroidsymptomcheck.data.ViewModel.UserViewModel;
import com.example.thyroidsymptomcheck.data.entities.User;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
public class RegisterActivity extends AppCompatActivity {

    private EditText etEmail, etPassword, etGender, etConfirm, etName, etAge;
    private UserViewModel userViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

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

        userViewModel.getUserByEmail(email).observe(this, existingUser -> {

            if (existingUser != null) {
                Toast.makeText(this, "Този email вече е регистриран", Toast.LENGTH_SHORT).show();
            } else {

                User user = new User();
                user.email = email;

                String salt = generateSalt();
                String hashed = hashPassword(pass, salt);

                user.password = hashed;
                user.salt = salt;
                user.age = Integer.parseInt(ageStr);
                user.gender = gender;

                userViewModel.insertUser(user, insertedId -> {

                    // 🔥 Вече НЕ качваме към Firebase
                    // 🔥 userId се пази само локално
                    user.userId = (int) insertedId;

                    runOnUiThread(() -> {
                        Toast.makeText(this, "Успешна регистрация!", Toast.LENGTH_SHORT).show();
                        finish();
                    });
                });
            }

            userViewModel.getUserByEmail(email).removeObservers(this);
        });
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

    private String generateSalt() {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);

        StringBuilder sb = new StringBuilder();
        for (byte b : salt) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
