package com.example.group7_bartertrade.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.group7_bartertrade.R;
import com.example.group7_bartertrade.core.Product;
import com.example.group7_bartertrade.firebase.FirebaseCRUD;
import com.example.group7_bartertrade.util.MyProductAdpter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class MyProductsActivity extends AppCompatActivity {
    private RecyclerView productRecyclerView;
    private MyProductAdpter myProductAdapter;
    private TextView emptyMessage;
    public FirebaseAuth mAuth; // Public for testing
    private DatabaseReference productRef;
    private String userID;

    /**
     * Called when the activity is created. Initializes Firebase, sets up UI components,
     * and fetches the user's products if the user is logged in.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.my_products);

        // Initialize mAuth if not already injected (for production)
        if (mAuth == null) {
            mAuth = FirebaseAuth.getInstance();
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        productRef = FirebaseDatabase.getInstance().getReference("BarterTrader/products");
        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (currentUser != null) {
            userID = currentUser.getUid();
        } else {
            userID = null;
        }

        emptyMessage = findViewById(R.id.emptyMessage);
        productRecyclerView = findViewById(R.id.ProductList);
        Button backButton = findViewById(R.id.backButton);
        Button postProductButton = findViewById(R.id.postProductButton);

        productRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        myProductAdapter = new MyProductAdpter(this);
        productRecyclerView.setAdapter(myProductAdapter);

        backButton.setOnClickListener(v -> {
            finish();
        });

        postProductButton.setOnClickListener(v -> {
            Intent intent = new Intent(MyProductsActivity.this, ListProductActivity.class);
            startActivity(intent);
        });

        if (userID != null) {
            fetchMyProducts();
        } else {
            emptyMessage.setText("Please log in to view your products.");
            emptyMessage.setVisibility(View.VISIBLE);
            productRecyclerView.setVisibility(View.GONE);
        }
    }

    /**
     * Setter method for injecting a custom FirebaseAuth instance for testing purposes.
     */
    public void setFirebaseAuth(FirebaseAuth auth) {
        this.mAuth = auth;
    }

    /**
     * Fetches all products from Firebase that belong to the currently logged-in user.
     * Updates the RecyclerView with the user's products or displays a message if no products are found.
     */
    private void fetchMyProducts() {
        productRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Product> myProducts = new ArrayList<>();
                for (DataSnapshot productSnapshot : snapshot.getChildren()) {
                    String productUserID = productSnapshot.child("userID").getValue(String.class);
                    if (productUserID != null && productUserID.equals(userID)) {
                        String name = productSnapshot.child("name").getValue(String.class);
                        String category = productSnapshot.child("category").getValue(String.class);
                        String condition = productSnapshot.child("condition").getValue(String.class);
                        String description = productSnapshot.child("description").getValue(String.class);

                        Product product = new Product(name, category, condition, description, productUserID);
                        myProducts.add(product);
                    }
                }

                if (myProducts.isEmpty()) {
                    emptyMessage.setText(R.string.no_products_message);
                    emptyMessage.setVisibility(View.VISIBLE);
                    productRecyclerView.setVisibility(View.GONE);
                } else {
                    emptyMessage.setVisibility(View.GONE);
                    productRecyclerView.setVisibility(View.VISIBLE);
                    myProductAdapter.updateProducts(myProducts);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                emptyMessage.setText(R.string.error_loading_products);
                emptyMessage.setVisibility(View.VISIBLE);
                productRecyclerView.setVisibility(View.GONE);
            }
        });
    }
}
