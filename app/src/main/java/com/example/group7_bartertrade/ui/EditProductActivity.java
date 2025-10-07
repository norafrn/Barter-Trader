package com.example.group7_bartertrade.ui;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.group7_bartertrade.R;
import com.example.group7_bartertrade.core.Product;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class EditProductActivity extends AppCompatActivity {
    private EditText editName, editDescription;
    private Spinner editCategory, editCondition;
    private DatabaseReference productRef;
    private String userID;

    /**
     * Called when the activity is created. Sets up the layout, initializes UI elements,
     * pre-fills the fields with existing product data, and sets up the save button logic.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.edit_product);


        productRef = FirebaseDatabase.getInstance().getReference("BarterTrader/products");

        editName = findViewById(R.id.editProductName);
        editCategory = findViewById(R.id.editProductCategory);
        editCondition = findViewById(R.id.editProductCondition);
        editDescription = findViewById(R.id.editProductDescription);
        Button saveButton = findViewById(R.id.saveProductButton);

        ArrayAdapter<CharSequence> categoryAdapter = ArrayAdapter.createFromResource(
                this, R.array.product_category, android.R.layout.simple_spinner_item);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        editCategory.setAdapter(categoryAdapter);

        ArrayAdapter<CharSequence> conditionAdapter = ArrayAdapter.createFromResource(
                this, R.array.product_condition, android.R.layout.simple_spinner_item);
        conditionAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        editCondition.setAdapter(conditionAdapter);

        String productName = getIntent().getStringExtra("name");
        String productCategory = getIntent().getStringExtra("category");
        String productCondition = getIntent().getStringExtra("condition");
        String productDescription = getIntent().getStringExtra("description");
        userID = getIntent().getStringExtra("userID");

        editName.setText(productName);
        editDescription.setText(productDescription);

        if (productCategory != null) {
            int categoryPosition = categoryAdapter.getPosition(productCategory);
            editCategory.setSelection(categoryPosition);
        }

        if (productCondition != null) {
            int conditionPosition = conditionAdapter.getPosition(productCondition);
            editCondition.setSelection(conditionPosition);
        }

        saveButton.setOnClickListener(v -> saveProductChanges());
    }

    /**
     * Saves the changes made to the product and updates the product in Firebase.
     * Also updates any offers referencing the old product name and user ID.
     * Once completed, it navigates back to the previous page.
     */
    private void saveProductChanges() {
        String newName = editName.getText().toString().trim();
        String newCategory = editCategory.getSelectedItem().toString();
        String newCondition = editCondition.getSelectedItem().toString();
        String newDescription = editDescription.getText().toString().trim();

        // Validate the inputs
        if (newName.isEmpty() || newCategory.equals("Select Category") ||
                newCondition.equals("Select Condition") || newDescription.isEmpty()) {
            Toast.makeText(this, "All fields must be filled", Toast.LENGTH_SHORT).show();
            return;
        }

        // Retrieve the Firebase key and old product name from the intent
        String productKey = getIntent().getStringExtra("productKey");
        String oldName = getIntent().getStringExtra("name"); // Old product name

        if (productKey == null || productKey.isEmpty() || oldName == null || oldName.isEmpty()) {
            Toast.makeText(this, "Invalid product data", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create a Product object with updated data
        Product updatedProduct = new Product(newName, newCategory, newCondition, newDescription, userID);

        // Update the product in Firebase
        productRef.child(productKey).setValue(updatedProduct)
                .addOnSuccessListener(aVoid -> {
                    // Update offers referencing the product
                    updateOffersWithNewProductDetails(oldName, newName, userID, () -> {
                        Toast.makeText(EditProductActivity.this, "Product and offers updated successfully", Toast.LENGTH_SHORT).show();
                        finish(); // Navigate back to the previous page
                    });
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(EditProductActivity.this, "Failed to update product", Toast.LENGTH_SHORT).show();
                });
    }

    /**
     * Updates any offers in Firebase that reference the old product name and user ID.
     * Updates the relevant fields in those offers to use the new product name.
     * Once completed, it calls the provided callback.
     *
     * @param oldName  The old name of the product.
     * @param newName  The new name of the product.
     * @param userID   The user ID of the product owner.
     * @param callback The callback to execute after the update is complete.
     */
    private void updateOffersWithNewProductDetails(String oldName, String newName, String userID, Runnable callback) {
        DatabaseReference offersRef = FirebaseDatabase.getInstance().getReference("BarterTrader/offers");

        // Query offers where the providerProduct matches the old name and user ID
        offersRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot offerSnapshot : snapshot.getChildren()) {
                    DataSnapshot providerSnapshot = offerSnapshot.child("providerProduct");

                    String providerProductName = providerSnapshot.child("name").getValue(String.class);
                    String providerUserID = providerSnapshot.child("userID").getValue(String.class);

                    // Check if the offer references the old product name and user ID
                    if (providerProductName != null && providerProductName.equals(oldName) &&
                            providerUserID != null && providerUserID.equals(userID)) {
                        // Update the product name in the offer
                        providerSnapshot.getRef().child("name").setValue(newName);
                    }
                }

                // Call the callback after updating all offers
                if (callback != null) {
                    callback.run();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(EditProductActivity.this, "Failed to update offers", Toast.LENGTH_SHORT).show();
            }
        });
    }
}