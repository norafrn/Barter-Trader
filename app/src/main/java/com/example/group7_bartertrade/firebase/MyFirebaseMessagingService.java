package com.example.group7_bartertrade.firebase;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageManager;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import com.example.group7_bartertrade.R;
import com.example.group7_bartertrade.core.Product;
import com.example.group7_bartertrade.ui.ProductNotificationActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import java.util.Map;

public class MyFirebaseMessagingService extends FirebaseMessagingService {

  @Override
  public void onCreate() {
    super.onCreate();
    createNotificationChannel();
  }

  private void createNotificationChannel() {
    NotificationChannel channel = new NotificationChannel(
            "barter_trade_channel",
            "Barter Trade Notifications",
            NotificationManager.IMPORTANCE_DEFAULT
    );
    channel.setDescription("Notifications for new products matching preferences");

    NotificationManager notificationManager =
            getSystemService(NotificationManager.class);
    notificationManager.createNotificationChannel(channel);
  }

  @Override
  public void onMessageReceived(RemoteMessage message) {
    String type = message.getData().get("type");
    if ("product".equals(type)) {
      Product product = parseProduct(message.getData());
      sendNotificationToUser(product);
    }
  }

  private void sendNotificationToUser(Product product) {
    Intent intent = new Intent(this, ProductNotificationActivity.class);
    intent.putExtra("title", product);

    PendingIntent pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_ONE_SHOT | PendingIntent.FLAG_IMMUTABLE
    );

    NotificationCompat.Builder builder = new NotificationCompat.Builder(
            this, "barter_trade_channel")
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("New Product Alert!")
            .setContentText("New " + product.getCategory() + " available nearby: "
                    + product.getName())
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent);

    NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);

    if (ActivityCompat.checkSelfPermission(this,
            android.Manifest.permission.POST_NOTIFICATIONS)
            == PackageManager.PERMISSION_GRANTED) {
      notificationManager.notify(
              (int) System.currentTimeMillis(),
              builder.build()
      );
    }
  }

  @Override
  public void onNewToken(String token) {
    super.onNewToken(token);

    // Get current user
    FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
    if (user != null) {
      // Update token in database
      FirebaseDatabase.getInstance()
              .getReference("BarterTrader/users")
              .child(user.getUid())
              .child("fcmToken")
              .setValue(token);
    }
  }

  private Product parseProduct(Map<String, String> data) {
    return new Product(
            data.get("name"),
            data.get("category"),
            data.get("condition"),
            data.get("description"),
            data.get("userID")
    );
  }
}