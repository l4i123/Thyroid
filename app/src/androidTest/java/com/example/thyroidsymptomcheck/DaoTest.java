package com.example.thyroidsymptomcheck;

import static org.junit.Assert.*;

import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.thyroidsymptomcheck.data.database.AppDatabase;
import com.example.thyroidsymptomcheck.data.entities.*;
import com.example.thyroidsymptomcheck.data.dto.*;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

@RunWith(AndroidJUnit4.class) // ВАЖНО: добави този анотатор
public class DaoTest {

    private AppDatabase db;

    @Before
    public void setup() {
        // Използваме allowMainThreadQueries за тестовете
        db = Room.inMemoryDatabaseBuilder(
                ApplicationProvider.getApplicationContext(),
                AppDatabase.class
        ).allowMainThreadQueries().build();
    }

    @After
    public void close() {
        db.close();
    }

    @Test
    public void testDoseIsPreserved() {
        // 1) Добавяме потребител
        User user = new User();
        user.email = "test@test.com";
        long userId = db.userDao().insertUser(user);
        assertTrue("User ID should be > 0", userId > 0);

        // 2) Добавяме лекарство
        Medicine med = new Medicine("TestMed", "desc");
        long medId = db.medicineDao().insertMedicine(med);
        assertTrue("Medicine ID should be > 0", medId > 0);

        // 3) Добавяме UserMed със STRING доза
        UserMed um = new UserMed();
        um.userId = (int) userId;
        um.medicineId = (int) medId;
        um.dose = "50 mg";   // Ръчно въведена доза
        um.reminderTime = "08:00";
        um.isReminderEnabled = true;

        db.userMedDao().insertUserMed(um);

        // 4) Взимаме резултата чрез JOIN заявката в DAO-то
        List<UserMedWithDetails> list = db.userMedDao().getUserMedsWithDetails((int) userId);

        // ПРОВЕРКИ
        assertNotNull(list);
        assertEquals(1, list.size());
        assertEquals("TestMed", list.get(0).medName);
        assertEquals("50 mg", list.get(0).dose); // Проверяваме дали String дозата е записана правилно
    }
}