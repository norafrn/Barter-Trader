package com.example.group7_bartertrade.util;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.firebase.ui.database.FirebaseRecyclerAdapter;
import com.firebase.ui.database.FirebaseRecyclerOptions;
import com.example.group7_bartertrade.R;
import com.example.group7_bartertrade.core.Chat;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class ChatAdapter extends FirebaseRecyclerAdapter<Chat, ChatAdapter.ChatViewHolder> {
  private DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("BarterTrader/users");
  /**
   * Initialize a {@link RecyclerView.Adapter} that listens to a Firebase query. See
   * {@link FirebaseRecyclerOptions} for configuration options.
   *
   * @param options
   */
  public ChatAdapter(@NonNull FirebaseRecyclerOptions<Chat> options) {
    super(options);
  }

  /**
   *  Inflates the item_chat.xml file
   * @param parent   The ViewGroup into which the new View will be added after it is bound to
   *                 an adapter position.
   * @param viewType The view type of the new View.
   * @return
   */
  @NonNull
  @Override
  public ChatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
//        inflates the item chat
    final View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_chat, parent, false);
    return new ChatViewHolder(view);
  }

  /**
   *
   * @param holder
   * @param position
   * @param chat the model object containing the data that should be used to populate the view.
   */
  @Override
  protected void onBindViewHolder(@NonNull ChatViewHolder holder, int position, @NonNull Chat chat) {

    String currentUserID = FirebaseAuth.getInstance().getCurrentUser().getUid();

    //

//        if the user is logged into the app, the session username is equal to the chat message username,
    if (currentUserID.equals(chat.getSenderID())) {
      holder.anyUserLL.setVisibility(View.GONE);
      holder.currentUserLL.setVisibility(View.VISIBLE);
      holder.currentUserMessageTV.setText(chat.getChatMessage());
      holder.currentUserTimeSent.setText(chat.getMsgSentAt());
      Log.d("ChatAdapter", "Time sent: " + chat.getMsgSentAt());


      userRef.child(currentUserID).addListenerForSingleValueEvent(new ValueEventListener() {
        @Override
        public void onDataChange(@NonNull DataSnapshot snapshot) {
          if (snapshot.exists()) {
            String name = snapshot.child("name").getValue(String.class);
            holder.currentUserNameTV.setText(name);
          }
        }

        @Override
        public void onCancelled(@NonNull DatabaseError error) {
          Log.e("FirebaseError", "Failed to fetch user name: " + error.getMessage());
        }
      });

    } else {
//
      holder.currentUserLL.setVisibility(View.GONE);
      holder.anyUserLL.setVisibility(View.VISIBLE);
      holder.anyUserTimeSent.setText(chat.getMsgSentAt());
      Log.d("ChatAdapter", "Time sent: " + chat.getMsgSentAt());


      holder.anyUserMessageTV.setText(chat.getChatMessage());

      userRef.child(chat.getSenderID()).addListenerForSingleValueEvent(new ValueEventListener() {
        @Override
        public void onDataChange(@NonNull DataSnapshot snapshot) {
          if (snapshot.exists()) {
            String name = snapshot.child("name").getValue(String.class);
            holder.anyUserNameTV.setText(name);
          }
        }

        @Override
        public void onCancelled(@NonNull DatabaseError error) {
          Log.e("FirebaseError", "Failed to fetch user name: " + error.getMessage());
        }
      });



    }
  }


  /**
   * contains all the ids of all of the layouts and ui elements from the recycler view
   */
  public static class ChatViewHolder extends RecyclerView.ViewHolder {
    private final LinearLayout anyUserLL;
    private final TextView anyUserNameTV;
    private final TextView anyUserMessageTV;
    private final TextView anyUserTimeSent;

    private final LinearLayout currentUserLL;
    private final TextView currentUserNameTV;
    private final TextView currentUserMessageTV;
    private final TextView currentUserTimeSent;


    /**
     * Initializing the UI elements using their IDs for the chat message layout
     * @param itemView
     */
    public ChatViewHolder(@NonNull View itemView) {
      super(itemView);
      anyUserLL = itemView.findViewById(R.id.anyUserLL);
      anyUserNameTV = itemView.findViewById(R.id.anyUserNameTV);
      anyUserMessageTV = itemView.findViewById(R.id.anyUserMessageTV);
      anyUserTimeSent = itemView.findViewById(R.id.anyUserTimeSent);

      currentUserLL = itemView.findViewById(R.id.currentUserLL);
      currentUserNameTV = itemView.findViewById(R.id.currentUserNameTV);
      currentUserMessageTV = itemView.findViewById(R.id.currentUserMessageTV);
      currentUserTimeSent = itemView.findViewById(R.id.currentUserTimeSent);


    }
  }
}