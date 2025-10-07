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
import com.example.group7_bartertrade.ui.MyProductDetailsActivity;

import java.util.ArrayList;
import java.util.List;

public class MyProductAdpter extends RecyclerView.Adapter<MyProductAdpter.ProductViewHolder> {
    private List<Product> products;
    private Context context;

    public MyProductAdpter(Context context) {
        this.context = context;
        this.products = new ArrayList<>();
    }

    static class ProductViewHolder extends RecyclerView.ViewHolder {
        TextView productName, productCategory, productCondition, postDate;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            productName = itemView.findViewById(R.id.productName);
            productCategory = itemView.findViewById(R.id.productCategory);
            productCondition = itemView.findViewById(R.id.productCondition);
            postDate = itemView.findViewById(R.id.postDate);
        }
    }

    @Override
    @NonNull
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(context).inflate(R.layout.my_itemproduct, parent, false);

        return new ProductViewHolder(itemView);
    }

    /*
        Get the current product
        Bind data to the ViewHolder
     */

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = products.get(position);

        holder.productName.setText(product.getName());
        holder.productCategory.setText(product.getCategory());
        //holder.postDate.setText(product.getPostDate());

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, MyProductDetailsActivity.class);
            intent.putExtra("name", product.getName());
            intent.putExtra("category", product.getCategory());
            intent.putExtra("condition", product.getCondition());
            intent.putExtra("description", product.getDescription());
            intent.putExtra("userID", product.getUserID());
            context.startActivity(intent);
        });
    }


    @Override
    public int getItemCount() {
        return products.size();
    }

    /*
       Update the products list
       then notifys the adapter that the data has changed
     */
    public void updateProducts(List<Product> newProducts) {
        this.products = newProducts != null ? newProducts : new ArrayList<>();
        notifyDataSetChanged();
    }

}
