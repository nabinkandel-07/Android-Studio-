package com.example.dreamtravelsproject.Adapter;

import android.content.Context;
import android.content.Intent;
import android.util.Log; // Import Log
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast; // Import Toast

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.dreamtravelsproject.Activity.DetailActivity;
import com.example.dreamtravelsproject.Domain.Item;
import com.example.dreamtravelsproject.R; // Ensure R is imported for placeholder_image
import com.example.dreamtravelsproject.databinding.ViewholderPopularBinding;

import java.util.ArrayList;

public class PopularAdapter extends RecyclerView.Adapter<PopularAdapter.Viewholder> {
    ArrayList<Item> items;
    Context context;
    // REMOVE THIS LINE: ViewholderPopularBinding binding; // This was the problematic class-level field

    public PopularAdapter(ArrayList<Item> items) {
        this.items = items;
    }

    @NonNull
    @Override
    public PopularAdapter.Viewholder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Correctly inflate the binding and pass it to the ViewHolder
        ViewholderPopularBinding binding = ViewholderPopularBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        context = parent.getContext(); // Initialize context here
        return new Viewholder(binding); // Pass the binding to the ViewHolder
    }

    @Override
    public void onBindViewHolder(@NonNull PopularAdapter.Viewholder holder, int position) {
        // Retrieve the current Item object
        Item currentItem = items.get(position);

        // --- CRITICAL NULL CHECKS AND BINDING USAGE FIXES ---
        if (currentItem != null) {
            // Use holder.binding to access the views for the CURRENT ViewHolder
            holder.binding.titleTxt.setText(currentItem.getTitle());
            holder.binding.priceTxt.setText("NRP " + currentItem.getPrice());
            holder.binding.addressTxt.setText(currentItem.getAddress());
            holder.binding.scoreTxt.setText(String.valueOf(currentItem.getScore())); // Use String.valueOf for numbers

            // Check if pic list is not null and not empty before loading image
            if (currentItem.getPic() != null && !currentItem.getPic().isEmpty()) {
                Glide.with(context)
                        .load(currentItem.getPic().get(0)) // Get the first image URL
                        .into(holder.binding.pic); // Load into the CURRENT ViewHolder's ImageView
            } else {
                Log.w("PopularAdapter", "Item " + currentItem.getTitle() + " has no pictures. Using placeholder.");
                holder.binding.pic.setImageResource(R.drawable.profile_placeholder); // Use your placeholder
            }

            // Set the OnClickListener for the entire item view
            holder.itemView.setOnClickListener(v -> {
                // The currentItem is already checked for null above, but a final check doesn't hurt
                if (currentItem != null) {
                    Log.d("PopularAdapter", "Clicked on: " + currentItem.getTitle() + " at position " + position);
                    Intent intent = new Intent(context, DetailActivity.class);
                    intent.putExtra("object", currentItem); // Pass the entire Item object
                    context.startActivity(intent);
                } else {
                    Log.e("PopularAdapter", "Attempted to click on a null Item at position: " + position);
                    Toast.makeText(context, "Item data is missing.", Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            // This case should ideally not happen if your data fetching in MainActivity is robust,
            // but it's good to handle it defensively.
            Log.e("PopularAdapter", "Null Item found at position: " + position + ". Skipping binding.");
            // You might want to hide the views or show a generic error message for this item's view holder.
            holder.binding.getRoot().setVisibility(View.GONE); // Example: hide the whole view
            // Or set default values:
            // holder.binding.titleTxt.setText("Error Loading");
            // holder.binding.pic.setImageResource(R.drawable.error_image_placeholder);
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    // --- CRITICAL CHANGE IN VIEWHOLDER: Store the binding ---
    public static class Viewholder extends RecyclerView.ViewHolder {
        public ViewholderPopularBinding binding; // Make this public to access from onBindViewHolder

        public Viewholder(ViewholderPopularBinding binding) {
            super(binding.getRoot());
            this.binding = binding; // Store the binding object
        }
    }
}
