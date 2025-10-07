package com.example.group7_bartertrade.ui;

import android.content.Intent;
import android.location.Location;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.RadioButton;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.group7_bartertrade.R;
import com.example.group7_bartertrade.core.Product;
import com.example.group7_bartertrade.core.SerializableProduct;
import com.example.group7_bartertrade.maps.Locator;
import com.example.group7_bartertrade.util.ProductAdapter;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class SearchProductActivity extends AppCompatActivity implements View.OnClickListener {

    private DatabaseReference productRef = FirebaseDatabase.getInstance().getReference("BarterTrader/products");
    private ProductAdapter productAdapter;
    private EditText searchBar;
    private Spinner categoryFilter;
    private Button searchBtn;
    private Button mapBtn;
    private RadioButton byName, byCity;

    private RecyclerView productsDisplayed;
    private Location userLoc;
    private List<Product> allProducts = new ArrayList<>(); // Stores all products within user's location
    private List<Product> displayList = new ArrayList<>(); // Stores filtered products for display

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.search_product);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initializeUI();
        loadUserLocationAndFetchProducts(); // Load user's location and then fetch products
    }

    private void initializeUI() {
        searchBar = findViewById(R.id.searchBar);
        categoryFilter = findViewById(R.id.categoryFilter);
        searchBtn = findViewById(R.id.searchBtn);
        productsDisplayed = findViewById(R.id.productsDisplayed);
        Button backBtn = findViewById(R.id.backButtonSearch);
        backBtn.setOnClickListener(view -> finish());

        mapBtn = findViewById(R.id.mapBtn);
        mapBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                showOnGoogleMap();
            }
        });

        productAdapter = new ProductAdapter(this, new ArrayList<>());
        productsDisplayed.setLayoutManager(new LinearLayoutManager(this));
        productsDisplayed.setAdapter(productAdapter);

        searchBtn.setOnClickListener(this);
        categoryFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                filterProducts();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        byName = findViewById(R.id.searchByName);
        byName.setFocusedByDefault(true);
        byName.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                searchBar.setHint("Search by product name");
            }
        });

        byCity = findViewById(R.id.searchByCity);
        byCity.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                searchBar.setHint("Search by product city");
            }
        });
    }

    @Override
    public void onClick(View v) {
        // Filter products based on the search criteria when the button is clicked
        filterProducts();
    }

    protected void showOnGoogleMap() {
        Intent mapIntent = new Intent(this, MapViewActivity.class);

        ArrayList<SerializableProduct> serializableProducts = new ArrayList<>();
        for (Product product : displayList) {
            if (product.getLocation() != null) {
                serializableProducts.add(new SerializableProduct(
                        product.getName(),
                        product.getCategory(),
                        product.getCondition(),
                        product.getDescription(),
                        product.getUserID(),
                        product.getLocation().getLatitude(),
                        product.getLocation().getLongitude()
                ));
            }
        }

        mapIntent.putExtra("PRODUCTS", serializableProducts);

        if (byCity.isChecked()) {
            mapIntent.putExtra("CITY", searchBar.getText().toString().trim());
        } else {
            try {
                Location currentLoc = Locator.getLocation(this);
                mapIntent.putExtra("CITY", Locator.getCity(currentLoc, this));
            } catch (IOException e) {
                Log.e("SearchProductActivity", "Failed to fetch city", e);
                showSnackbar("Unable to determine city.");
                return;
            }
        }

        startActivity(mapIntent);
    }

    private void loadUserLocationAndFetchProducts() {
        userLoc = Locator.getLocation(this);
        if (userLoc == null) {
            showSnackbar(getString(R.string.MISSING_USER_LOCATION));
            return;
        }

        // Fetch all products in user's location
        fetchProductsInUserLocation();
    }

    private void fetchProductsInUserLocation() {
        productRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                allProducts.clear();
                for (DataSnapshot productSnapshot : snapshot.getChildren()) {
                    String name = productSnapshot.child("name").getValue(String.class);
                    String category = productSnapshot.child("category").getValue(String.class);
                    String condition = productSnapshot.child("condition").getValue(String.class);
                    String description = productSnapshot.child("description").getValue(String.class);
                    String userID = productSnapshot.child("userID").getValue(String.class);

                    // Get location data
                    Double latitude = productSnapshot.child("location").child("latitude").getValue(Double.class);
                    Double longitude = productSnapshot.child("location").child("longitude").getValue(Double.class);

                    if (name != null && category != null && condition != null && description != null && latitude != null && longitude != null) {
                        Location productLocation = new Location("");
                        productLocation.setLatitude(latitude);
                        productLocation.setLongitude(longitude);

                        // Calculate distance and add to allProducts if within range
                        int minRange = getResources().getInteger(R.integer.MIN_RANGE_METERS);
                        if (userLoc.distanceTo(productLocation) <= minRange) {
                            Product product = new Product(name, category, condition, description, userID, productLocation);
                            allProducts.add(product);
                        }
                    }
                }

                // Initially display all products within range
                displayList.clear();
                displayList.addAll(allProducts);
                updateProductDisplay(displayList);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                showSnackbar(getString(R.string.LOAD_PRODUCTS_ERROR));
            }
        });
    }

    private void filterProducts() {
        String searchQuery = searchBar.getText().toString().trim().toLowerCase(); // Normalize search input
        String selectedCategory = categoryFilter.getSelectedItem().toString();

        List<Product> filteredList = new ArrayList<>();

        if (byName.isChecked()) {
            for (Product product : allProducts) {
                // Normalize product name to lowercase and trim it to avoid case and whitespace issues
                boolean matchesName = product.getName() != null && product.getName().toLowerCase().contains(searchQuery);
                boolean matchesCategory = product.getCategory() != null && (selectedCategory.equals("Select Category") || product.getCategory().equals(selectedCategory));

                // Add product to filteredList if it matches both the name and category criteria
                if (matchesName && matchesCategory) {
                    filteredList.add(product);
                }
            }
        } else if (byCity.isChecked()){
            boolean matchesCity = false;
            for (Product product : allProducts) {
                // Normalize product name to lowercase and trim it to avoid case and whitespace issues
                try {
                    matchesCity = product.getLocation() != null && Locator.getCity(product.getLocation(),this).toLowerCase().contains(searchQuery.toLowerCase());
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
                boolean matchesCategory = product.getCategory() != null && (selectedCategory.equals("Select Category") || product.getCategory().equals(selectedCategory));

                // Add product to filteredList if it matches both the name and category criteria
                if (matchesCity && matchesCategory) {
                    filteredList.add(product);
                }
            }
        }

        updateProductDisplay(filteredList);
    }


    private void updateProductDisplay(List<Product> products) {
        if (products.isEmpty()) {
            showSnackbar(getString(R.string.NO_SEARCH_RESULTS));
        }
        productAdapter.updateList(products);
    }

    private void showSnackbar(String message) {
        Snackbar.make(findViewById(R.id.textField), message, Snackbar.LENGTH_LONG).show();
    }
}

