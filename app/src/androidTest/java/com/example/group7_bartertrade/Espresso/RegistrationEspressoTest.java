package com.example.group7_bartertrade.Espresso;

import static androidx.test.espresso.Espresso.onData;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.CoreMatchers.instanceOf;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.Matchers.allOf;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.LargeTest;

import com.example.group7_bartertrade.R;
import com.example.group7_bartertrade.ui.RegistrationActivity;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Instrumented test suite for Registration functionality
 * Tests various validation scenarios for registration form fields
 */
@RunWith(AndroidJUnit4.class)
@LargeTest
public class RegistrationEspressoTest {
  private ActivityScenario<RegistrationActivity> activityScenario;

  @Before
  public void setup() {
    activityScenario = ActivityScenario.launch(RegistrationActivity.class);
  }

  /**
   * Helper method to fill registration form
   */
  private void fillRegistrationForm(String name, String email, String password, boolean selectRole) {
    if (name != null) {
      onView(withId(R.id.nameField))
              .perform(typeText(name), closeSoftKeyboard());
    }

    if (email != null) {
      onView(withId(R.id.emailField))
              .perform(typeText(email), closeSoftKeyboard());
    }

    if (password != null) {
      onView(withId(R.id.passwordField))
              .perform(typeText(password), closeSoftKeyboard());
    }

    if (selectRole) {
      onView(withId(R.id.userRole)).perform(click());
      onData(allOf(is(instanceOf(String.class)), is("Provider")))
              .perform(click());
    }
  }

  @Test
  public void testEmptyNameValidation() {
    fillRegistrationForm("", "example.tutor@dal.ca", "helloworld13", true);

    onView(withId(R.id.submitBtn)).perform(click());
    onView(withText(R.string.INVALID_NAME))
            .check(matches(isDisplayed()));
  }

  @Test
  public void testInvalidEmailFormat() {
    fillRegistrationForm("Nora", "example.studentdal.ca", "helloworld13", true);

    onView(withId(R.id.submitBtn)).perform(click());
    onView(withText(R.string.INVALID_EMAIL))
            .check(matches(isDisplayed()));
  }

  @Test
  public void testShortPasswordValidation() {
    fillRegistrationForm("Nora", "example.student@dal.ca", "rld13", true);

    onView(withId(R.id.submitBtn)).perform(click());
    onView(withText(R.string.INVALID_LENGTH_PASSWORD))
            .check(matches(isDisplayed()));
  }

  @Test
  public void testInvalidPasswordFormat() {
    fillRegistrationForm("Nora", "example.student@dal.ca", "rld13?%lkj", true);

    onView(withId(R.id.submitBtn)).perform(click());
    onView(withText(R.string.INVALID_PASSWORD))
            .check(matches(isDisplayed()));
  }

  @Test
  public void testMissingRoleValidation() {
    fillRegistrationForm("Nora", "example.student@dal.ca", "rld13?lkj", false);

    onView(withId(R.id.submitBtn)).perform(click());
    onView(withText(R.string.INVALID_ROLE))
            .check(matches(isDisplayed()));
  }

  @After
  public void tearDown() {
    if (activityScenario != null) {
      activityScenario.close();
    }
  }
}