package com.example.thyroidsymptomcheck.UI.activity;

import android.Manifest;
import android.app.AlarmManager;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.AutoCompleteTextView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.thyroidsymptomcheck.R;
import com.example.thyroidsymptomcheck.UI.adapter.UserMedAdapter;
import com.example.thyroidsymptomcheck.data.ViewModel.MedicineViewModel;
import com.example.thyroidsymptomcheck.data.ViewModel.UserViewModel;
import com.example.thyroidsymptomcheck.data.dto.UserMedWithDetails;
import com.example.thyroidsymptomcheck.data.entities.Medicine;
import com.example.thyroidsymptomcheck.data.entities.UserMed;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.concurrent.Executors;

public class UserMedicationActivity extends AppCompatActivity {

    private UserViewModel userViewModel;
    private MedicineViewModel medicineViewModel;
    private UserMedAdapter adapter;
    private int userId;
    private String selectedTime = null;
    private List<Medicine> allAvailableMedicines = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_medication);

        checkPermissions();

        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        userId = prefs.getInt("logged_user_id", -1);

        RecyclerView recyclerView = findViewById(R.id.recyclerUserMeds);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);
        medicineViewModel = new ViewModelProvider(this).get(MedicineViewModel.class);

        adapter = new UserMedAdapter(new ArrayList<>(), this::showEditUserMedDialog, this::deleteUserMed, this::toggleReminder);
        recyclerView.setAdapter(adapter);

        medicineViewModel.getAllMedicines().observe(this, meds -> {
            if (meds != null) allAvailableMedicines = meds;
        });

        findViewById(R.id.fabAddUserMed).setOnClickListener(v -> showEditUserMedDialog(null));

        loadUserMeds();
    }

    private void checkPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            AlarmManager am = getSystemService(AlarmManager.class);
            if (am != null && !am.canScheduleExactAlarms()) {
                Intent intent = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                startActivity(intent);
            }
        }
    }

    private void loadUserMeds() {
        Executors.newSingleThreadExecutor().execute(() -> {
            List<UserMedWithDetails> meds = userViewModel.getUserMedsWithDetails(userId);
            runOnUiThread(() -> adapter.setMeds(meds));
        });
    }

    private void showEditUserMedDialog(UserMedWithDetails medDetails) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_edit_user_med, null);

        AutoCompleteTextView etMedName = view.findViewById(R.id.etMedNameInput);
        EditText etDose = view.findViewById(R.id.etMedDose);
        TextView tvTime = view.findViewById(R.id.tvSelectedTime);

        List<String> names = new ArrayList<>();
        for (Medicine m : allAvailableMedicines) names.add(m.medName);
        ArrayAdapter<String> autoAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, names);
        etMedName.setAdapter(autoAdapter);

        if (medDetails != null) {
            etMedName.setText(medDetails.medName);
            etDose.setText(medDetails.dose);
            selectedTime = medDetails.reminderTime;
            tvTime.setText("Час: " + (selectedTime != null ? selectedTime : "--:--"));
        }

        view.findViewById(R.id.btnSelectTime).setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new TimePickerDialog(this, (tp, h, m) -> {
                selectedTime = String.format("%02d:%02d", h, m);
                tvTime.setText("Час: " + selectedTime);
            }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show();
        });

        builder.setView(view)
                .setPositiveButton("Запази", (dialog, which) -> {
                    String name = etMedName.getText().toString().trim();
                    String doseStr = etDose.getText().toString().trim();
                    
                    if (name.isEmpty()) return;

                    Executors.newSingleThreadExecutor().execute(() -> {
                        int medId = -1;
                        for (Medicine m : allAvailableMedicines) {
                            if (m.medName.equalsIgnoreCase(name)) {
                                medId = m.medicineId;
                                break;
                            }
                        }

                        if (medId == -1) {
                            medId = (int) medicineViewModel.insertMedicineSync(new Medicine(name, "Ръчно добавено"));
                        }

                        UserMed um = new UserMed();
                        if (medDetails != null) um.userMedId = medDetails.userMedId;
                        um.userId = userId;
                        um.medicineId = medId;
                        um.dose = doseStr; // ПРАВИЛНО: Вече е String
                        um.reminderTime = selectedTime;
                        um.isReminderEnabled = true;

                        if (medDetails == null) {
                            userViewModel.insertUserMed(um, name);
                        } else {
                            userViewModel.updateUserMed(um, name);
                        }
                        
                        runOnUiThread(this::loadUserMeds);
                    });
                })
                .setNegativeButton("Отказ", null).show();
    }

    private void toggleReminder(UserMedWithDetails med, boolean isChecked) {
        UserMed um = new UserMed();
        um.userMedId = med.userMedId;
        um.userId = userId;
        um.medicineId = med.medicineId;
        um.dose = med.dose;
        um.reminderTime = med.reminderTime;
        um.isReminderEnabled = isChecked;

        userViewModel.updateUserMed(um, med.medName);
        loadUserMeds();
    }

    private void deleteUserMed(UserMedWithDetails med) {
        UserMed um = new UserMed();
        um.userMedId = med.userMedId;
        userViewModel.deleteUserMed(um);
        loadUserMeds();
    }
}
