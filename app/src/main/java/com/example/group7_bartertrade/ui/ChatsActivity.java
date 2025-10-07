package com.example.group7_bartertrade.ui;

import static com.example.group7_bartertrade.firebase.FirebaseCRUD.FIREBASE_DATABASE_URL;

import android.os.Bundle;
import android.util.Log;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.group7_bartertrade.R;
import com.example.group7_bartertrade.core.Chat;
import com.example.group7_bartertrade.util.messagePreviewAdapter;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class ChatsActivity extends AppCompatActivity {
    private RecyclerView previewRecyclerView;
    private messagePreviewAdapter previewAdapter;
    private String userIDPath;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_chats);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        previewRecyclerView = findViewById(R.id.messageList);
        previewRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        getUserLastMessages(getUserIDPath());
    }

    public String getUserIDPath(){
        userIDPath = getIntent().getStringExtra("userID");
        return userIDPath;
    }

    /**
     * Fetch messages where the user is the sender (senderID matches userIDPath).
     */
    private void getUserLastMessages(String userId) {
        if (userId == null || userId.isEmpty()) {
            Log.e("ChatsActivity", "UserID is null or empty");
            return;
        }

        DatabaseReference chatsRef = FirebaseDatabase.getInstance(FIREBASE_DATABASE_URL)
                .getReference("BarterTrader").child("Chats");

        List<Chat> chatList = new ArrayList<>();

        chatsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Log.d("ChatsActivity", "Snapshot exists: " + snapshot.exists());
                if (!snapshot.exists()) {
                    Log.e("ChatsActivity", "No data found in Chats node");
                    return;
                }

                for (DataSnapshot chatSnapshot : snapshot.getChildren()) {
                    String chatKey = chatSnapshot.getKey();
                    Log.d("ChatsActivity", "Chat key: " + chatKey);

                    DataSnapshot messageSnapshot = chatSnapshot.child("Message");
                    if (!messageSnapshot.exists()) {
                        Log.e("ChatsActivity", "No messages found for chat: " + chatKey);
                        continue;
                    }

                    /**
                     * Doing a query to find the last message under "Message" Node
                     * And store its values.
                     */
                    DatabaseReference messageRef = messageSnapshot.getRef();
                    messageRef.orderByKey().limitToLast(1).addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot lastMessageSnapshot) {
                            for (DataSnapshot message : lastMessageSnapshot.getChildren()) {
                                String chatMessage = message.child("chatMessage").getValue(String.class);
                                String msgSentAt = message.child("msgSentAt").getValue(String.class);
                                String senderID = message.child("senderID").getValue(String.class);

                                Log.d("ChatsActivity", "Message data - chatMessage: " + chatMessage +
                                        ", msgSentAt: " + msgSentAt + ", senderID: " + senderID);

                                if (chatMessage == null || msgSentAt == null || senderID == null) {
                                    Log.e("ChatsActivity", "Incomplete message data");
                                    continue;
                                }

                                /**
                                 * Here we check if our current user matches the ids of any
                                 * senderID in the messages node.
                                 *
                                 * If matches we have the right chat, and then we assign the other
                                 * UserID to the opposite ID because we need the other user.
                                 */
                                if (userId.equals(senderID)) {
                                    String providerID = chatSnapshot.child("providerID").getValue(String.class);
                                    String receiverID = chatSnapshot.child("receiverID").getValue(String.class);

                                    if (providerID == null || receiverID == null) {
                                        Log.e("ChatsActivity", "Missing providerID or receiverID for chat: " + chatKey);
                                        continue;
                                    }

                                    String otherID;
                                    if (userId.equals(providerID)){
                                        otherID = receiverID;
                                    }
                                    else{
                                        otherID = providerID;
                                    }

                                    Chat chat = new Chat(otherID, chatMessage, msgSentAt);
                                    chatList.add(chat);
                                }
                            }
                                setupRecyclerView(chatList);
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {
                            Log.e("ChatsActivity", "Error querying last message: " + error.getMessage());
                        }
                    });
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("ChatsActivity", "Error reading chats: " + error.getMessage());
            }
        });
    }

    /**
     * Method sets the content using the adapter, and puts the adapter in the recyclerView.
     * Uses our pre-existing layout from messagePreviewAdapter.java
     */
        private void setupRecyclerView(List<Chat> chatList) {
        previewAdapter = new messagePreviewAdapter(chatList);
        previewRecyclerView.setAdapter(previewAdapter);

    }


}
