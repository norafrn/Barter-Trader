package com.example.group7_bartertrade.Espresso;


import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isClickable;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withSpinnerText;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsString;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.Espresso;
import androidx.test.espresso.matcher.ViewMatchers;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.LargeTest;

import com.example.group7_bartertrade.R;
import com.example.group7_bartertrade.ui.LoginActivity;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
@LargeTest
public class SettingsEspressoTest {

    private ActivityScenario<LoginActivity> activityScenario;

    @Before
    public void setup() {
        //login and go to settings page
        activityScenario = ActivityScenario.launch(LoginActivity.class);
        activityScenario.onActivity(activity -> {
        });
        Espresso.onView(ViewMatchers.withId(R.id.emailBox)).perform(typeText("role@dal.ca"));
        Espresso.onView(withId(R.id.passwordBox)).perform(typeText("password"));
        Espresso.closeSoftKeyboard();
        Espresso.onView(withId(R.id.loginBtn)).perform(click());

      try {
        Thread.sleep(3000);
      } catch (InterruptedException e) {
        throw new RuntimeException(e);
      }

      Espresso.onView(withId(R.id.settingsBtn)).perform(click());

    }

    @Test
    public void testDefaultText() {
        // open spinner
        Espresso.onView(withId(R.id.settingsRoleSelect)).perform(click());

        // Verify that the selection is displayed correctly
        onView(withText(endsWith("Select your role")))
                .check(matches(isDisplayed()));
        // Click the confirm button
        //Espresso.onView(withId(R.id.settingsConfirmBtn)).perform(click());

    }

    @Test
    public void testBackButtonNavigation() {
        // navigate back
        onView(withId(R.id.settingsBackBtn)).perform(click());

        // check we are at dashboard
        onView(withText(containsString("Dashboard")))
                .check(matches(isDisplayed()));
    }


    @Test
    public void testLogoutButtonExists(){
      onView(withId(R.id.logoutButton)).check(matches(isDisplayed()));
      onView(withId(R.id.logoutButton)).check(matches(isClickable()));
    }

}
