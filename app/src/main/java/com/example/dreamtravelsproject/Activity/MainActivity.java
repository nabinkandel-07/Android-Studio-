package com.example.dreamtravelsproject.Activity;

import android.content.Intent;

import android.os.Bundle;

import android.util.Log; // Added for logging

import android.view.View;

import android.widget.ArrayAdapter;



import androidx.activity.EdgeToEdge;

import androidx.annotation.NonNull;

import androidx.appcompat.app.AppCompatActivity;

import androidx.core.graphics.Insets;

import androidx.core.view.ViewCompat;

import androidx.core.view.WindowInsetsCompat;

import androidx.recyclerview.widget.LinearLayoutManager;

import androidx.recyclerview.widget.RecyclerView;

import androidx.viewpager2.widget.CompositePageTransformer;

import androidx.viewpager2.widget.MarginPageTransformer;



import com.example.dreamtravelsproject.Adapter.CategoryAdapter;

import com.example.dreamtravelsproject.Adapter.PopularAdapter;

import com.example.dreamtravelsproject.Adapter.RecommendedAdapter;

import com.example.dreamtravelsproject.Adapter.SliderAdapter;

import com.example.dreamtravelsproject.Domain.Category;

import com.example.dreamtravelsproject.Domain.Item;

import com.example.dreamtravelsproject.Domain.Location;

import com.example.dreamtravelsproject.Domain.SliderItems;

import com.example.dreamtravelsproject.R;

import com.example.dreamtravelsproject.databinding.ActivityMainBinding;

import com.google.firebase.auth.FirebaseAuth;

import com.google.firebase.auth.FirebaseUser;

import com.google.firebase.database.DataSnapshot;

import com.google.firebase.database.DatabaseError;

import com.google.firebase.database.DatabaseReference;

import com.google.firebase.database.FirebaseDatabase;

import com.google.firebase.database.ValueEventListener;

import com.ismaeldivita.chipnavigation.ChipNavigationBar;



import java.util.ArrayList;



public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    private FirebaseDatabase database;

    private FirebaseAuth mAuth;

    private FirebaseUser currentUser;

    private DatabaseReference userRef;



    private ChipNavigationBar chipNavigationBar;

    private String userFullName = "";

    private String userEmail = "";



    @Override

    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);

        binding = ActivityMainBinding.inflate(getLayoutInflater());

        setContentView(binding.getRoot());



        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {

            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());

            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);

            return insets;

        });



        // Initialize Firebase instances

        database = FirebaseDatabase.getInstance();

        mAuth = FirebaseAuth.getInstance();

        currentUser = mAuth.getCurrentUser();

        userRef = FirebaseDatabase.getInstance().getReference("Users");



        // --- Data Retrieval Logic for User Profile (CRITICAL for persistence) ---

        Intent incomingIntent = getIntent();

        if (incomingIntent != null && incomingIntent.getExtras() != null) {

            String receivedFullName = incomingIntent.getStringExtra(RegisterActivity.USER_FULL_NAME_EXTRA);

            String receivedEmail = incomingIntent.getStringExtra(RegisterActivity.USER_EMAIL_EXTRA);



            if (receivedFullName != null && !receivedFullName.isEmpty()) {

                userFullName = receivedFullName;

            }

            if (receivedEmail != null && !receivedEmail.isEmpty()) {

                userEmail = receivedEmail;

            }

            Log.d("MainActivity", "Received from Intent: FullName = '" + userFullName + "', Email = '" + userEmail + "'");

        } else {

            Log.d("MainActivity", "No extras received from incoming Intent.");

        }



        if (currentUser != null) {

            userRef.child(currentUser.getUid()).addListenerForSingleValueEvent(new ValueEventListener() {

                @Override

                public void onDataChange(@NonNull DataSnapshot snapshot) {

                    if (snapshot.exists()) {

                        String firebaseFullName = snapshot.child("fullName").getValue(String.class);

                        String firebaseEmail = snapshot.child("email").getValue(String.class);



                        if (firebaseFullName != null && !firebaseFullName.isEmpty()) {

                            userFullName = firebaseFullName;

                        }

                        if (firebaseEmail != null && !firebaseEmail.isEmpty()) {

                            userEmail = firebaseEmail;

                        }

                        Log.d("MainActivity", "Fetched from Firebase: FullName = '" + userFullName + "', Email = '" + userEmail + "'");

                    } else {

                        Log.d("MainActivity", "User data not found in Firebase for UID: " + currentUser.getUid());

                    }

                }



                @Override

                public void onCancelled(@NonNull DatabaseError error) {

                    Log.e("MainActivity", "Failed to fetch user data from Firebase: " + error.getMessage());

                }

            });

        } else {

            Log.d("MainActivity", "No Firebase user logged in. User data will rely on Intent or remain default.");

        }

        // --- End Data Retrieval Logic ---



        // FIX 1: Correct ChipNavigationBar ID for the VIEW itself (in activity_main.xml)

        chipNavigationBar = findViewById(R.id.bottom_navigation);



        // FIX 2: Correct selected item ID to match your fixed menu XML (navigation_home)

        chipNavigationBar.setItemSelected(R.id.navigation_home, true);



        chipNavigationBar.setOnItemSelectedListener(new ChipNavigationBar.OnItemSelectedListener() {

            @Override

            public void onItemSelected(int i) {

                // FIX 3: Ensure these IDs match the CORRECTED IDs in your menu_bottom.xml

                if (i == R.id.navigation_home) {

                    // Already on Home, typically do nothing or re-initialize fragments

                } else if (i == R.id.navigation_search) {

                    // TODO: Implement Search Activity/Fragment

                } else if (i == R.id.navigation_bookmark) {

                    // TODO: Implement Bookmark Activity/Fragment

                } else if (i == R.id.navigation_profile) {

                    Intent profileIntent = new Intent(MainActivity.this, ProfileActivity.class);

                    // FIX 4: Pass data using RegisterActivity's constants for consistency

                    profileIntent.putExtra(RegisterActivity.USER_FULL_NAME_EXTRA, userFullName);

                    profileIntent.putExtra(RegisterActivity.USER_EMAIL_EXTRA, userEmail);

                    startActivity(profileIntent);

                }

            }

        });



        // Initialize your RecyclerViews and data fetching

        initLocation();

        initBanners();

        initCategory();

        initPopular();

        initRecommended();

    }



    @Override

    protected void onResume() {

        super.onResume();

        if (chipNavigationBar != null) {

            chipNavigationBar.setItemSelected(R.id.navigation_home, true);

        }

    }



    private void initRecommended() {

        DatabaseReference myref = database.getReference("Recommended");

        ArrayList<Item> list = new ArrayList<>();

        myref.addListenerForSingleValueEvent(new ValueEventListener() {

            @Override

            public void onDataChange(@NonNull DataSnapshot snapshot) {

                if (snapshot.exists()) {

                    for (DataSnapshot issuee : snapshot.getChildren()) {

                        Item item = issuee.getValue(Item.class); // Get Item object

                        if (item != null) {

                            list.add(item);

                            Log.d("FirebaseRecommended", "Loaded Item: " + item.getTitle() + ", Pic URLs: " + item.getPic().size()); // Log success

                        } else {

                            Log.e("FirebaseRecommended", "Found null Item when converting DataSnapshot for key: " + issuee.getKey()); // Log null item

                        }

                    }

                    if (!list.isEmpty()) {

                        binding.recyclerViewRecommended.setLayoutManager(

                                new LinearLayoutManager(MainActivity.this, LinearLayoutManager.HORIZONTAL, false));

                        RecyclerView.Adapter adapter = new RecommendedAdapter(list);

                        binding.recyclerViewRecommended.setAdapter(adapter);

                        Log.d("FirebaseRecommended", "Recommended items adapter set with " + list.size() + " items.");

                    } else {

                        Log.w("FirebaseRecommended", "Recommended list is empty after fetching data.");

                    }

                    binding.progressBarRecommended.setVisibility(View.GONE);

                } else {

                    Log.w("FirebaseRecommended", "No 'Recommended' node found in Firebase.");

                    binding.progressBarRecommended.setVisibility(View.GONE); // Ensure progress bar hides even if no data

                }

            }



            @Override

            public void onCancelled(@NonNull DatabaseError error) {

                Log.e("FirebaseRecommended", "Failed to load Recommended items: " + error.getMessage()); // Log error

                binding.progressBarRecommended.setVisibility(View.GONE); // Hide on error

            }

        });

    }



    private void initPopular() {

        DatabaseReference myref = database.getReference("Popular");

        ArrayList<Item> list = new ArrayList<>();

        myref.addListenerForSingleValueEvent(new ValueEventListener() {

            @Override

            public void onDataChange(@NonNull DataSnapshot snapshot) {

                if (snapshot.exists()) {

                    for (DataSnapshot issuee : snapshot.getChildren()) {

                        Item item = issuee.getValue(Item.class); // Get Item object

                        if (item != null) {

                            list.add(item);

                            // Log item details, including the number of pictures

                            Log.d("FirebasePopular", "Loaded Item: " + item.getTitle() + ", Pic URLs: " + (item.getPic() != null ? item.getPic().size() : "null"));

                        } else {

                            Log.e("FirebasePopular", "Found null Item when converting DataSnapshot for key: " + issuee.getKey());

                        }

                    }

                    if (!list.isEmpty()) {

                        binding.recyclerViewPopular.setLayoutManager(

                                new LinearLayoutManager(MainActivity.this, LinearLayoutManager.HORIZONTAL, false));

                        RecyclerView.Adapter adapter = new PopularAdapter(list);

                        binding.recyclerViewPopular.setAdapter(adapter);

                        Log.d("FirebasePopular", "Popular items adapter set with " + list.size() + " items.");

                    } else {

                        Log.w("FirebasePopular", "Popular list is empty after fetching data.");

                    }

                    binding.progressBarPopular.setVisibility(View.GONE);

                } else {

                    Log.w("FirebasePopular", "No 'Popular' node found in Firebase.");

                    binding.progressBarPopular.setVisibility(View.GONE);

                }

            }



            @Override

            public void onCancelled(@NonNull DatabaseError error) {

                Log.e("FirebasePopular", "Failed to load Popular items: " + error.getMessage());

                binding.progressBarPopular.setVisibility(View.GONE);

            }

        });

    }



    private void initCategory() {

        DatabaseReference myref = database.getReference("Category");

        ArrayList<Category> list = new ArrayList<>();

        myref.addListenerForSingleValueEvent(new ValueEventListener() {

            @Override

            public void onDataChange(@NonNull DataSnapshot snapshot) {

                if (snapshot.exists()) {

                    for (DataSnapshot issuee : snapshot.getChildren()) {

                        Category category = issuee.getValue(Category.class); // Get Category object

                        if (category != null) {

                            list.add(category);

                            Log.d("FirebaseCategory", "Loaded Category: " + category.getName()); // Log success

                        } else {

                            Log.e("FirebaseCategory", "Found null Category when converting DataSnapshot for key: " + issuee.getKey()); // Log null category

                        }

                    }

                    if (!list.isEmpty()) {

                        binding.recyclerViewCategory.setLayoutManager(

                                new LinearLayoutManager(MainActivity.this, LinearLayoutManager.HORIZONTAL, false));

                        RecyclerView.Adapter adapter = new CategoryAdapter(list);

                        binding.recyclerViewCategory.setAdapter(adapter);

                        Log.d("FirebaseCategory", "Category adapter set with " + list.size() + " items.");

                    } else {

                        Log.w("FirebaseCategory", "Category list is empty after fetching data.");

                    }

                    binding.progressBarCategory.setVisibility(View.GONE);

                } else {

                    Log.w("FirebaseCategory", "No 'Category' node found in Firebase.");

                    binding.progressBarCategory.setVisibility(View.GONE);

                }

            }



            @Override

            public void onCancelled(@NonNull DatabaseError error) {

                Log.e("FirebaseCategory", "Failed to load Category items: " + error.getMessage());

                binding.progressBarCategory.setVisibility(View.GONE);

            }

        });

    }



    private void initLocation() {

        DatabaseReference myref = database.getReference("Location");

        ArrayList<Location> list = new ArrayList<>();

        myref.addListenerForSingleValueEvent(new ValueEventListener() {

            @Override

            public void onDataChange(@NonNull DataSnapshot snapshot) {

                if (snapshot.exists()) {

                    for (DataSnapshot issuee : snapshot.getChildren()) {

                        Location location = issuee.getValue(Location.class); // Get Location object

                        if (location != null) {

                            list.add(location);

                            Log.d("FirebaseLocation", "Loaded Location: " + location.getLoc()); // Log success

                        } else {

                            Log.e("FirebaseLocation", "Found null Location when converting DataSnapshot for key: " + issuee.getKey()); // Log null location

                        }

                    }

                    if (!list.isEmpty()) {

                        ArrayAdapter<Location> adapter = new ArrayAdapter<>(MainActivity.this, R.layout.sp_item, list);

                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

                        binding.locationSp.setAdapter(adapter);

                        Log.d("FirebaseLocation", "Location spinner adapter set with " + list.size() + " items.");

                    } else {

                        Log.w("FirebaseLocation", "Location list is empty after fetching data.");

                    }

                } else {

                    Log.w("FirebaseLocation", "No 'Location' node found in Firebase.");

                }

            }



            @Override

            public void onCancelled(@NonNull DatabaseError error) {

                Log.e("FirebaseLocation", "Failed to load Location items: " + error.getMessage());

            }

        });

    }



    private void banners(ArrayList<SliderItems> items) {

        binding.viewPager2.setAdapter(new SliderAdapter(items, binding.viewPager2));

        binding.viewPager2.setClipToPadding(false);

        binding.viewPager2.setClipChildren(false);

        binding.viewPager2.setOffscreenPageLimit(3);

        binding.viewPager2.getChildAt(0).setOverScrollMode(RecyclerView.OVER_SCROLL_NEVER);



        CompositePageTransformer compositePageTransformer = new CompositePageTransformer();

        compositePageTransformer.addTransformer(new MarginPageTransformer(40));

        binding.viewPager2.setPageTransformer(compositePageTransformer);

    }



    private void initBanners() {

        DatabaseReference myRef = database.getReference("Banner");

        binding.progressBarBanner.setVisibility(View.VISIBLE);

        ArrayList<SliderItems> items = new ArrayList<>();

        myRef.addListenerForSingleValueEvent(new ValueEventListener() {

            @Override

            public void onDataChange(@NonNull DataSnapshot snapshot) {

                if (snapshot.exists()) {

                    for (DataSnapshot issue : snapshot.getChildren()) {

                        SliderItems sliderItem = issue.getValue(SliderItems.class); // Get SliderItems object

                        if (sliderItem != null) {

                            items.add(sliderItem);

                            Log.d("FirebaseBanner", "Loaded Banner: " + sliderItem.getUrl()); // Log success

                        } else {

                            Log.e("FirebaseBanner", "Found null SliderItem when converting DataSnapshot for key: " + issue.getKey()); // Log null item

                        }

                    }

                    if (!items.isEmpty()) {

                        banners(items);

                        Log.d("FirebaseBanner", "Banner adapter set with " + items.size() + " items.");

                    } else {

                        Log.w("FirebaseBanner", "Banner list is empty after fetching data.");

                    }

                    binding.progressBarBanner.setVisibility(View.GONE);

                } else {

                    Log.w("FirebaseBanner", "No 'Banner' node found in Firebase.");

                    binding.progressBarBanner.setVisibility(View.GONE);

                }

            }



            @Override

            public void onCancelled(@NonNull DatabaseError error) {

                Log.e("FirebaseBanner", "Failed to load Banner items: " + error.getMessage());

                binding.progressBarBanner.setVisibility(View.GONE);

            }

        });

    }

}