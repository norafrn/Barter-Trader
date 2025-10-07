package com.example.group7_bartertrade.firebase;


import androidx.annotation.NonNull;

import com.example.group7_bartertrade.core.Offer;
import com.example.group7_bartertrade.core.Product;
import com.example.group7_bartertrade.core.User;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class FirebaseCRUD {
  private DatabaseReference dbRef;
  private final FirebaseAuth mAuth;
  public static final String FIREBASE_DATABASE_URL =
          "https://group7bartertrade-default-rtdb.firebaseio.com/";


  public FirebaseCRUD (){
    connectToDatabase();
    mAuth = FirebaseAuth.getInstance();
  }

  public FirebaseAuth getmAuth(){
    return mAuth;
  }

  public void connectToDatabase(){
    FirebaseDatabase database = FirebaseDatabase.getInstance(FIREBASE_DATABASE_URL);
    dbRef = database.getReference("BarterTrader");
  }

  public Task<Void> writeToUserDatabase(String userID, User user){
    return dbRef.child("users").child(userID).setValue(user);
  }

  public void writeToProductDatabase(String productID, Product product){
    dbRef.child("products").child(productID).setValue(product);
  }

  public void writeToOfferDatabase(String offerID, Offer offer){
    dbRef.child("offers").child(offerID).setValue(offer);
  }

  public void getUserName(String userId, final OnUserNameRetrievedListener listener) {
    DatabaseReference userRef = FirebaseDatabase.getInstance()
            .getReference("BarterTrader")
            .child("users")
            .child(userId)
            .child("name");

    userRef.addListenerForSingleValueEvent(new ValueEventListener() {
      @Override
      public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
        if (dataSnapshot.exists()) {
          String userName = dataSnapshot.getValue(String.class);
          listener.onUserNameRetrieved(userName);
        } else {
          listener.onError("User not found");
        }
      }

      @Override
      public void onCancelled(@NonNull DatabaseError databaseError) {
        listener.onError(databaseError.getMessage());
      }
    });
  }


  public interface OnUserNameRetrievedListener {
    void onUserNameRetrieved(String userName);
    void onError(String errorMessage);
  }

}