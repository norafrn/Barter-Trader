package com.example.group7_bartertrade.ui;

import android.content.Intent;
import android.location.Address;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.group7_bartertrade.R;
import com.example.group7_bartertrade.maps.Locator;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

public class DashboardActivity extends AppCompatActivity {
  private static final String ROLE_RECEIVER = "Receiver";
  private DatabaseReference dbRef;
  private int layout;
  private String email;
  private String role;
  Double latitude;
  Double longitude;

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    email = getIntent().getStringExtra("email");
    connectToDatabase(email);
    // Display toast message declaring successful Dashboard loading
    Toast.makeText(this, "Dashboard loaded successfully", Toast.LENGTH_SHORT).show();
  }

  private void connectToDatabase(String email) {
    FirebaseDatabase database = FirebaseDatabase.getInstance(getString(R.string.DATABASE_URL));
    dbRef = database.getReference("BarterTrader");
    setRoleListener(email);
  }

  private void setRoleListener(String email) {
    Query query = dbRef.child("users").orderByChild("email").equalTo(email);
    query.addListenerForSingleValueEvent(new ValueEventListener() {
      @Override
      public void onDataChange(DataSnapshot dataSnapshot) {
        role = null;
        for (DataSnapshot userSnapshot : dataSnapshot.getChildren()) {
          role = userSnapshot.child("role").getValue(String.class);

         if (userSnapshot.child("location").exists()){
              latitude = userSnapshot.child("location").child("latitude").getValue(Double.class);
              longitude = userSnapshot.child("location").child("longitude").getValue(Double.class);
          }

          break; // Assuming only one user per email
        }
        if (role != null && role.equalsIgnoreCase(ROLE_RECEIVER)) {
          layout = R.layout.receiver_dash;
        } else {
          layout = R.layout.provider_dash;
        }
        updateLayout();
      }

      @Override
      public void onCancelled(DatabaseError databaseError) {
        // Error handling can be added here if needed
      }
    });
  }

  private void updateLayout() {
    setContentView(layout);

      try {
        Address address = Locator.getAddress(this);
        TextView userDashLoc = findViewById(R.id.userDashLoc);
        String locInfo = "Showing near: " + address.getLocality() + ", " + address.getCountryName();
        userDashLoc.setText(locInfo);

//        TextView countryName = findViewById(R.id.countryName);
//        countryName.setText(address.getCountryName());
      }

      catch (Exception e) {
        e.printStackTrace();
      }



      Button chatsButton = findViewById(R.id.chatBtn);
      String userID = FirebaseAuth.getInstance().getUid();
      if (chatsButton!=null){
        chatsButton.setOnClickListener(v -> {

          Intent intent = new Intent(DashboardActivity.this, ChatsActivity.class);
          intent.putExtra("userID",userID);
          startActivity(intent);
        });
      }


    Button resetButton = findViewById(R.id.resetBtn);
    if (resetButton != null) {
      resetButton.setOnClickListener(v -> {
        Intent intent = new Intent(DashboardActivity.this, ResetPasswordActivity.class);
        startActivity(intent);
      });
    }

    Button settingsButton = findViewById(R.id.settingsBtn);
    if (settingsButton != null) {
      settingsButton.setOnClickListener(v -> {
        Intent intent = new Intent(DashboardActivity.this, SettingsActivity.class);
        startActivity(intent);
      });
    }

    Button postProductButton = findViewById(R.id.postProductBtn);
    if (postProductButton != null) {
      postProductButton.setOnClickListener(v -> {
        Intent intent = new Intent(DashboardActivity.this, ListProductActivity.class);
        startActivity(intent);
      });
    }

    Button searchButton = findViewById(R.id.findProducts);
    if (searchButton != null) {
      searchButton.setOnClickListener(v -> {
        Intent intent = new Intent(DashboardActivity.this, SearchProductActivity.class);
        startActivity(intent);
      });
    }

    Button myProductsButton = findViewById(R.id.myProducts);
    if (myProductsButton != null) {
      myProductsButton.setOnClickListener(v -> {
        Intent intent = new Intent(DashboardActivity.this, MyProductsActivity.class);
        startActivity(intent);

      });
    }


    Button offersButton = findViewById(R.id.offers_button);
    if (offersButton != null) {
      offersButton.setOnClickListener(v -> {
        Intent intent;
        if (ROLE_RECEIVER.equalsIgnoreCase(role)) {
          intent = new Intent(DashboardActivity.this,ReceiverInboxActivity.class);
        }
        else {
          intent = new Intent(DashboardActivity.this, ProviderInboxActivity.class);
        }
        intent.putExtra("email", email);
        startActivity(intent);
      });
    }
  }
}
