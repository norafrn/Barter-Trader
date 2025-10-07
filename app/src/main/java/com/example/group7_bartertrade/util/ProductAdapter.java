package com.example.group7_bartertrade.util;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.group7_bartertrade.R;
import com.example.group7_bartertrade.core.Product;
import com.example.group7_bartertrade.ui.ProductDetails;

import java.util.ArrayList;
import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private List<Product> productList;
    private final Context context;

    public ProductAdapter(Context context, List<Product> productList) {
        this.context = context;
        this.productList = productList != null ? productList : new ArrayList<>();
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int pos) {
        Product product = productList.get(pos);

        if (product.getName() != null) holder.itemName.setText(product.getName());
        if (product.getCategory() != null) holder.itemCategory.setText(product.getCategory());
        if (product.getCondition() != null) holder.itemCondition.setText(product.getCondition());
        if (product.getDescription() != null) holder.itemDescription.setText(product.getDescription());

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, ProductDetails.class);
            intent.putExtra("name", product.getName());
            intent.putExtra("condition", product.getCondition());
            intent.putExtra("category", product.getCategory());
            intent.putExtra("description", product.getDescription());
            intent.putExtra("userID", product.getUserID());

            if (product.getLocation() != null) {
                intent.putExtra("latitude", product.getLocation().getLatitude());
                intent.putExtra("longitude", product.getLocation().getLongitude());
            }

            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    public void updateList(List<Product> newList) {
        productList = newList != null ? newList : new ArrayList<>();
        notifyDataSetChanged();
    }

    static class ProductViewHolder extends RecyclerView.ViewHolder {
        private final TextView itemName;
        private final TextView itemCategory;
        private final TextView itemCondition;
        private final TextView itemDescription;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            itemName = itemView.findViewById(R.id.productName);
            itemCategory = itemView.findViewById(R.id.productCategory);
            itemCondition = itemView.findViewById(R.id.productCondition);
            itemDescription = itemView.findViewById(R.id.descriptionField);
        }
    }
}