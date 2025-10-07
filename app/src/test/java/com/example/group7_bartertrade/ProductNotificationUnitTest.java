package com.example.group7_bartertrade;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.location.Location;
import com.example.group7_bartertrade.core.Product;
import com.example.group7_bartertrade.core.User;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import java.util.ArrayList;

@RunWith(MockitoJUnitRunner.class)
public class ProductNotificationUnitTest {

  @Test
  public void testFCMTokenUpdate() {
    User user = new User("Test", "test@test.com", "password", "Provider");
    String testToken = "test_fcm_token";
    user.setFcmToken(testToken);
    assertEquals("FCM token should be set correctly", testToken, user.getFcmToken());
  }

  @Test
  public void testNullFCMToken() {
    User user = new User("Test", "test@test.com", "password", "Provider");
    assertNull("New user should have null FCM token", user.getFcmToken());
  }

  @Mock
  private Location mockProductLocation;

  @Mock
  private Location mockUserLocation;

  @Before
  public void setup() {
    // Setup mock locations
    when(mockProductLocation.distanceTo(mockUserLocation)).thenReturn(5000f); // 5km
  }

  @Test
  public void testIsUserInRange() {
    int preferredRadius = 10; // 10km radius
    float distance = mockProductLocation.distanceTo(mockUserLocation) / 1000; // Convert to km
    assertTrue("User should be in range", distance <= preferredRadius);
  }

  @Test
  public void testCategoryMatching() {
    ArrayList<String> userPreferences = new ArrayList<>();
    userPreferences.add("Books");
    userPreferences.add("Clothing");

    // Create a mock Location for the Product constructor
    Location mockLocation = mock(Location.class);

    Product product = new Product("Test Book", "Books", "New",
            "Description", "user123", mockLocation);

    assertTrue("Category should match user preferences",
            userPreferences.contains(product.getCategory()));
  }

  @Test
  public void testCategoryNotMatching() {
    ArrayList<String> userPreferences = new ArrayList<>();
    userPreferences.add("Books");
    userPreferences.add("Clothing");

    // Create a mock Location for the Product constructor
    Location mockLocation = mock(Location.class);

    Product product = new Product("Test Toy", "Toys", "New",
            "Description", "user123", mockLocation);

    assertFalse("Category should not match user preferences",
            userPreferences.contains(product.getCategory()));
  }
}