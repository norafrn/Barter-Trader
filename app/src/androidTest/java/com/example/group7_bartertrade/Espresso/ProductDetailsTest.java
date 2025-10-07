package com.example.group7_bartertrade.Espresso;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import androidx.test.core.app.ActivityScenario;


import com.example.group7_bartertrade.R;
import com.example.group7_bartertrade.ui.ProductDetails;

import org.junit.Before;
import org.junit.Test;



public class ProductDetailsTest {

  ActivityScenario<ProductDetails> activityScenario;

  @Before
  public void setup(){
    activityScenario = ActivityScenario.launch(ProductDetails.class);
    activityScenario.onActivity(activity -> {

    });
  }

  @Test
  public void testDisplayProductDetails() {

    onView(withId(R.id.productName)).check(matches(withText(R.string.PRODUCT_NAME_UNAVAILABLE)));
    onView(withId(R.id.productCondition)).check(matches(withText(R.string.PRODUCT_CONDITION_UNAVAILABLE)));
    onView(withId(R.id.productCategory)).check(matches(withText(R.string.PRODUCT_CATEGORY_UNAVAILABLE)));
    onView(withId(R.id.descriptionField)).check(matches(withText(R.string.PRODUCT_DESCRIPTION_UNAVAILABLE)));
  }


  @Test
  public void isConfirmExchangePromptDisplayed(){
    onView(withId(R.id.offerExchangeBtn)).perform(click());
    onView(withText("Are you sure you want to offer exchange?")).check(matches(isDisplayed()));
    onView(withText("confirm")).check(matches(isDisplayed()));
    onView(withText("cancel")).check(matches(isDisplayed()));
  }

}
