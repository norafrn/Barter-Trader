package com.example.group7_bartertrade.util;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.group7_bartertrade.R;
import com.example.group7_bartertrade.core.Chat;
import com.example.group7_bartertrade.firebase.FirebaseCRUD;


import java.util.List;

public class messagePreviewAdapter extends RecyclerView.Adapter<messagePreviewAdapter.ChatViewHolder> {

  private final List<Chat> chatList;

  public messagePreviewAdapter(List<Chat> chatList) {
    this.chatList = chatList;
  }

  @NonNull
  @Override
  public ChatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
    View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.chat_preview, parent, false);
    return new ChatViewHolder(view);
  }

  @Override
  public void onBindViewHolder(@NonNull ChatViewHolder holder, int position) {
    Chat chat = chatList.get(position);
    Log.d("ChatAdapter", "chatMessage: " + chat.getChatMessage() + ", msgSentAt: " + chat.getMsgSentAt() + ", senderID: " + chat.getSenderID());
    holder.chatMessage.setText(chat.getChatMessage());
    holder.timestamp.setText(chat.getMsgSentAt());
    chat.findUserNameFromID(chat.getSenderID(), new FirebaseCRUD.OnUserNameRetrievedListener() {
      @Override
      public void onUserNameRetrieved(String userName) {
        holder.name.setText(userName);
      }

      @Override
      public void onError(String errorMessage) {

      }
    });


  }

  @Override
  public int getItemCount() {
    return chatList.size();
  }

  public static class ChatViewHolder extends RecyclerView.ViewHolder {
    TextView chatMessage;
    TextView timestamp;
    TextView name;


    public ChatViewHolder(@NonNull View itemView) {
      super(itemView);
      chatMessage = itemView.findViewById(R.id.message);
      timestamp = itemView.findViewById(R.id.timestamp);
      name = itemView.findViewById(R.id.name);
    }
  }
}
