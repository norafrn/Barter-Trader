package com.example.group7_bartertrade.Espresso;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.matcher.ViewMatchers;

import com.example.group7_bartertrade.R;
import com.example.group7_bartertrade.ui.NewPasswordActivity;

import org.junit.Before;
import org.junit.Test;

public class NewPasswordEspressoTest {
    ActivityScenario<NewPasswordActivity> activityScenario;

    @Before
    public void setup() {
        activityScenario = ActivityScenario.launch(NewPasswordActivity.class);
        activityScenario.onActivity(activity -> {
        });
    }

    @Test
    public void checkIfAnyPasswordIsEmpty() {
        onView(ViewMatchers.withId(R.id.submitBtn)).perform(click());
        onView(withText(R.string.INVALID_LENGTH_PASSWORD)).check(matches(isDisplayed()));
    }

    @Test
    public void checkIfNewPasswordIsEmpty() {
        onView(withId(R.id.comforationText)).perform(typeText("NewP1234"));
        onView(withId(R.id.submitBtn)).perform(click());
        onView(withText(R.string.INVALID_LENGTH_PASSWORD)).check(matches(isDisplayed()));
    }

    @Test
    public void checkIfConfirmPasswordIsEmpty() {
        onView(withId(R.id.newPasswordText)).perform(typeText("NewP1234"));
        onView(withId(R.id.submitBtn)).perform(click());
        onView(withText(R.string.INVALID_LENGTH_PASSWORD)).check(matches(isDisplayed()));
    }

    @Test
    public void checkIfPasswordIsNotMatching() {
        onView(withId(R.id.newPasswordText)).perform(typeText("NewP1234"));
        onView(withId(R.id.comforationText)).perform(typeText("NewP12"));
        onView(withId(R.id.submitBtn)).perform(click());
        onView(withText(R.string.PASSWORD_MISMATCH)).check(matches(isDisplayed()));

    }


    @Test
    public void checkIfPasswordIsInvalid() {
        onView(withId(R.id.newPasswordText)).perform(typeText("rld13?%lkj"));
        onView(withId(R.id.comforationText)).perform(typeText("rld13?%lkj"));
        onView(withId(R.id.submitBtn)).perform(click());
        onView(withText(R.string.INVALID_PASSWORD)).check(matches(isDisplayed()));
    }






}
