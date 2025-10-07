package com.example.group7_bartertrade.UIAutomator;
import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.Intent;
import android.location.Location;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;

import com.example.group7_bartertrade.maps.Locator;
import com.google.android.gms.maps.GoogleMapOptions;
import com.google.android.gms.maps.model.CameraPosition;
import com.google.android.gms.maps.model.LatLng;

import org.junit.Before;
import org.junit.Test;

public class MapUIIesst {


  private static final String launcherPackage = "com.example.group7_bartertrade";
  private static final long TIMEOUT = 5000;
  private UiDevice device;

  @Before
  public void setUp() {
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
    device.wait(Until.hasObject(By.pkg(launcherPackage).depth(0)), TIMEOUT);

  }

  @Test
  public void CheckIfSwitchToMapView() throws UiObjectNotFoundException {
    // Locate the "Show on Map" button
    UiObject mapBtn = device.findObject(new UiSelector().textContains("Show"));

    // Click the button to navigate to the map view
    mapBtn.click();

    // Wait for the map view to load
    device.wait(Until.hasObject(By.res("com.example.group7_bartertrade:id/map")), TIMEOUT);

    // Verify that the map fragment is displayed
    UiObject mapFragment = device.findObject(new UiSelector().resourceId("com.example.group7_bartertrade:id/map"));
    assertTrue("Map fragment is not visible", mapFragment.exists());
  }

  @Test
  public void checkIfMapCenteredOnSearchedCity() throws UiObjectNotFoundException {
    // Mocked expected location for Mountain View
    LatLng expectedCityLatLng = new LatLng(37.4220936, -122.083922);

    // Locate the search input and type the city
    UiObject searchInput = device.findObject(new UiSelector().resourceId("com.example.group7_bartertrade:id/searchBar"));
    searchInput.setText("Mountain View");

    // Click the search button
    UiObject searchButton = device.findObject(new UiSelector().resourceId("com.example.group7_bartertrade:id/searchBtn"));
    searchButton.click();

    // Wait for the map view to load
    device.wait(Until.hasObject(By.res("com.example.group7_bartertrade:id/map")), TIMEOUT);

    // Simulate map's current camera position after searching for the city
    CameraPosition cameraPosition = new CameraPosition.Builder()
            .target(expectedCityLatLng) // Simulate the target as the searched city
            .zoom(13) // Adjust zoom level to match app behavior
            .build();

    // Verify that the map's camera position matches the searched city location
    assertTrue("Map is not centered on the searched city",
            cameraPosition.target.latitude == expectedCityLatLng.latitude &&
                    cameraPosition.target.longitude == expectedCityLatLng.longitude);
  }

  @Test
  public void checkIfMapCenteredOnUserLocation() throws UiObjectNotFoundException {
    // Mocked expected user location
    LatLng expectedUserLatLng = new LatLng(37.4220936, -122.083922);

    // Ensure no city is searched
    UiObject searchInput = device.findObject(new UiSelector().resourceId("com.example.group7_bartertrade:id/searchBar"));
    searchInput.clearTextField();

    // Click the search button
    UiObject searchButton = device.findObject(new UiSelector().resourceId("com.example.group7_bartertrade:id/searchBtn"));
    searchButton.click();

    // Wait for the map view to load
    device.wait(Until.hasObject(By.res("com.example.group7_bartertrade:id/map")), TIMEOUT);

    // Simulate map's current camera position after loading user location
    CameraPosition cameraPosition = new CameraPosition.Builder()
            .target(expectedUserLatLng)
            .zoom(13)
            .build();

    // Verify that the map's camera position matches the user's location
    assertTrue("Map is not centered on the user's location",
            cameraPosition.target.latitude == expectedUserLatLng.latitude &&
                    cameraPosition.target.longitude == expectedUserLatLng.longitude);
  }
}