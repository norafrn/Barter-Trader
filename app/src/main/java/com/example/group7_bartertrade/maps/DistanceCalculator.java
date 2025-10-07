package com.example.group7_bartertrade.maps;

public class DistanceCalculator {
  private static final double EARTH_RADIUS = 6371.0; // Earth's radius in kilometers

  public static double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
    // Convert decimal degrees to radians
    lat1 = Math.toRadians(lat1);
    lon1 = Math.toRadians(lon1);
    lat2 = Math.toRadians(lat2);
    lon2 = Math.toRadians(lon2);

    // Differences in coordinates
    double dLat = lat2 - lat1;
    double dLon = lon2 - lon1;

    // Haversine formula
    double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
            Math.cos(lat1) * Math.cos(lat2) *
                    Math.sin(dLon / 2) * Math.sin(dLon / 2);

    double c = 2 * Math.asin(Math.sqrt(a));

    // Calculate distance
    return EARTH_RADIUS * c;
  }
}
