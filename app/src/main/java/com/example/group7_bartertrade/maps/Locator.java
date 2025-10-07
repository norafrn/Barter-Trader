package com.example.group7_bartertrade.maps;

import static android.content.Context.LOCATION_SERVICE;

import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationManager;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;

import com.google.android.gms.maps.model.LatLng;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

public abstract class Locator {

    //when testing for searchProduct the users location needs to be set
    //so i have use a mock loaction this has no effect on the fuctiality
    //of this class
    private static Location mockLocation = null;

    public static Address getAddress(Context context) throws IOException {
        Geocoder geocoder = new Geocoder(context, Locale.getDefault());
        Location location = getLocation(context);
        assert location != null;
        double latitude = location.getLatitude();
        double longitude = location.getLongitude();

        List<Address> addresses = geocoder.getFromLocation(latitude, longitude, 1);
        if (addresses == null || addresses.isEmpty()) {
            throw new IOException("No address found for the location.");
        }

      return addresses.get(0);
    }

    public static double getLatitude(Context context) throws IOException {
        Location location = getLocation(context);
        if (location == null) {
            throw new IOException("Unable to retrieve location.");
        }
        return location.getLatitude();
    }

    public static double getLongitude(Context context) throws IOException {
        Location location = getLocation(context);
        if (location == null) {
            throw new IOException("Unable to retrieve location.");
        }
        return location.getLongitude();
    }

    public static Location getLocation(Context context) {
        if (mockLocation != null) {
            return mockLocation;
        }

        LocationManager locationManager = (LocationManager) context.getSystemService(LOCATION_SERVICE);
        if (locationManager == null) {
            return null;
        }

        // Attempt to retrieve location from GPS_PROVIDER
        if (ActivityCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                ActivityCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            List<String> providers = locationManager.getProviders(true);
            for (String provider : providers) {
                Location location = locationManager.getLastKnownLocation(provider);
                if (location != null) {
                    return location;
                }
            }
        }

        return null;
    }

    // return city name given a location
    public static String getCity(Location location, Context context) throws IOException {
        // Initialize the Geocoder
        Geocoder geocoder = new Geocoder(context, Locale.getDefault());

        // Extract latitude and longitude from the Location object
        double latitude = location.getLatitude();
        double longitude = location.getLongitude();

        // Get the list of addresses for the given coordinates
        List<Address> addresses = geocoder.getFromLocation(latitude, longitude, 1);

        // Check if the list is null or empty
        if (addresses == null || addresses.isEmpty()) {
            throw new IOException("No address found for the location.");
        }

        // Get the city name from the first address
        Address address = addresses.get(0);
        String city = address.getLocality();

        // Check if the city name is null (some locations may not have a locality)
        if (city == null) {
            throw new IOException("City name not available for the location.");
        }

        return city;
    }

    // return a latlong given a city name
    public static LatLng getLatLngFromCity(String cityName, Context context) throws IOException {
        Geocoder geocoder = new Geocoder(context, Locale.getDefault());

        // get a list of Address objects for the given city name
        List<Address> addresses = geocoder.getFromLocationName(cityName, 1);

        // Check if any results were returned
        if (addresses == null || addresses.isEmpty()) {
            throw new IOException("No location found for the city: " + cityName);
        }

        // extract the latitude and longitude from the first result
        Address address = addresses.get(0);
        double latitude = address.getLatitude();
        double longitude = address.getLongitude();

        // return as a LatLng object
        return new LatLng(latitude, longitude);
    }

    // make a Toast message stating the latitude and longitude of the location.
    private static void display(Context context, Location location) {
        double latitude = location.getLatitude();
        double longitude = location.getLongitude();
        Toast.makeText(context, "Latitude: " + latitude + ", Longitude: " + longitude, Toast.LENGTH_SHORT).show();
    }

    private static double calculateDistance(Location l1, Location l2) {
        return DistanceCalculator.calculateDistance(l1.getLatitude(), l1.getLongitude(), l2.getLatitude(), l2.getLongitude());
    }


    // set a mock location for testing (SearchProductEspressoTest) purposes. Don't call in
    // real code
    public static void setMockLocation(Location location) {
        mockLocation = location;
    }
}
