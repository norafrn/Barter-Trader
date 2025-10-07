package com.example.group7_bartertrade.util;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.group7_bartertrade.R;
import com.example.group7_bartertrade.core.Offer;
import com.example.group7_bartertrade.core.Product;
import com.example.group7_bartertrade.ui.DirectMessageActivity;

import java.util.ArrayList;
import java.util.List;

// Parameterize with RecyclerView.ViewHolder
public class ReceiverAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
  /*
  offers = list of all offers received by the provider
   */
  List<Offer> offers;
  private final Context context;


  public ReceiverAdapter(Context context, List<Offer> offers) {
    this.offers = offers;
    this.context = context;
  }

  @Override
  public OfferViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
    Log.d("OfferAdapter", "onCreateViewHolder called with viewType: " + viewType);

    View view = LayoutInflater.from(context).inflate(R.layout.decided_offer, parent, false);
    return new OfferViewHolder(view);
  }

  @Override
  public void onBindViewHolder(@NonNull RecyclerView.ViewHolder viewHolder, int position) {
    Log.d("OfferAdapter", "onBindViewHolder called for position: " + position);
    OfferViewHolder holder = (OfferViewHolder) viewHolder;
    Offer offer = offers.get(position);

    Product receiverProduct = offer.getReceiverProduct();
    Product providerProduct = offer.getProviderProduct();

    String receiverProductName = receiverProduct.getName();
    String receiverProductCondition = receiverProduct.getCondition();
    String receiverProductCategory = receiverProduct.getCategory();
    String receiverProductDescription = receiverProduct.getDescription();

    String providerProductName = providerProduct.getName();
    String providerProductCondition = providerProduct.getCondition();
    String providerProductCategory = providerProduct.getCategory();
    String providerProductDescription = providerProduct.getDescription();

    String offerStatus = offer.getStatus();

    if (receiverProductName != null) holder.receiverProductName.setText(receiverProductName);
    if (receiverProductCategory != null)
      holder.receiverProductCategory.setText(receiverProductCategory);
    if (receiverProductCondition != null)
      holder.receiverProductCondition.setText(receiverProductCondition);
    if (receiverProductDescription != null)
      holder.receiverProductDescription.setText(receiverProductDescription);

    if (providerProductName != null) holder.providerProductName.setText(providerProductName);
    if (providerProductCategory != null)
      holder.providerProductCategory.setText(providerProductCategory);
    if (providerProductCondition != null)
      holder.providerProductCondition.setText(providerProductCondition);
    if (providerProductDescription != null)
      holder.providerProductDescription.setText(providerProductDescription);

    if (offerStatus != null) holder.offerStatus.setText(offerStatus);






    if (offerStatus.equals("Accepted")) {
      holder.statusMessage.setVisibility(View.VISIBLE);
      holder.statusMessage.setOnClickListener(v -> {
        Intent intent = new Intent(context, DirectMessageActivity.class); //Context here is
        intent.putExtra("providerID",offer.getProviderProduct().getUserID());
        intent.putExtra("receiverID",offer.getReceiverProduct().getUserID());
        context.startActivity(intent);
      });
    } else if (holder.statusMessage != null) {
      holder.statusMessage.setVisibility(View.GONE);
    }

  }

  @Override
  public int getItemCount() {
    return offers.size();
  }

  //A class offerViewHolder that stores the variables of each receiverProduct, providerProduct
  static class OfferViewHolder extends RecyclerView.ViewHolder {
    private final TextView receiverProductName;
    private final TextView receiverProductCondition;
    private final TextView receiverProductCategory;
    private final TextView receiverProductDescription;
    private final TextView providerProductName;
    private final TextView providerProductCondition;
    private final TextView providerProductCategory;
    private final TextView providerProductDescription;
    private final TextView offerStatus;
    private final ImageView statusMessage;

    public OfferViewHolder(@NonNull View itemView) {
      super(itemView);
      receiverProductName = itemView.findViewById(R.id.receiverProductName);
      receiverProductCondition = itemView.findViewById(R.id.receiverProductCondition);
      receiverProductCategory = itemView.findViewById(R.id.receiverProductCategory);
      receiverProductDescription = itemView.findViewById(R.id.receiverProductDescription);
      providerProductName = itemView.findViewById(R.id.providerProductName);
      providerProductCondition = itemView.findViewById(R.id.providerProductCondition);
      providerProductCategory = itemView.findViewById(R.id.providerProductCategory);
      providerProductDescription = itemView.findViewById(R.id.providerProductDescription);
      offerStatus = itemView.findViewById(R.id.offerStatus);
       statusMessage = itemView.findViewById(R.id.statusMSG);
    }
  }

  public void updateList(List<Offer> newOffers) {
    Log.d("OfferAdapter", "Updating list with " + (newOffers != null ? newOffers.size() : 0) + " offers");
    this.offers = newOffers != null ? newOffers : new ArrayList<>();
    Log.d("OfferAdapter", "Updated offers list size: " + this.offers.size());
    notifyDataSetChanged();
  }
}
