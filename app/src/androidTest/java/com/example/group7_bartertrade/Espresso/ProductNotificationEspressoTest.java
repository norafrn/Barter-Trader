package com.example.group7_bartertrade.Espresso;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static org.junit.Assert.assertEquals;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.Manifest;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.intent.Intents;
import androidx.test.rule.GrantPermissionRule;

import com.example.group7_bartertrade.R;
import com.example.group7_bartertrade.core.Product;
import com.example.group7_bartertrade.ui.ProductNotificationActivity;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

public class ProductNotificationEspressoTest {
  @Rule
  public GrantPermissionRule permissionRule = GrantPermissionRule.grant(
          android.Manifest.permission.POST_NOTIFICATIONS
  );

  @Before
  public void setup() {
    Intents.init();

    // Create test product
    Product testProduct = new Product("Test Item", "Books", "New",
            "Test Description", "testUser123");

    // Create intent with test data
    Intent intent = new Intent(ApplicationProvider.getApplicationContext(),
            ProductNotificationActivity.class);
    intent.putExtra("title", testProduct);

    ActivityScenario.launch(intent);
  }

  @Test
  public void testNotificationPermissionGranted() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      // Verify we have notification permission
      Context context = ApplicationProvider.getApplicationContext();
      assertEquals(PackageManager.PERMISSION_GRANTED,
              context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS));
    }
  }

  @Test
  public void testProductDetailsDisplay() {
    // Verify product details are displayed correctly
    onView(withId(R.id.product_name))
            .check(matches(isDisplayed()));
    onView(withId(R.id.category))
            .check(matches(isDisplayed()));
  }

  @Test
  public void testProductInteraction() {
    // Test that clicking on product details works
    onView(withId(R.id.product_name))
            .check(matches(isDisplayed()))
            .perform(click());

    onView(withId(R.id.title))
            .check(matches(isDisplayed()));
  }

  @After
  public void tearDown() {
    Intents.release();
  }
}