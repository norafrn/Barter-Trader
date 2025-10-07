package com.example.group7_bartertrade.ui;

import static android.app.PendingIntent.getActivity;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.location.Location;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;


import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.group7_bartertrade.R;
import com.example.group7_bartertrade.core.Product;
import com.example.group7_bartertrade.core.SerializableProduct;
import com.example.group7_bartertrade.maps.Locator;

import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;

public class ProductDetails extends AppCompatActivity implements Serializable{
  private Product product;

  /**
   * Sets up layout and functionality for Product Details Activity. We are
   * retrieving the specific product the user chose from searchProductActivity, and setting
   * up listener objects to direct to offerexchange page
   *
   */

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    EdgeToEdge.enable(this);
    setContentView(R.layout.product_details);
    ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
      Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
      v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
      return insets;
    });
    product = getProductDetails(getIntent());

    Button backButton = findViewById(R.id.backButtonProductDetail);
    backButton.setOnClickListener(view -> finish());

    Product product = getProductDetails(getIntent());
    displayProductFields(product);

    Button viewOnMapButton = findViewById(R.id.viewOnMap);
    viewOnMapButton.setOnClickListener(view -> showOnGoogleMap());

    Button offerExchange = findViewById(R.id.offerExchangeBtn);
    offerExchange.setOnClickListener(new View.OnClickListener() {
      @Override
      public void onClick(View v) {
        displayConfirmationPrompt();
      }
    });
  }


  private void showOnGoogleMap() {
    Intent mapIntent = new Intent(this, MapViewActivity.class);

    if (product.getLocation() != null) {
      ArrayList<SerializableProduct> serializableProducts = new ArrayList<>();
      serializableProducts.add(new SerializableProduct(
              product.getName(),
              product.getCategory(),
              product.getCondition(),
              product.getDescription(),
              product.getUserID(),
              product.getLocation().getLatitude(),
              product.getLocation().getLongitude()
      ));

      mapIntent.putExtra("PRODUCTS", serializableProducts);

      try {
        // Get city from product location if needed
        String city = Locator.getCity(product.getLocation(), this);
        mapIntent.putExtra("CITY", city);
      } catch (IOException e) {
        Log.e("ProductDetails", "Failed to fetch city", e);
      }

      startActivity(mapIntent);
    } else {
      Log.e("ProductDetails", "Product location is null!");
      Toast.makeText(this, "Location not available for this product", Toast.LENGTH_SHORT).show();
    }
  }

  /**
   * Retrieves product details from the Intent.
   *
   * @param intent Intent that has details for a specific product from the listings
   * @return Product
   */
  private Product getProductDetails(Intent intent) {
    String name = intent.getStringExtra("name");
    String condition = intent.getStringExtra("condition");
    String category = intent.getStringExtra("category");
    String description = intent.getStringExtra("description");
    String userID = intent.getStringExtra("userID");
    double latitude = intent.getDoubleExtra("latitude", Double.NaN);
    double longitude = intent.getDoubleExtra("longitude", Double.NaN);

    Product product = new Product(name, condition, category, description, userID);

    if (!Double.isNaN(latitude) && !Double.isNaN(longitude)) {
      Location location = new Location("");
      location.setLatitude(latitude);
      location.setLongitude(longitude);
      product.setLocation(location);
    }

    return product;
  }

  /**
   * Retrieves the placeholder ID's from the layout and calls sends the product details to
   * a helper method displayRenderLogic. Which will either display the fields for the product
   * (name, condition, etc), or the appropriate error messsage.
   */
  public void displayProductFields(Product product) {
    TextView nameField = findViewById(R.id.productName);
    TextView conditionField = findViewById(R.id.productCondition);
    TextView categoryField = findViewById(R.id.productCategory);
    TextView descriptionField = findViewById(R.id.descriptionField);

    displayRenderLogic(nameField, product.getName(),getString(R.string.PRODUCT_NAME_UNAVAILABLE));
    displayRenderLogic(conditionField, product.getCondition(),getString(R.string.PRODUCT_CONDITION_UNAVAILABLE));
    displayRenderLogic(categoryField, product.getCategory(), getString(R.string.PRODUCT_CATEGORY_UNAVAILABLE));
    displayRenderLogic(descriptionField, product.getDescription(),getString(R.string.PRODUCT_DESCRIPTION_UNAVAILABLE));
  }

  /**
   * Helper method that does logic for display product. It displays a value for the product field
   * either that specific product field or an error message for what value failed to load
   */
  private void displayRenderLogic(TextView textView, String value, String defaultMessage) {
    if (value != null) {
      textView.setText(value);
    } else {
      textView.setText(defaultMessage);
    }
    textView.setVisibility(TextView.VISIBLE);
  }

  /*
  https://developer.android.com/develop/ui/views/components/dialogs#java

   */


  /**
   * Displays an Alert Dialog prompt to the Receiver, to confirm their interest in the provider's
   * product, before directing them to the offerAnExchangeActivity where they have to offer a product
   * to trade.
   */
  public void displayConfirmationPrompt(){
    AlertDialog.Builder builder = new AlertDialog.Builder(this);
// Add the buttons.
    builder.setTitle("Are you sure you want to offer exchange?");

    builder.setPositiveButton("confirm", new DialogInterface.OnClickListener() {
      @Override
      public void onClick(DialogInterface dialog, int id) {
        Intent intent = new Intent(ProductDetails.this, offerAnExchangeActivity.class);
        intent.putExtra("PROVIDER PRODUCT", product);
        startActivity(intent);
      }
    });

    builder.setNegativeButton("cancel", new DialogInterface.OnClickListener() {
      @Override
      public void onClick(DialogInterface dialog, int id) {
        // User cancels the dialog.
        dialog.dismiss();
      }
    });
// Set other dialog properties.


// Create the AlertDialog.
    AlertDialog dialog = builder.create();
    dialog.show();
  }



}
