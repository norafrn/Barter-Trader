package com.example.group7_bartertrade.ui;


import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.group7_bartertrade.R;
import com.example.group7_bartertrade.core.Offer;
import com.example.group7_bartertrade.core.Product;
import com.example.group7_bartertrade.util.ReceiverAdapter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class ReceiverInboxActivity extends AppCompatActivity {

  private final DatabaseReference inboxRef = FirebaseDatabase.getInstance().getReference("BarterTrader/offers");
  private final List<Offer> offers = new ArrayList<>();
  private ReceiverAdapter adapter;

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    EdgeToEdge.enable(this);
    setContentView(R.layout.inbox);

    RecyclerView offersList = findViewById(R.id.offers_list);

    // Initialize the adapter field instead of creating a local variable
    adapter = new ReceiverAdapter(this, offers);
    offersList.setLayoutManager(new LinearLayoutManager(this));
    offersList.setAdapter(adapter);

    Button backButton = findViewById(R.id.inbox_back_button);
    backButton.setOnClickListener(view -> finish());

    retrieveOffers();
  }

  /**
   *
   */
  private void retrieveOffers() {
    String currentUserID = FirebaseAuth.getInstance().getCurrentUser().getUid();
    Log.d("ReceiverInbox", "Current user ID: " + currentUserID);

    inboxRef.addValueEventListener(new ValueEventListener() {
      @Override
      public void onDataChange(@NonNull DataSnapshot snapshot) {
        List<Offer> newOffers = new ArrayList<>();
        Log.d("ReceiverInbox", "Number of total offers in database: " + snapshot.getChildrenCount());

        for (DataSnapshot offerSnapshot : snapshot.getChildren()) {
          DataSnapshot providerSnapshot = offerSnapshot.child("providerProduct");
          DataSnapshot receiverSnapshot = offerSnapshot.child("receiverProduct");
          DataSnapshot idSnapshot = offerSnapshot.child("id");

          String receiverUserID = receiverSnapshot.child("userID").getValue(String.class);
          Log.d("ReceiverInbox", "Checking offer: " + offerSnapshot.getKey() +
                  " | Receiver ID: " + receiverUserID);

          if (receiverUserID != null && receiverUserID.equals(currentUserID)) {
            Log.d("ReceiverInbox", "Found matching offer: " + offerSnapshot.getKey());
            Product providerProduct = new Product(
                    providerSnapshot.child("name").getValue(String.class),
                    providerSnapshot.child("category").getValue(String.class),
                    providerSnapshot.child("condition").getValue(String.class),
                    providerSnapshot.child("description").getValue(String.class),
                    providerSnapshot.child("userID").getValue(String.class)
            );

            Product receiverProduct = new Product(
                    receiverSnapshot.child("name").getValue(String.class),
                    receiverSnapshot.child("category").getValue(String.class),
                    receiverSnapshot.child("condition").getValue(String.class),
                    receiverSnapshot.child("description").getValue(String.class),
                    receiverSnapshot.child("userID").getValue(String.class)
            );

            String status = offerSnapshot.child("status").getValue(String.class);
            String offerID = idSnapshot.getValue(String.class);
            Offer offer = new Offer(receiverProduct, providerProduct, offerID);
            offer.setStatus(status);
            newOffers.add(offer);
            Log.d("ReceiverInbox", "Current size of newOffers: " + newOffers.size());
          }
        }

        Log.d("ReceiverInbox", "Final number of offers found: " + newOffers.size());
        adapter.updateList(newOffers);
      }

      @Override
      public void onCancelled(@NonNull DatabaseError error) {
        Log.e("ReceiverInbox", "Database error: " + error.getMessage());
        Toast.makeText(ReceiverInboxActivity.this, "Failed to retrieve offers", Toast.LENGTH_SHORT).show();
      }
    });
  }

}