package com.example.group7_bartertrade.ui;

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

import com.example.group7_bartertrade.R;
import com.example.group7_bartertrade.core.Product;
import com.example.group7_bartertrade.firebase.FirebaseCRUD;
import com.example.group7_bartertrade.maps.Locator;
import com.example.group7_bartertrade.util.Validator;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.RemoteMessage;

import java.util.ArrayList;
import java.util.Random;
import java.util.UUID;

public class ListProductActivity extends AppCompatActivity implements View.OnClickListener {

  private FirebaseAuth mAuth;
  private FirebaseCRUD firebaseCRUD;
  private Validator validator;
  // Flag to indicate if we're in test mode
  private boolean isTestMode = false;

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    EdgeToEdge.enable(this);
    setContentView(R.layout.list_product);

    ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
      Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
      v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
      return insets;
    });

    firebaseCRUD = new FirebaseCRUD();
    mAuth = firebaseCRUD.getmAuth();
    validator = new Validator();

    // Check if we're running in a test
    isTestMode = getIntent().getBooleanExtra("isTest", false);

    Button backButton = findViewById(R.id.backButton);
    backButton.setOnClickListener(view -> finish());

    Button productSubmit = findViewById(R.id.submitBtn);
    productSubmit.setOnClickListener(this);

    clearErrorMessages();
  }

  private void clearErrorMessages() {
    TextView nameError = findViewById(R.id.invalidName);
    TextView categoryError = findViewById(R.id.invalidCategory);
    TextView conditionError = findViewById(R.id.invalidCondition);
    TextView descriptionError = findViewById(R.id.invalidDescription);

    nameError.setVisibility(View.INVISIBLE);
    categoryError.setVisibility(View.INVISIBLE);
    conditionError.setVisibility(View.INVISIBLE);
    descriptionError.setVisibility(View.INVISIBLE);
  }

  @Override
  public void onClick(View view) {
    clearErrorMessages();

    EditText productName = findViewById(R.id.nameField);
    Spinner productCategory = findViewById(R.id.categoryField);
    Spinner productCondition = findViewById(R.id.conditionField);
    EditText productDescription = findViewById(R.id.descriptionField);

    String name = productName.getText().toString().trim();
    String category = productCategory.getSelectedItem() != null ?
            productCategory.getSelectedItem().toString() : "";
    String condition = productCondition.getSelectedItem() != null ?
            productCondition.getSelectedItem().toString() : "";
    String description = productDescription.getText().toString().trim();

    if (validator.validateForm(name, category, condition, description)) {
      Location userLoc = Locator.getLocation(this);

      // Only try to get user ID if not in test mode
      String userID;
      if (isTestMode) {
        userID = "test_user_id";
      } else {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
          Toast.makeText(this, R.string.LOGIN_REQUIRED, Toast.LENGTH_LONG).show();
          return;
        }
        userID = currentUser.getUid();
      }

      String productID = UUID.randomUUID().toString();
      Product product = new Product(name, category, condition, description, userID, userLoc);

      if (!isTestMode) {
        firebaseCRUD.writeToProductDatabase(productID, product);
        sendPushNotifications(product);
      }

      Toast.makeText(this, R.string.PRODUCT_LISTING_SUCCESSFUL, Toast.LENGTH_LONG).show();
      finish();
    } else {
      if (!validator.validateProductName(name) || !validator.validateProductNameLength(name)) {
        displayError(R.id.invalidName, name.isEmpty() ?
                R.string.INVALID_PRODUCT_NAME : R.string.SHORT_PRODUCT_NANE);
      }

      if (!validator.validateProductCategory(category)) {
        displayError(R.id.invalidCategory, R.string.INVALID_PRODUCT_CATEGORY);
      }

      if (!validator.validateProductCondition(condition)) {
        displayError(R.id.invalidCondition, R.string.INVALID_PRODUCT_CONDITION);
      }

      if (!validator.validateProductDescription(description) ||
              !validator.validateProductDescriptionLength(description)) {
        displayError(R.id.invalidDescription, description.isEmpty() ?
                R.string.INVALID_PRODUCT_DESCRIPTION : R.string.SHORT_PRODUCT_DESCRIPTION);
      }
    }
  }

  private void sendPushNotifications(Product product) {
    DatabaseReference usersRef = FirebaseDatabase.getInstance()
            .getReference("BarterTrader/users");

    usersRef.get().addOnCompleteListener(task -> {
      if (task.isSuccessful()) {
        for (DataSnapshot userSnapshot : task.getResult().getChildren()) {
          ArrayList<String> preferredCategories = (ArrayList<String>)
                  userSnapshot.child("preferredCategories").getValue();
          Integer preferredRadius = userSnapshot.child("preferredRadius")
                  .getValue(Integer.class);
          String fcmToken = userSnapshot.child("fcmToken").getValue(String.class);

          if (preferredCategories == null || preferredRadius == null || fcmToken == null) {
            continue;
          }

          if (preferredCategories.contains(product.getCategory())) {
            Double userLat = userSnapshot.child("latitude").getValue(Double.class);
            Double userLng = userSnapshot.child("longitude").getValue(Double.class);

            if (userLat == null || userLng == null) {
              continue;
            }

            Location userLocation = new Location("");
            userLocation.setLatitude(userLat);
            userLocation.setLongitude(userLng);

            float distanceInMeters = product.getLocation().distanceTo(userLocation);
            float distanceInKm = distanceInMeters / 1000;

            if (distanceInKm <= preferredRadius) {
              sendFCMNotification(fcmToken, product);
            }
          }
        }
      }
    });
  }

  private void sendFCMNotification(String token, Product product) {
    FirebaseMessaging.getInstance().send(new RemoteMessage.Builder(token)
            .setMessageId(Integer.toString(new Random().nextInt()))
            .addData("type", "product")
            .addData("title", "New Product Alert!")
            .addData("body", "New " + product.getCategory() + ": " + product.getName())
            .addData("name", product.getName())
            .addData("category", product.getCategory())
            .addData("condition", product.getCondition())
            .addData("description", product.getDescription())
            .addData("userID", product.getUserID())
            .build());
  }

  private void displayError(int viewId, int messageId) {
    TextView errorField = findViewById(viewId);
    errorField.setText(messageId);
    errorField.setVisibility(View.VISIBLE);
  }

  // For testing purposes only
  protected void setTestMode(boolean testMode) {
    isTestMode = testMode;
  }
}