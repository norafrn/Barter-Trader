package com.example.group7_bartertrade.ui;

import android.content.Intent;
import android.location.Location;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.Serializable;
import java.util.UUID;

import com.example.group7_bartertrade.R;
import com.example.group7_bartertrade.core.Offer;
import com.example.group7_bartertrade.core.Product;
import com.example.group7_bartertrade.firebase.FirebaseCRUD;
import com.example.group7_bartertrade.maps.Locator;
import com.example.group7_bartertrade.util.Validator;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class offerAnExchangeActivity extends AppCompatActivity implements Serializable, View.OnClickListener{
  private Product providerProduct;
  private Product receiverProduct;
  private FirebaseAuth mAuth;
  private FirebaseCRUD firebaseCRUD;
  Validator validator;

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    EdgeToEdge.enable(this);
    setContentView(R.layout.offerexchange_activity);
    ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
      Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
      v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
      return insets;
    });
    firebaseCRUD = new FirebaseCRUD();
    mAuth = new FirebaseCRUD().getmAuth();
    validator = new Validator();

    Button productSubmit = findViewById(R.id.submitBtn);
    providerProduct = (Product) getIntent().getSerializableExtra("PROVIDER PRODUCT");
    productSubmit.setOnClickListener(this);

  }
  public void onClick(View view) {
    // Access views of all fields
    EditText productName = findViewById(R.id.nameField);
    Spinner productCategory = findViewById(R.id.categoryField);
    Spinner productCondition = findViewById(R.id.conditionField);
    EditText productDescription = findViewById(R.id.descriptionField);

    // Extract values from views and spinners
    String name = productName.getText().toString();
    String category = productCategory.getSelectedItem().toString();
    String condition = productCondition.getSelectedItem().toString();
    String description = productDescription.getText().toString();

    // Initialize empty error msgs for each field
    String nameMsg = "";
    String categoryMsg = "";
    String conditionMsg = "";
    String descriptionMsg = "";
    String successMsg = "Offer submitted successfully";

    // Store product if valid and display success msg
    if (validator.validateForm(name, category, condition, description)) {
      checkExistingOffers(name, offers -> {
        if (!offers.isEmpty()) {
          // An offer already exists, inform the user.
          Toast.makeText(this, "You have already offered a product with this name.", Toast.LENGTH_LONG).show();
        } else {
          Location userLoc = Locator.getLocation(this);
          String userID = mAuth.getCurrentUser().getUid();
          String offerID = UUID.randomUUID().toString();
          receiverProduct = new Product(name, category, condition, description, userID, userLoc);
          Offer offer = new Offer(receiverProduct, providerProduct, offerID);
          firebaseCRUD.writeToOfferDatabase(offerID, offer);
          Toast toast = Toast.makeText(this, successMsg, Toast.LENGTH_LONG);
          toast.show();
          try {
            Thread.sleep(500);
          } catch (InterruptedException e) {
            throw new RuntimeException(e);
          }
          Intent intent = new Intent(offerAnExchangeActivity.this, ReceiverInboxActivity.class);
          startActivity(intent);
        }
      });
    } else {
      // Validation error handling...
      if (!validator.validateProductName(name)) {
        nameMsg = getString(R.string.INVALID_PRODUCT_NAME);
      } else if (!validator.validateProductNameLength(name)) {
        nameMsg = getString(R.string.SHORT_PRODUCT_NANE);
      }

      if (!validator.validateProductCategory(category)) {
        categoryMsg = getString(R.string.INVALID_PRODUCT_CATEGORY);
      }

      if (!validator.validateProductCondition(condition)) {
        conditionMsg = getString(R.string.INVALID_PRODUCT_CONDITION);
      }
      if (!validator.validateProductDescription(description)) {
        descriptionMsg = getString(R.string.INVALID_PRODUCT_DESCRIPTION);
      } else if (!validator.validateProductDescriptionLength(description)) {
        descriptionMsg = getString(R.string.SHORT_PRODUCT_DESCRIPTION);
      }
      displayMsg(nameMsg, findViewById(R.id.invalidName2));
      displayMsg(categoryMsg, findViewById(R.id.invalidCategory2));
      displayMsg(conditionMsg, findViewById(R.id.invalidCondition2));
      displayMsg(descriptionMsg, findViewById(R.id.invalidDescription2));
    }
  }

  /**
   *
   * @param msg
   * @param errorField
   * displays an error message for incorrect input
   */
  protected void displayMsg(String msg, TextView errorField) {
    errorField.setText(msg);
    errorField.setVisibility(View.VISIBLE);
  }

  /**
   *
   * @param productName
   * @param listener
   * checks if there is already an existing offer with the same name from the same user
   */
  private void checkExistingOffers(String productName, OnOffersCheckedListener listener) {
    FirebaseDatabase.getInstance().getReference("BarterTrader/offers")
            .addListenerForSingleValueEvent(new ValueEventListener() {
              @Override
              public void onDataChange(DataSnapshot dataSnapshot) {
                List<Integer> offers = new ArrayList<>();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                  String receiverProductName = snapshot.child("receiverProduct/name").getValue(String.class);
                  String receiverID = snapshot.child("receiverProduct/userID").getValue(String.class);
                  String myID = mAuth.getUid();
                  if (receiverProductName != null && receiverProductName.equals(productName)
                    && myID.equals(receiverID)) {
                      offers.add(1);
                   }

                }
                listener.onOffersChecked(offers);
              }

              @Override
              public void onCancelled(DatabaseError databaseError) {
                // Handle the error here, e.g., show a toast
                Toast.makeText(offerAnExchangeActivity.this, "Error checking offers: " + databaseError.getMessage(), Toast.LENGTH_LONG).show();
              }
            });
  }

  /**
   * Interface for handling the list of checked offers
   */
  interface OnOffersCheckedListener {
    void onOffersChecked(List<Integer> offers);
  }
}