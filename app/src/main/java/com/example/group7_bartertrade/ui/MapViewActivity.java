package com.example.group7_bartertrade.ui;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentActivity;

import android.app.AlertDialog;
import android.content.Intent;
import android.location.Location;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;
import android.graphics.Color;

import com.example.group7_bartertrade.core.Product;
import com.example.group7_bartertrade.core.SerializableProduct;
import com.example.group7_bartertrade.maps.Locator;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.Circle;
import com.google.android.gms.maps.model.CircleOptions;
import com.google.android.gms.maps.model.LatLng;


import com.example.group7_bartertrade.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;

import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

public class MapViewActivity extends FragmentActivity implements OnMapReadyCallback {

    private String city;
    private GoogleMap map;
    private ArrayList<Product> products;
    private HashMap<Marker, Product> markerProductMap = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.map_view);

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);

        // Retrieve SerializableProduct list from Intent
        ArrayList<SerializableProduct> serializableProducts = (ArrayList<SerializableProduct>) getIntent().getSerializableExtra("PRODUCTS");
        if (serializableProducts == null) {
            serializableProducts = new ArrayList<>();
            Log.e("MapViewActivity", "No products passed to MapViewActivity!");
        }

        // Convert SerializableProduct back to LatLng format
        products = new ArrayList<>();
        for (SerializableProduct sp : serializableProducts) {
            LatLng latLng = new LatLng(sp.getLatitude(), sp.getLongitude());
            products.add(new Product(sp.getName(), sp.getCategory(), sp.getCondition(), sp.getDescription(), sp.getUserID(), latLng));
        }

        city = getIntent().getStringExtra("CITY");
        if (city == null || city.isEmpty()) {
            Log.e("MapViewActivity", "City is missing! Defaulting to a generic location.");
            city = "Default City";
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        this.map = googleMap;

        if (products.isEmpty()) {
            Log.e("MapViewActivity", "No products to display on the map.");
            Toast.makeText(this, "No products to display on the map.", Toast.LENGTH_LONG).show();
            return;
        }

        // Center the map based on city or default
        LatLng centerLocation;
        try {
            centerLocation = Locator.getLatLngFromCity(city, this);
            if (centerLocation == null) {
                throw new IOException("City not found");
            }
            map.moveCamera(CameraUpdateFactory.newLatLngZoom(centerLocation, getZoomLevel(10))); // Default radius = 10 km

            // Display markers initially
            displayProductsOnMap(products);
        } catch (IOException e) {
            Log.e("MapViewActivity", "Failed to fetch LatLng for city: " + city, e);

            // Use a fallback location if the city is not found
            centerLocation = new LatLng(37.7749, -122.4194); // Default to San Francisco
            map.moveCamera(CameraUpdateFactory.newLatLngZoom(centerLocation, getZoomLevel(50))); // Fallback radius = 50 km
        }

        // Fetch the radius and show products accordingly
        fetchPreferredRadiusAndShow(centerLocation);
    }

    private void displayProductsOnMap(ArrayList<Product> filteredProducts) {
        map.clear();
        markerProductMap.clear();

        for (Product product : filteredProducts) {
            LatLng productLatLng = new LatLng(
                    product.getLocation().getLatitude(),
                    product.getLocation().getLongitude()
            );

            // Add marker to the map
            Marker marker = map.addMarker(new MarkerOptions().position(productLatLng).title(product.getName()));

            // Associate marker with product
            markerProductMap.put(marker, product);

            Log.d("MapViewActivity", "Marker added for product: " + product.getName());
        }

        // Set a listener for marker clicks
        map.setOnMarkerClickListener(marker -> {
            Product product = markerProductMap.get(marker);
            if (product != null) {
                // Show popup when marker is clicked
                showProductPopup(product);
            }
            return false;
        });
    }



    /**
     * Show a popup with brief product details and a button to view full details.
     */
    private void showProductPopup(Product product) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(product.getName());
        builder.setMessage("Description: " + product.getDescription() + "\n\nCondition: " + product.getCondition());

        // Add a button to view full product details
        builder.setPositiveButton("View Details", (dialog, id) -> {
            Intent intent = new Intent(this, ProductDetails.class);
            intent.putExtra("name", product.getName());
            intent.putExtra("condition", product.getCondition());
            intent.putExtra("category", product.getCategory());
            intent.putExtra("description", product.getDescription());
            intent.putExtra("userID", product.getUserID());
            intent.putExtra("latitude", product.getLocation().getLatitude());
            intent.putExtra("longitude", product.getLocation().getLongitude());
            startActivity(intent);
        });

        // Add a cancel button
        builder.setNegativeButton("Cancel", (dialog, id) -> dialog.dismiss());

        AlertDialog dialog = builder.create();
        dialog.show();
    }


    private LatLng getLatLong(Location location) {
        return new LatLng(location.getLatitude(), location.getLongitude());
    }


    private void fetchPreferredRadiusAndShow(LatLng centerLocation) {
        FirebaseAuth mAuth = FirebaseAuth.getInstance();
        if (mAuth.getCurrentUser() == null) {
            Log.e("MapViewActivity", "User is not logged in. Cannot fetch radius.");
            return;
        }

        String email = mAuth.getCurrentUser().getEmail();
        if (email == null || email.isEmpty()) {
            Log.e("MapViewActivity", "User email is null or empty. Cannot fetch radius.");
            return;
        }

        FirebaseDatabase database = FirebaseDatabase.getInstance();
        DatabaseReference dbRef = database.getReference("BarterTrader/users");

        Query query = dbRef.orderByChild("email").equalTo(email);
        query.get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult().hasChildren()) {
                for (DataSnapshot snapshot : task.getResult().getChildren()) {
                    Integer preferredRadius = snapshot.child("preferredRadius").getValue(Integer.class);
                    if (preferredRadius == null || preferredRadius <= 0) {
                        Log.e("MapViewActivity", "Preferred radius is invalid or not set.");
                        return;
                    }
                    Log.d("MapViewActivity", "Preferred radius retrieved: " + preferredRadius);

                    // Filter products within the preferred radius
                    ArrayList<Product> filteredProducts = filterProductsByRadius(preferredRadius, centerLocation);

                    // Display the filtered products on the map with marker click functionality
                    displayProductsOnMap(filteredProducts);

                    // Draw the visible radius
                    showRadius(preferredRadius, centerLocation);
                }
            } else {
                Log.e("MapViewActivity", "Failed to fetch user data or no children found.");
            }
        });
    }

    private void showRadius(int radiusKm, LatLng centerLocation) {
        if (radiusKm <= 0) {
            Log.e("MapViewActivity", "Invalid radius: " + radiusKm);
            return;
        }

        map.addCircle(new CircleOptions()
                .center(centerLocation)
                .radius(radiusKm * 1000)
                .strokeColor(Color.RED)
                .fillColor(0x220000FF)
                .strokeWidth(2f));

        map.moveCamera(CameraUpdateFactory.newLatLngZoom(centerLocation, getZoomLevel(radiusKm)));
        Log.d("MapViewActivity", "Circle drawn with radius: " + radiusKm + " km.");
    }


    private ArrayList<Product> filterProductsByRadius(int radiusKm, LatLng center) {
        ArrayList<Product> filteredProducts = new ArrayList<>();
        for (Product product : products) {
            LatLng productLatLng = new LatLng(
                    product.getLocation().getLatitude(),
                    product.getLocation().getLongitude()
            );
            float[] distanceResult = new float[1];
            Location.distanceBetween(
                    center.latitude, center.longitude,
                    productLatLng.latitude, productLatLng.longitude,
                    distanceResult
            );

            // convert to meters
            if (distanceResult[0] <= radiusKm * 1000) {
                filteredProducts.add(product);
            }
        }
        return filteredProducts;
    }

    /**
     * Calculate appropriate zoom level based on radius.
     */
    private float getZoomLevel(int radiusKm) {
        if (radiusKm <= 1) {
            return 15f;
        } else if (radiusKm <= 5) {
            return 14f;
        } else if (radiusKm <= 10) {
            return 13f;
        } else if (radiusKm <= 20) {
            return 12f;
        } else if (radiusKm <= 50) {
            return 10f;
        } else {
            return 8f;
        }
    }
}