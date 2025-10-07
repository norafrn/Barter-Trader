package com.example.group7_bartertrade.ui;

import static com.example.group7_bartertrade.firebase.FirebaseCRUD.FIREBASE_DATABASE_URL;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.widget.Toolbar;


import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import androidx.recyclerview.widget.RecyclerView;

import com.example.group7_bartertrade.R;
import com.example.group7_bartertrade.core.Chat;

import com.example.group7_bartertrade.util.ChatAdapter;
import com.firebase.ui.database.FirebaseRecyclerOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;


public class DirectMessageActivity extends AppCompatActivity {
  private RecyclerView chatRecyclerView;
  private ChatAdapter chatAdapter;
  private EditText chatMessageET;
  private Button chatSendBtn;
  Toolbar toolbar;


  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    EdgeToEdge.enable(this);
    setContentView(R.layout.activity_direct_message);
    ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
      Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
      v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
      return insets;
    });

    toolbar = findViewById(R.id.toolbar);
    setSupportActionBar(toolbar);

    getSupportActionBar().setDisplayHomeAsUpEnabled(true);
    getSupportActionBar().setDisplayShowHomeEnabled(true);

    init();
    getChatMessages();
    setListeners();
  }

  /**
   * Sets up listeners for send button
   */
  private void setListeners() {
    chatSendBtn.setOnClickListener(view -> sendMessage());
    toolbar.setNavigationOnClickListener(view ->chatPage());
  }

  private void chatPage() {
    String userID = FirebaseAuth.getInstance().getUid();
    Intent intent = new Intent(DirectMessageActivity.this, ChatsActivity.class);
    intent.putExtra("userID",userID);
    startActivity(intent);
  }


  /**
   * Initializes the views for DirectMessageActivity
   */
  private void init() {
    chatRecyclerView = findViewById(R.id.chatRecyclerView);
    chatMessageET = findViewById(R.id.chatMessageET);
    chatSendBtn = findViewById(R.id.chatSendBtn);
  }


  /**
   * Method retrieves the ID of the the provider and receiver passed through intent
   * in either Provider/Receiver Inbox Activity.
   * @return The database path to the individual chat in format of "providerID-receiverID"
   */
  String getChatPath(){
    return getIntent().getStringExtra("providerID") + "-" +
    getIntent().getStringExtra("receiverID");
  }

  String getProviderIDPath(){
    return getIntent().getStringExtra("providerID");
  }

  String getReceiverIDPath(){
    return getIntent().getStringExtra("receiverID");
  }


  /**
   * Method uses a query to find the path to the Message node of the individual chat
      which holds the chats between two users. It then uses the adapter to load the individual chat
   and the recycler view to display the whole chat
   */
  private void getChatMessages() {
    final FirebaseRecyclerOptions<Chat> options = new FirebaseRecyclerOptions.Builder<Chat>()
            .setQuery(FirebaseDatabase.getInstance(FIREBASE_DATABASE_URL)
                    .getReference("BarterTrader")
                    .child("Chats")
                    .child(getChatPath())
                    .child("Message"), Chat.class)
            .build();
    chatAdapter = new ChatAdapter(options);
    chatRecyclerView.setAdapter(chatAdapter);
  }



  /**
   * Method performs the send functionality in a chat session.
   * It sends a Chat object to database path BarterTrader/Chats/usersPaths
   * where the "providerID", "receiverID", and "Message" are on the same level.
   */
  void sendMessage() {
    final String chatMessage = chatMessageET.getText().toString();
    FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
    String senderID = currentUser.getUid();

    String time = new SimpleDateFormat("hh:mm aa", Locale.getDefault()).format(new Date());
    Chat chatMessageObj = new Chat(senderID, chatMessage, time);

    FirebaseDatabase.getInstance(FIREBASE_DATABASE_URL)
            .getReference("BarterTrader")
            .child("Chats")
            .child(getChatPath())
            .child("Message")
            .push()
            .setValue(chatMessageObj)
            .addOnSuccessListener(unused -> chatMessageET.setText(""))
            .addOnFailureListener(e ->
                    Toast.makeText(DirectMessageActivity.this,
                                    getString(R.string.INVALID_FORMAT),
                                    Toast.LENGTH_SHORT)
                            .show());

    FirebaseDatabase.getInstance(FIREBASE_DATABASE_URL)
            .getReference("BarterTrader")
            .child("Chats")
            .child(getChatPath())
            .child("providerID")
            .setValue(getProviderIDPath());

    FirebaseDatabase.getInstance(FIREBASE_DATABASE_URL)
            .getReference("BarterTrader")
            .child("Chats")
            .child(getChatPath())
            .child("receiverID")
            .setValue(getReceiverIDPath());
  }



  @Override
  protected void onStart() {
    super.onStart();
    chatAdapter.startListening();
  }

  @Override
  protected void onStop() {
    super.onStop();
    chatAdapter.stopListening();
  }
}