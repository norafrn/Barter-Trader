package com.example.group7_bartertrade.core;

import com.example.group7_bartertrade.firebase.FirebaseCRUD;

public class Chat {
  private String senderID;
  private String chatMessage;
  private String msgSentAt;

  /**
   *
   */
  public Chat() {
  }


  /**
   * @param senderID
   * @param chatMessage
   * @param msgSentAt
   */
  public Chat(String senderID, String chatMessage, String msgSentAt) {
    this.senderID = senderID;
    this.chatMessage = chatMessage;
    this.msgSentAt = msgSentAt;

  }

  /**
   * @return
   */
  public String getSenderID() {
    return senderID;
  }

  /**
   * @return
   */
  public String getChatMessage() {
    return chatMessage;
  }

  /**
   * @return
   */
  public String getMsgSentAt() {
    return msgSentAt;
  }

  /**
   * Method retrieves the name of a user from the database using the FirebaseCRUD to perform
   * the search, and uses an interface to store the result of the snapshot for the name.
   * @param id A userID for finding the name
   * @param listener An interface for storing our name.
   */
  public void findUserNameFromID(String id, FirebaseCRUD.OnUserNameRetrievedListener listener) {
    FirebaseCRUD firebaseCRUD = new FirebaseCRUD();
    firebaseCRUD.getUserName(id, listener);
  }

}