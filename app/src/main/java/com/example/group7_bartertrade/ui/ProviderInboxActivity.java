package com.example.group7_bartertrade.ui;


import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.group7_bartertrade.R;
import com.example.group7_bartertrade.core.Offer;
import com.example.group7_bartertrade.core.Product;
import com.example.group7_bartertrade.util.OfferAdapter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class ProviderInboxActivity extends AppCompatActivity {

    private final DatabaseReference inboxRef = FirebaseDatabase.getInstance().getReference("BarterTrader/offers");
    private final List<Offer> offers = new ArrayList<>();
    private OfferAdapter adapter;
    TextView message;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.inbox);

        RecyclerView offersList = findViewById(R.id.offers_list);

        // Initialize the adapter field instead of creating a local variable
        adapter = new OfferAdapter(this, offers);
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

        inboxRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Offer> newOffers = new ArrayList<>();  // Create a new list instead of modifying existing one

                for (DataSnapshot offerSnapshot : snapshot.getChildren()) {
                    DataSnapshot providerSnapshot = offerSnapshot.child("providerProduct");
                    DataSnapshot receiverSnapshot = offerSnapshot.child("receiverProduct");
                    DataSnapshot idSnapshot = offerSnapshot.child("id");

                    String providerUserID = providerSnapshot.child("userID").getValue(String.class);
                    if (providerUserID != null && providerUserID.equals(currentUserID)) {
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

                        String offerID = idSnapshot.getValue(String.class);
                        String status = offerSnapshot.child("status").getValue(String.class);
                        Offer offer = new Offer(receiverProduct, providerProduct, offerID);
                        offer.setStatus(status);
                        newOffers.add(offer);
                    }
                }

                adapter.updateList(newOffers);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ProviderInboxActivity.this, "Failed to retrieve offers", Toast.LENGTH_SHORT).show();
            }
        });
    }
}