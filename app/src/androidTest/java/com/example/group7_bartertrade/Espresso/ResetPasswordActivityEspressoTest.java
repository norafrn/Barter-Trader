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
import com.example.group7_bartertrade.ui.ResetPasswordActivity;

import org.junit.Before;
import org.junit.Test;

public class ResetPasswordActivityEspressoTest {
    ActivityScenario<ResetPasswordActivity> activityScenario;

    @Before
    public void setup() {
        activityScenario = ActivityScenario.launch(ResetPasswordActivity.class);
        activityScenario.onActivity(activity -> {
        });
    }


    @Test
    public void checkIfEmailIsEmpty() {
        onView(ViewMatchers.withId(R.id.VerifyBtn)).perform(click());
        onView(withText(R.string.INVALID_EMAIL)).check(matches(isDisplayed()));
    }

    @Test
    public void checkIfUserValid() {
        onView(withId(R.id.emailBox)).perform(typeText("emailForDan@dal.ca"));
        Espresso.closeSoftKeyboard();
        onView(withId(R.id.VerifyBtn)).perform(click());

        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        onView(withText(R.string.REGISTERED_EMAIL)).check(matches(isDisplayed()));
    }


    @Test
    public void checkIfUserInvalid() {
        onView(withId(R.id.emailBox)).perform(typeText("neverMake@email.com"));
        Espresso.closeSoftKeyboard();
        onView(withId(R.id.VerifyBtn)).perform(click());

        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        onView(withText(R.string.UNREGISTERED_EMAIL)).check(matches(isDisplayed()));
    }


    @Test
    public void checkIfInvaledEmailResets() {
        onView(withId(R.id.emailBox)).perform(typeText("neverMake@email.com"));
        Espresso.closeSoftKeyboard();
        onView(withId(R.id.VerifyBtn)).perform(click());
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        onView(withId(R.id.backButtonReset)).perform(click());
        onView(withText(R.string.UNREGISTERED_EMAIL)).check(matches(isDisplayed()));
    }


    @Test
    public void checkIfPasswordReset() {
        onView(withId(R.id.emailBox)).perform(typeText("emailForDan@dal.ca"));
        Espresso.closeSoftKeyboard();
        onView(withId(R.id.VerifyBtn)).perform(click());
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        onView(withId(R.id.backButtonReset)).perform(click());

        onView(withId(R.id.newPasswordText)).perform(typeText("Password234"));
        onView(withId(R.id.comforationText)).perform(typeText("Password234"));
        Espresso.closeSoftKeyboard();
        onView(withId(R.id.submitBtn)).perform(click());
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        onView(withText(R.string.PASSWORD_RESET_SUCCESS)).check(matches(isDisplayed()));
    }
}
