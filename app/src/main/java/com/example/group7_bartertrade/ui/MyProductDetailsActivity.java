package com.example.group7_bartertrade.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.group7_bartertrade.R;
import com.example.group7_bartertrade.core.Offer;
import com.example.group7_bartertrade.core.Product;
import com.example.group7_bartertrade.util.OfferAdapter;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class MyProductDetailsActivity extends AppCompatActivity {
    private Product product;
    private RecyclerView offersRecyclerView;
    private OfferAdapter offerAdapter;

    /**
     * Called when the activity is created. Initializes UI components, displays product details,
     * sets up the RecyclerView for offers, and configures the "Edit" and "Back" button actions.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.myproduct_details);

        product = getProductDetailsFromIntent();

        displayProductFields();

        setupOffersRecyclerView();

        Button editButton = findViewById(R.id.editProductButton);
        editButton.setOnClickListener(v -> {
            // Pass the Firebase key (from productRef) to the EditProductActivity
            DatabaseReference productRef = FirebaseDatabase.getInstance().getReference("BarterTrader/products");

            productRef.orderByChild("name").equalTo(product.getName()) // Match by product name
                    .addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {
                            for (DataSnapshot productSnapshot : snapshot.getChildren()) {
                                String productKey = productSnapshot.getKey(); // Get Firebase key
                                Intent intent = new Intent(MyProductDetailsActivity.this, EditProductActivity.class);
                                intent.putExtra("name", product.getName());
                                intent.putExtra("category", product.getCategory());
                                intent.putExtra("condition", product.getCondition());
                                intent.putExtra("description", product.getDescription());
                                intent.putExtra("userID", product.getUserID());
                                intent.putExtra("productKey", productKey); // Pass the Firebase key
                                startActivity(intent);
                                break; // Exit loop after finding the first match
                            }
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {
                            Toast.makeText(MyProductDetailsActivity.this, "Failed to retrieve product key", Toast.LENGTH_SHORT).show();
                        }
                    });
        });

        Button backButton = findViewById(R.id.backButtonMyProductDetail);
        backButton.setOnClickListener(v -> finish());
    }

    /**
     * Retrieves product details (name, category, condition, description, userID) from the intent
     * passed when navigating to this activity. Returns a Product object with these details.
     */

    private Product getProductDetailsFromIntent() {
        String name = getIntent().getStringExtra("name");
        String category = getIntent().getStringExtra("category");
        String condition = getIntent().getStringExtra("condition");
        String description = getIntent().getStringExtra("description");
        String userID = getIntent().getStringExtra("userID");

        return new Product(name, category, condition, description, userID);
    }

    /**
     * Displays the product details (name, category, condition, description) in the TextViews
     * of the layout. Populates the fields using the data from the product object.
     */
    private void displayProductFields() {
        TextView productName = findViewById(R.id.productName);
        TextView productCategory = findViewById(R.id.productCategory);
        TextView productCondition = findViewById(R.id.productCondition);
        TextView productDescription = findViewById(R.id.productDescription);

        productName.setText(product.getName());
        productCategory.setText("Category: " + product.getCategory());
        productCondition.setText("Condition: " + product.getCondition());
        productDescription.setText(product.getDescription());
    }

    /**
     * Sets up the RecyclerView to display the offers associated with the current product.
     * Configures the adapter and starts loading the offers from Firebase.
     */
    private void setupOffersRecyclerView() {
        offersRecyclerView = findViewById(R.id.offersRecyclerView);
        offersRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        offerAdapter = new OfferAdapter(this, new ArrayList<>());
        offersRecyclerView.setAdapter(offerAdapter);

        loadOffersForProduct();
    }

    /**
     * Loads all offers from Firebase that are associated with the current product.
     * Filters offers based on the product's userID and name. Updates the RecyclerView
     * with the list of offers using the adapter.
     */
    private void loadOffersForProduct() {
        DatabaseReference offersRef = FirebaseDatabase.getInstance().getReference("BarterTrader/offers");

        String currentUserID = product.getUserID();
        String productName = product.getName();

        offersRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Offer> offers = new ArrayList<>();
                for (DataSnapshot offerSnapshot : snapshot.getChildren()) {
                    DataSnapshot providerSnapshot = offerSnapshot.child("providerProduct");

                    String providerUserID = providerSnapshot.child("userID").getValue(String.class);
                    String providerProductName = providerSnapshot.child("name").getValue(String.class);

                    if (providerUserID != null && providerProductName != null &&
                            providerUserID.equals(currentUserID) &&
                            providerProductName.equals(productName)) {

                        Product providerProduct = new Product(
                                providerSnapshot.child("name").getValue(String.class),
                                providerSnapshot.child("category").getValue(String.class),
                                providerSnapshot.child("condition").getValue(String.class),
                                providerSnapshot.child("description").getValue(String.class),
                                providerSnapshot.child("userID").getValue(String.class)
                        );

                        DataSnapshot receiverSnapshot = offerSnapshot.child("receiverProduct");
                        Product receiverProduct = new Product(
                                receiverSnapshot.child("name").getValue(String.class),
                                receiverSnapshot.child("category").getValue(String.class),
                                receiverSnapshot.child("condition").getValue(String.class),
                                receiverSnapshot.child("description").getValue(String.class),
                                receiverSnapshot.child("userID").getValue(String.class)
                        );


                        String offerID = offerSnapshot.child("id").getValue(String.class);
                        String status = offerSnapshot.child("status").getValue(String.class);

                        Offer offer = new Offer(receiverProduct, providerProduct, offerID);
                        offer.setStatus(status);

                        offers.add(offer);
                    }
                }

                offerAdapter.updateList(offers);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(MyProductDetailsActivity.this, "Failed to load offers", Toast.LENGTH_SHORT).show();
            }
        });
    }

}