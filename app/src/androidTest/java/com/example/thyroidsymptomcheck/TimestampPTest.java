package com.example.thyroidsymptomcheck;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.rule.ActivityTestRule;

import com.example.thyroidsymptomcheck.UI.activity.ProfileActivity;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.containsString;


@RunWith(AndroidJUnit4.class)
public class TimestampPTest {

    @Rule
    public ActivityTestRule<ProfileActivity> rule =
            new ActivityTestRule<>(ProfileActivity.class);

    @Test
    public void testProfileDoesNotShowTimestamp() {
        onView(withText(containsString("1778"))).check(doesNotExist());
        onView(withText(containsString("1680"))).check(doesNotExist());
        onView(withText(containsString("1700"))).check(doesNotExist());
    }
}