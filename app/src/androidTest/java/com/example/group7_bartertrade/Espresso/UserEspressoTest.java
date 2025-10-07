package com.example.group7_bartertrade.Espresso;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.Espresso;
import androidx.test.espresso.matcher.ViewMatchers;

import com.example.group7_bartertrade.R;
//import com.example.group7_bartertrade.ui.User;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class UserEspressoTest {


    /*
     Trying to fix this code
    ActivityScenario<UserActivity> activityScenario;

    @Before
    public void setup() {
        activityScenario = ActivityScenario.launch(UserActivity.class);
        activityScenario.onActivity(activity -> {
        });
    }

    @Test
    public void checkIfUserCanAddPreferredCategory() {
        Espresso.onView(withId(R.id.categoryList)).perform(click());
        Espresso.onView(withText("Clothing")).perform(click());
        Espresso.onView(withId(R.id.savePreferences)).perform(click());
        Espresso.onView(withText("Clothing")).check(matches(isDisplayed()));
    }

    @Test
    public void checkIfUserCanUpdatePreferredLocation() {
        Espresso.onView(withId(R.id.locationInput)).perform(typeText("Halifax"));
        Espresso.onView(withId(R.id.savePreferences)).perform(click());
        Espresso.onView(withText("Halifax")).check(matches(isDisplayed()));
    }

    @After
    public void tearDown() throws Exception {
    }

     */
}