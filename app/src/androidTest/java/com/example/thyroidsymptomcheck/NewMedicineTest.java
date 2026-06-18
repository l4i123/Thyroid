package com.example.thyroidsymptomcheck;

import androidx.lifecycle.Lifecycle;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.LargeTest;

import com.example.thyroidsymptomcheck.UI.activity.MedicineActivity;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static androidx.test.espresso.assertion.ViewAssertions.matches;

@RunWith(AndroidJUnit4.class)
@LargeTest
public class NewMedicineTest {

    @Rule
    public ActivityScenarioRule<MedicineActivity> activityScenarioRule =
            new ActivityScenarioRule<>(MedicineActivity.class);

    @Test
    public void testAddNewMedicine() {

        ActivityScenario<MedicineActivity> scenario =
                ActivityScenario.launch(MedicineActivity.class);

        scenario.moveToState(Lifecycle.State.RESUMED);

        onView(withId(R.id.btnAddMedicine)).perform(click());

        onView(withId(R.id.etMedName))
                .perform(typeText("SuperThyroX"), closeSoftKeyboard());

        onView(withText("Добави")).perform(click());

        onView(withText("SuperThyroX"))
                .check(matches(isDisplayed()));
    }
}
