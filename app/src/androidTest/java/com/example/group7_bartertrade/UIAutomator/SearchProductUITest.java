package com.example.group7_bartertrade.UIAutomator;

import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.Intent;
import android.location.Location;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;

import com.example.group7_bartertrade.maps.Locator;
import com.google.android.gms.maps.GoogleMap;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class SearchProductUITest {


  private static final String launcherPackage = "com.example.group7_bartertrade";
  private static final int LAUNCH_TIMEOUT = 5000;
  private UiDevice device;

  @Before
  public void setup() {

    Location mockLocation = new Location("");
    mockLocation.setLatitude(37.4220936);
    mockLocation.setLongitude(-122.083922);
    Locator.setMockLocation(mockLocation);

    device = UiDevice.getInstance(getInstrumentation());
    Context context = ApplicationProvider.getApplicationContext();//?
    Intent searchProduchIntent = new Intent();
    searchProduchIntent.setClassName(launcherPackage, "com.example.group7_bartertrade.ui.SearchProductActivity");

    searchProduchIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
    context.startActivity(searchProduchIntent);
    device.wait(Until.hasObject(By.pkg(launcherPackage).depth(0)), LAUNCH_TIMEOUT);

  }

  @Test
  public void searchProductPageIsVisible() {
    // locate UI fields
    UiObject searchBar = device.findObject(new UiSelector().textMatches("Search product name"));
    UiObject categoryFilter = device.findObject(new UiSelector().textContains("Category"));

    assertTrue(searchBar.exists());
    assertTrue(categoryFilter.exists());
  }

  @Test
  public void checkCategoryFilter() throws UiObjectNotFoundException {

    // locate UI fields
    UiObject categoryFilter = device.findObject(new UiSelector().textContains("Category"));

    categoryFilter.click();
    UiObject selectedFilter = device.findObject(new UiSelector().textContains("Home Appliances"));
    selectedFilter.click();

    UiObject result = device.findObject(new UiSelector().textContains("Stove"));
    assertTrue(result.exists());
  }


  @Test
  public void CheckIfSwitchToProductDetailPage() throws UiObjectNotFoundException {
    UiObject categoryFilter = device.findObject(new UiSelector().textContains("Category"));

    categoryFilter.click();
    UiObject selectedFilter = device.findObject(new UiSelector().textContains("Home Appliances"));
    selectedFilter.click();

    UiObject result = device.findObject(new UiSelector().textContains("Stove"));
    result.click();

    UiObject productDetailTitle = device.findObject(new UiSelector().textContains("Offer"));
    assertTrue(productDetailTitle.exists());
  }

  @Test
  public void CheckIfSwitchToMapView() throws UiObjectNotFoundException {
    // Locate the "Show on Map" button
    UiObject mapBtn = device.findObject(new UiSelector().textContains("Show"));

    // Click the button to navigate to the map view
    mapBtn.click();

    // Wait for the map view to load
    device.wait(Until.hasObject(By.res("com.example.group7_bartertrade:id/map")), LAUNCH_TIMEOUT);

    // Verify that the map fragment is displayed
    UiObject mapFragment = device.findObject(new UiSelector().resourceId("com.example.group7_bartertrade:id/map"));
    assertTrue("Map fragment is not visible", mapFragment.exists());
  }

}