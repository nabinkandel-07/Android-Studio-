package com.example.dreamtravelsproject.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import android.util.Log;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.bumptech.glide.Glide;
import com.example.dreamtravelsproject.Adapter.PicListAdapter;
import com.example.dreamtravelsproject.Domain.Item;
import com.example.dreamtravelsproject.R;
import com.example.dreamtravelsproject.databinding.ActivityDetailBinding;
import java.util.ArrayList;
import java.util.Collections;

public class DetailActivity extends AppCompatActivity {
        ActivityDetailBinding binding;
        private Item object;
    private DatabaseReference databaseReference;
    private double adultPrice;
    private double childPrice;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding=ActivityDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());


        databaseReference = FirebaseDatabase.getInstance().getReference();
        getIntentExtra();
        if(object!=null){
            setVariable();
            intiList();

        }
//        setVariable();
//        intiList();

//
        binding.addToCartBtn.setOnClickListener(v -> {
            if (object != null) {
                addItemToRealtimeDatabase();
//                Intent intent = new Intent(DetailActivity.this, TicketActivity.class);
//                intent.putExtra("object", object);
//                startActivity(intent);
            } else {
                Toast.makeText(DetailActivity.this, "Error: Tour data is missing.", Toast.LENGTH_SHORT).show();
            }
        });

    }

    private void intiList() {
        ArrayList<String>picList=new ArrayList<>((object.getPic()));

        Glide.with(this)
                .load(picList.get(0))
                .into(binding.pic);

        binding.picList.setAdapter(new PicListAdapter(picList,binding.pic));
        binding.picList.setLayoutManager(new LinearLayoutManager(this,LinearLayoutManager.HORIZONTAL,false));
    }

    private void setVariable() {
        binding.titleTxt.setText(object.getTitle());
        binding.priceTxt.setText("NRP"+object.getPrice());
        binding.backBtn.setOnClickListener(v -> finish());
        binding.bedTxt.setText(""+object.getBed());
        binding.durationTxt.setText(object.getDuration());
        binding.distanceTxt.setText(object.getDistance());
        binding.descriptionTxt.setText(object.getDescription());
        binding.addressTxt.setText(object.getAddress());
        binding.ratingBar.setRating((float) object.getScore());
        binding.ratingTxt.setText(object.getScore()+"Rating");




//        Glide.with(DetailActivity.this)
//                .load(object.getPic())
//                .into(binding.pic);

    }

    private void getIntentExtra() {

        object=(Item) getIntent().getSerializableExtra("object");
    }

    private void addItemToRealtimeDatabase() {
        // Get the current logged-in user
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();

        // 1. Check if the user is logged in
        if (currentUser == null) {
            Toast.makeText(this, "You must be logged in to add items.", Toast.LENGTH_SHORT).show();
            Log.w("RealtimeDB", "User is not logged in.");
            return; // Stop the function if no user is logged in
        }

        // 2. Get the User ID and the Place Name from the object
        String userId = currentUser.getUid();
        String placeName = object.getTitle(); // e.g., "Mountain Adventure"



        // 3. Build the new path and save the
        databaseReference.child("bookedTicket")
                .child(userId)
                .child(placeName) // Using the title as the key
                .setValue(object)
                .addOnSuccessListener(aVoid -> {
                    Log.d("RealtimeDB", "Data saved successfully to cart/" + userId + "/" + placeName);
                    Intent intent = new Intent(DetailActivity.this, TicketActivity.class);
                    intent.putExtra("object", object);
                    startActivity(intent);

                    Toast.makeText(DetailActivity.this, "Added to your Trip Plan!", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Log.w("RealtimeDB", "Error writing data", e);
                    Toast.makeText(DetailActivity.this, "Error saving item.", Toast.LENGTH_SHORT).show();
                });
    }
}