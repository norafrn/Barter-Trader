package com.example.group7_bartertrade;

import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;

import androidx.core.content.ContextCompat;
import androidx.test.core.app.ApplicationProvider;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.mockito.MockedStatic;

import static android.content.Context.LOCATION_SERVICE;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import com.example.group7_bartertrade.maps.Locator;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = "src/main/AndroidManifest.xml")
public class LocatorUnitTest {
  private Context context;
  private LocationManager mockLocationManager;
  private Location mockLocation;
  private MockedStatic<ContextCompat> mockedContextCompat;

  private static final double TEST_LATITUDE = 37.7749;
  private static final double TEST_LONGITUDE = -122.4194;

  @Before
  public void setUp() {
    // Get the application context
    context = spy(ApplicationProvider.getApplicationContext());

    // Create mocks
    mockLocationManager = mock(LocationManager.class);
    mockLocation = mock(Location.class);

    // Setup Location mock
    when(mockLocation.getLatitude()).thenReturn(TEST_LATITUDE);
    when(mockLocation.getLongitude()).thenReturn(TEST_LONGITUDE);

    // Setup context to return our mock location manager
    when(context.getSystemService(LOCATION_SERVICE)).thenReturn(mockLocationManager);

    // Mock static ContextCompat methods
    mockedContextCompat = mockStatic(ContextCompat.class);
    mockedContextCompat.when(() -> ContextCompat.checkSelfPermission(any(), eq(android.Manifest.permission.ACCESS_FINE_LOCATION)))
            .thenReturn(PackageManager.PERMISSION_GRANTED);
    mockedContextCompat.when(() -> ContextCompat.checkSelfPermission(any(), eq(android.Manifest.permission.ACCESS_COARSE_LOCATION)))
            .thenReturn(PackageManager.PERMISSION_GRANTED);
  }

  @Test
  public void getLocation_WithPermissionsAndValidProvider_ReturnsLocation() {
    // Arrange
    List<String> providers = List.of("gps");
    when(mockLocationManager.getProviders(true)).thenReturn(providers);
    when(mockLocationManager.getLastKnownLocation("gps")).thenReturn(mockLocation);

    // Act
    Location result = Locator.getLocation(context);

    // Assert
    assertNotNull("Location should not be null", result);
    assertEquals("Latitude should match", TEST_LATITUDE, result.getLatitude(), 0.0001);
    assertEquals("Longitude should match", TEST_LONGITUDE, result.getLongitude(), 0.0001);
  }

  @Test
  public void getLocation_WithNoProviders_ReturnsNull() {
    // Arrange
    when(mockLocationManager.getProviders(true)).thenReturn(new ArrayList<>());

    // Act
    Location result = Locator.getLocation(context);

    // Assert
    assertNull("Location should be null when no providers available", result);
  }

  @Test
  public void getLatitude_WithValidLocation_ReturnsLatitude() throws IOException {
    // Arrange
    List<String> providers = List.of("gps");
    when(mockLocationManager.getProviders(true)).thenReturn(providers);
    when(mockLocationManager.getLastKnownLocation("gps")).thenReturn(mockLocation);

    // Act
    double result = Locator.getLatitude(context);

    // Assert
    assertEquals("Latitude should match", TEST_LATITUDE, result, 0.0001);
  }

  @Test(expected = IOException.class)
  public void getLatitude_WithNullLocation_ThrowsIOException() throws IOException {
    // Arrange
    when(mockLocationManager.getProviders(true)).thenReturn(new ArrayList<>());

    // Act
    Locator.getLatitude(context);
  }

  @Test
  public void getLongitude_WithValidLocation_ReturnsLongitude() throws IOException {
    // Arrange
    List<String> providers = List.of("gps");
    when(mockLocationManager.getProviders(true)).thenReturn(providers);
    when(mockLocationManager.getLastKnownLocation("gps")).thenReturn(mockLocation);

    // Act
    double result = Locator.getLongitude(context);

    // Assert
    assertEquals("Longitude should match", TEST_LONGITUDE, result, 0.0001);
  }

  @Test(expected = IOException.class)
  public void getLongitude_WithNullLocation_ThrowsIOException() throws IOException {
    // Arrange
    when(mockLocationManager.getProviders(true)).thenReturn(new ArrayList<>());

    // Act
    Locator.getLongitude(context);
  }

  @After
  public void tearDown() {
    mockedContextCompat.close();
  }
}