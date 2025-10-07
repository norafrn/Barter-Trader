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

import android.content.Intent;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;

import com.example.group7_bartertrade.R;
import com.example.group7_bartertrade.ui.ListProductActivity;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class ProductListingEspressoTest {

  private ActivityScenario<ListProductActivity> activityScenario;

  @Before
  public void setup() {
    // Create intent with test flag
    Intent intent = new Intent(ApplicationProvider.getApplicationContext(), ListProductActivity.class);
    intent.putExtra("isTest", true);
    activityScenario = ActivityScenario.launch(intent);
  }

  // Helper method to fill form with valid data
  private void fillValidProductData() {
    onView(withId(R.id.nameField)).perform(typeText("Test Product"), closeSoftKeyboard());
    onView(withId(R.id.conditionField)).perform(click());
    onData(allOf(is(instanceOf(String.class)), is("Very Good"))).perform(click());
    onView(withId(R.id.categoryField)).perform(click());
    onData(allOf(is(instanceOf(String.class)), is("Books"))).perform(click());
    onView(withId(R.id.descriptionField))
            .perform(typeText("This is a valid product description"), closeSoftKeyboard());
  }

  @Test
  public void testEmptyProductName() {
    // Skip name field
    onView(withId(R.id.conditionField)).perform(click());
    onData(allOf(is(instanceOf(String.class)), is("Very Good"))).perform(click());
    onView(withId(R.id.categoryField)).perform(click());
    onData(allOf(is(instanceOf(String.class)), is("Books"))).perform(click());
    onView(withId(R.id.descriptionField))
            .perform(typeText("Test description"), closeSoftKeyboard());

    onView(withId(R.id.submitBtn)).perform(click());
    onView(withText(R.string.INVALID_PRODUCT_NAME)).check(matches(isDisplayed()));
  }

  @Test
  public void testShortProductName() {
    onView(withId(R.id.nameField)).perform(typeText("A"), closeSoftKeyboard());
    onView(withId(R.id.conditionField)).perform(click());
    onData(allOf(is(instanceOf(String.class)), is("Very Good"))).perform(click());
    onView(withId(R.id.categoryField)).perform(click());
    onData(allOf(is(instanceOf(String.class)), is("Books"))).perform(click());
    onView(withId(R.id.descriptionField))
            .perform(typeText("Test description"), closeSoftKeyboard());

    onView(withId(R.id.submitBtn)).perform(click());
    onView(withText(R.string.SHORT_PRODUCT_NANE)).check(matches(isDisplayed()));
  }

  @Test
  public void testEmptyDescription() {
    onView(withId(R.id.nameField)).perform(typeText("Test Product"), closeSoftKeyboard());
    onView(withId(R.id.conditionField)).perform(click());
    onData(allOf(is(instanceOf(String.class)), is("Very Good"))).perform(click());
    onView(withId(R.id.categoryField)).perform(click());
    onData(allOf(is(instanceOf(String.class)), is("Books"))).perform(click());
    // Skip description

    onView(withId(R.id.submitBtn)).perform(click());
    onView(withText(R.string.INVALID_PRODUCT_DESCRIPTION)).check(matches(isDisplayed()));
  }

  @Test
  public void testMissingCategory() {
    onView(withId(R.id.nameField)).perform(typeText("Test Product"), closeSoftKeyboard());
    onView(withId(R.id.conditionField)).perform(click());
    onData(allOf(is(instanceOf(String.class)), is("Very Good"))).perform(click());
    // Skip category selection
    onView(withId(R.id.descriptionField))
            .perform(typeText("This is a valid product description"), closeSoftKeyboard());

    onView(withId(R.id.submitBtn)).perform(click());
    onView(withText(R.string.INVALID_PRODUCT_CATEGORY)).check(matches(isDisplayed()));
  }

  @Test
  public void testMissingCondition() {
    onView(withId(R.id.nameField)).perform(typeText("Test Product"), closeSoftKeyboard());
    // Skip condition selection
    onView(withId(R.id.categoryField)).perform(click());
    onData(allOf(is(instanceOf(String.class)), is("Books"))).perform(click());
    onView(withId(R.id.descriptionField))
            .perform(typeText("This is a valid product description"), closeSoftKeyboard());

    onView(withId(R.id.submitBtn)).perform(click());
    onView(withText(R.string.INVALID_PRODUCT_CONDITION)).check(matches(isDisplayed()));
  }

  @Test
  public void testBackButtonNavigation() {
    onView(withId(R.id.backButton)).perform(click());
    // Activity should finish - no need for assertion as ActivityScenario will fail if activity
    // doesn't finish properly
  }

  @After
  public void cleanup() {
    activityScenario.close();
  }
}