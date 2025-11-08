package com.example.dreamtravelsproject.Adapter;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.dreamtravelsproject.Activity.DetailActivity;
import com.example.dreamtravelsproject.Domain.Item;
import com.example.dreamtravelsproject.R;
import com.example.dreamtravelsproject.databinding.ViewholderPopularBinding;
import com.example.dreamtravelsproject.databinding.ViewholderRecommendedBinding;

import java.util.ArrayList;

public class RecommendedAdapter extends RecyclerView.Adapter<RecommendedAdapter.Viewholder> {
    ArrayList<Item> items;
    Context context;
    ViewholderRecommendedBinding binding;

    public RecommendedAdapter(ArrayList<Item> items) {
        this.items = items;
    }

    @NonNull
    @Override
    public RecommendedAdapter.Viewholder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        binding=ViewholderRecommendedBinding.inflate(LayoutInflater.from(parent.getContext()),parent,false);
        context=parent.getContext();
        return new Viewholder(binding);
    }
    @Override
    public void onBindViewHolder(@NonNull RecommendedAdapter.Viewholder holder, int position) {
        Item currentItem = items.get(position);

        if (currentItem != null) {
            // Use the holder's specific binding instance
            holder.binding.titleTxt.setText(currentItem.getTitle());
            holder.binding.priceTxt.setText("NRP " + currentItem.getPrice());
            holder.binding.addressTxt.setText(currentItem.getAddress());
            holder.binding.scoreTxt.setText(String.valueOf(currentItem.getScore()));

            // Add safety checks for the picture list
            if (currentItem.getPic() != null && !currentItem.getPic().isEmpty()) {
                Glide.with(context)
                        .load(currentItem.getPic().get(0))
                        .into(holder.binding.pic);
            } else {
                holder.binding.pic.setImageResource(R.drawable.profile_placeholder); // Use a placeholder
            }

            // Set the click listener on the item view
            holder.itemView.setOnClickListener(v -> {
                Intent intent = new Intent(context, DetailActivity.class);
                intent.putExtra("object", currentItem); // Pass the correct item
                context.startActivity(intent);
            });
        } else {
            // Handle the case where the item from the database is null
            Log.e("RecommendedAdapter", "Null Item found at position: " + position);
        }
    }

//    @Override
//    public void onBindViewHolder(@NonNull RecommendedAdapter.Viewholder holder, int position) {
//    binding.titleTxt.setText(items.get(position).getTitle());
//    binding.priceTxt.setText("NRP"+items.get(position).getPrice());
//    binding.addressTxt.setText(items.get(position).getAddress());
//    binding.scoreTxt.setText(""+items.get(position).getScore());
//
//        Glide.with(context )
//                .load(items.get(position).getPic().get(0))
//                .into(binding.pic);
//
//        holder.itemView.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//
//                    Intent intent=new Intent(context, DetailActivity.class);
//                    intent.putExtra("object",items.get(position));
//                    context.startActivity(intent);
//
//            }
//        });
//
//    }

    @Override
    public int getItemCount() {
        return items.size();
    }
    public static class Viewholder extends RecyclerView.ViewHolder {
        public ViewholderRecommendedBinding binding;

        public Viewholder(ViewholderRecommendedBinding binding) {
            super(binding.getRoot());
            this.binding = binding; // Store the binding for this specific view
        }
    }

//    public class Viewholder extends RecyclerView.ViewHolder {
//        public Viewholder(ViewholderRecommendedBinding binding) {
//            super(binding.getRoot());
//        }
//    }
}
