package com.example.group7_bartertrade.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import com.example.group7_bartertrade.R;
import com.example.group7_bartertrade.core.Product;

import androidx.appcompat.app.AppCompatActivity;

public class ProductNotificationActivity extends AppCompatActivity implements View.OnClickListener {

  private TextView title;
  private TextView productName;
  private TextView category;
  private Intent intent;

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.product_notification);
    init();
    setData();
    buildIntent();
  }

  @Override
  public void onClick(View v) {
    startActivity(intent);
  }

  private void init() {
    //binding the views with the variables
    title = findViewById(R.id.title);
    productName = findViewById(R.id.product_name);
    category = findViewById(R.id.category);
  }

  private void setData() {
    //whatever data is received in the push notification, the variables are being set to that
    final Bundle extras = getIntent().getExtras();
    final Product product = extras.getSerializable("title", Product.class);

    this.title.setText(R.string.PRODUCT_NOTIFICATION_TITLE);
    this.productName.setText(product.getName());
    this.category.setText(product.getCategory());
  }

  private void buildIntent() {
    final Bundle extras = getIntent().getExtras();
    final Product product = extras.getSerializable("title", Product.class);
    intent = new Intent(this, ProductDetails.class);

    intent.putExtra("name", product.getName());
    intent.putExtra("condition", product.getCondition());
    intent.putExtra("category", product.getCategory());
    intent.putExtra("description", product.getDescription());
    intent.putExtra("userID", product.getUserID());
  }

}