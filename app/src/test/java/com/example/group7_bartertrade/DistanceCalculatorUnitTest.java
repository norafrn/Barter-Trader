package com.example.group7_bartertrade;

import org.junit.Test;
import static org.junit.Assert.*;

import com.example.group7_bartertrade.maps.DistanceCalculator;

public class DistanceCalculatorUnitTest {

  private static final double DELTA = 0.1; // Tolerance for floating point comparisons

  @Test
  public void testSamePoint() {
    // Distance from a point to itself should be 0
    double distance = DistanceCalculator.calculateDistance(40.7128, -74.0060, 40.7128, -74.0060);
    assertEquals(0.0, distance, DELTA);
  }

  @Test
  public void testKnownDistance_NewYorkToLondon() {
    // New York City to London (known distance approximately 5570 km)
    double distance = DistanceCalculator.calculateDistance(40.7128, -74.0060, 51.5074, -0.1278);
    assertEquals(5570.0, distance, 100.0); // Using larger delta for real-world distance
  }

  @Test
  public void testKnownDistance_SydneyToTokyo() {
    // Sydney to Tokyo (known distance approximately 7822 km)
    double distance = DistanceCalculator.calculateDistance(-33.8688, 151.2093, 35.6762, 139.6503);
    assertEquals(7822.0, distance, 100.0);
  }

  @Test
  public void testAntipodes() {
    // Test points on opposite sides of the Earth
    // Wellington, NZ to Madrid, Spain (nearly antipodal)
    double distance = DistanceCalculator.calculateDistance(-41.2866, 174.7756, 40.4168, -3.7038);
    // Should be close to half the Earth's circumference (approx 20,000 km)
    assertTrue(distance > 19000.0);
    assertTrue(distance < 20100.0);
  }

  @Test
  public void testShortDistance() {
    // Testing very short distance (few kilometers)
    // Two points in Central Park, NYC
    double distance = DistanceCalculator.calculateDistance(
            40.7829, -73.9654,
            40.7735, -73.9708
    );
    assertTrue(distance < 1.5); // Should be roughly 1 km
    assertTrue(distance > 0.5);
  }

  @Test
  public void testEquator() {
    // Test two points on the equator
    double distance = DistanceCalculator.calculateDistance(0.0, 0.0, 0.0, 90.0);
    assertEquals(10007.5, distance, 100.0); // Quarter of Earth's circumference
  }

  @Test
  public void testPoles() {
    // Test distance from North to South pole
    double distance = DistanceCalculator.calculateDistance(90.0, 0.0, -90.0, 0.0);
    assertEquals(20015.0, distance, 100.0); // Half of Earth's circumference
  }

  @Test
  public void testNegativeLongitude() {
    // Test with negative longitudes
    // San Francisco to New York
    double distance = DistanceCalculator.calculateDistance(37.7749, -122.4194, 40.7128, -74.0060);
    assertEquals(4128.0, distance, 100.0);
  }

  @Test
  public void testCrossingDateLine() {
    // Test crossing the international date line
    // Tokyo to Los Angeles
    double distance = DistanceCalculator.calculateDistance(35.6762, 139.6503, 34.0522, -118.2437);
    assertEquals(8825.0, distance, 100.0);
  }
}