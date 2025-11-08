package com.example.dreamtravelsproject.Activity;

import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.example.dreamtravelsproject.R;
import com.example.dreamtravelsproject.databinding.ActivityProfileBinding;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

// REMOVE FIREBASE STORAGE IMPORTS if they exist and are no longer used here:
// import com.google.firebase.storage.FirebaseStorage;
// import com.google.firebase.storage.StorageReference;

// ADD CLOUDINARY IMPORTS:
import com.cloudinary.android.MediaManager;
import com.cloudinary.android.callback.ErrorInfo;
import com.cloudinary.android.callback.UploadCallback;
import java.util.Map; // For Cloudinary upload callback

import java.util.HashMap;

// Import constants from RegisterActivity for consistency
import static com.example.dreamtravelsproject.Activity.RegisterActivity.USER_FULL_NAME_EXTRA;
import static com.example.dreamtravelsproject.Activity.RegisterActivity.USER_EMAIL_EXTRA;

public class ProfileActivity extends AppCompatActivity {
    private ActivityProfileBinding binding;
    private FirebaseAuth mAuth;
    private FirebaseUser currentUser;
    private DatabaseReference userRef;

    // REMOVE THIS LINE IF IT WAS THERE: private StorageReference storageRef; // Not needed for Cloudinary

    private Uri imageUri;
    private ProgressDialog progressDialog;

    // These constants are useful, but you can also directly use RegisterActivity.USER_FULL_NAME_EXTRA
    public static final String PROFILE_FULL_NAME_EXTRA = USER_FULL_NAME_EXTRA;
    public static final String PROFILE_EMAIL_EXTRA = USER_EMAIL_EXTRA;

    private ActivityResultLauncher<String> pickImageLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    imageUri = uri;
                    binding.profileImageView.setImageURI(imageUri);
                    // Call the Cloudinary upload method
                    uploadImageToCloudinary();
                } else {
                    Toast.makeText(ProfileActivity.this, "No image selected.", Toast.LENGTH_SHORT).show();
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mAuth = FirebaseAuth.getInstance();
        currentUser = mAuth.getCurrentUser();
        // This is your Firebase Realtime Database reference for user data
        userRef = FirebaseDatabase.getInstance().getReference("Users");

        // IMPORTANT: Initialize Cloudinary with your credentials
        // REPLACE "YOUR_CLOUD_NAME", "YOUR_API_KEY", "YOUR_API_SECRET" with your actual Cloudinary credentials
        Map config = new HashMap();
        config.put("cloud_name", "degey5mwc"); // <--- Your Cloudinary Cloud Name
        config.put("api_key", "175221396919884");       // <--- Your Cloudinary API Key
        config.put("api_secret", "WunUpz5Q-iCTeHYh3yoM-xW5rr4"); // <--- Your Cloudinary API Secret
        try {
            MediaManager.init(this, config);
        } catch (IllegalStateException e) {
            // This catches an error if MediaManager.init is called multiple times, which can happen
            // if your app navigates through activities that each call it.
            // For a robust solution, consider moving MediaManager.init() to an Application class.
            Log.e("ProfileActivity", "Cloudinary already initialized or error during init: " + e.getMessage());
        }


        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Uploading Profile Picture...");
        progressDialog.setCancelable(false);

        ViewCompat.setOnApplyWindowInsetsListener(binding.mainLayout, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        loadUserData(); // This method will load user data and profile image URL from Firebase Realtime Database

        binding.profileImageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openImageChooser();
            }
        });
//        binding.plusIcon.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                openImageChooser();
//            }
//        });

        binding.editProfileButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(ProfileActivity.this, "Edit Profile clicked!", Toast.LENGTH_SHORT).show();
                // Implement your edit profile logic here (e.g., open a new activity to edit name/email)
            }
        });

        binding.logoutButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(ProfileActivity.this, "Logging out...", Toast.LENGTH_SHORT).show();
                if (mAuth.getCurrentUser() != null) {
                    mAuth.signOut();
                }
                Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
                // Clear activity stack to prevent going back to main activity after logout
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish(); // Finish ProfileActivity
            }
        });

        binding.backBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // Go back to the previous activity (MainActivity)
            }
        });
    }

    private void loadUserData() {
        String initialFullName; // Default fallback if no data found
        String initialEmail; // Default fallback if no data found

        // 1. Try to get initial data from incoming Intent (e.g., from RegisterActivity/MainActivity)
        Intent intent = getIntent();
        if (intent.getExtras() != null) {
            String passedFullName = intent.getStringExtra(PROFILE_FULL_NAME_EXTRA);
            String passedEmail = intent.getStringExtra(PROFILE_EMAIL_EXTRA);

            Log.d("ProfileActivity", "Intent Extras - FullName: " + passedFullName + ", Email: " + passedEmail);

            if (passedFullName != null && !passedFullName.isEmpty()) {
                initialFullName = passedFullName;
            } else {
                initialFullName = "User Name";
            }
            if (passedEmail != null && !passedEmail.isEmpty()) {
                initialEmail = passedEmail;
            } else {
                initialEmail = "user@example.com";
            }
        } else {
            initialFullName = "User Name";
            initialEmail = "user@example.com";
            Log.d("ProfileActivity", "No extras found in Intent.");
        }

        // 2. Fetch the most up-to-date data from Firebase Realtime Database
        if (currentUser != null) {
            userRef.child(currentUser.getUid()).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (snapshot.exists()) {
                        String firebaseFullName = snapshot.child("fullName").getValue(String.class);
                        String firebaseEmail = snapshot.child("email").getValue(String.class);
                        String firebaseProfilePic = snapshot.child("profileImageUrl").getValue(String.class); // Get the image URL

                        Log.d("ProfileActivity", "Firebase Data - FullName: " + firebaseFullName + ", Email: " + firebaseEmail + ", ProfilePic: " + firebaseProfilePic);

                        // Prioritize Firebase data, otherwise use initial/default
                        if (firebaseFullName != null && !firebaseFullName.isEmpty()) {
                            binding.userNameTextView.setText(firebaseFullName);
                        } else {
                            binding.userNameTextView.setText(initialFullName);
                        }
                        if (firebaseEmail != null && !firebaseEmail.isEmpty()) {
                            binding.userEmailTextView.setText(firebaseEmail);
                        } else {
                            binding.userEmailTextView.setText(initialEmail);
                        }

                        // Load profile image using Glide if URL exists
                        if (firebaseProfilePic != null && !firebaseProfilePic.isEmpty()) {
                            Glide.with(ProfileActivity.this)
                                    .load(firebaseProfilePic)
                                    .placeholder(R.drawable.profile_placeholder)
                                    .error(R.drawable.profile_placeholder)
                                    .into(binding.profileImageView);
                            //binding.plusIcon.setVisibility(View.VISIBLE);
                        } else {

                            binding.profileImageView.setImageResource(R.drawable.profile_placeholder);
                           // binding.plusIcon.setVisibility(View.VISIBLE);
                        }
                    } else {

                        Log.d("ProfileActivity", "No user data found in Firebase for UID: " + currentUser.getUid());
                        binding.userNameTextView.setText(initialFullName);
                        binding.userEmailTextView.setText(initialEmail);
                        binding.profileImageView.setImageResource(R.drawable.profile_placeholder);
                        //binding.plusIcon.setVisibility(View.VISIBLE);
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Toast.makeText(ProfileActivity.this, "Failed to load user data from Firebase: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                    Log.e("ProfileActivity", "Firebase data load cancelled: " + error.getMessage());
                    // Fallback to initial/default if Firebase read fails
                    binding.userNameTextView.setText(initialFullName);
                    binding.userEmailTextView.setText(initialEmail);
                    binding.profileImageView.setImageResource(R.drawable.profile_placeholder);
                   // binding.plusIcon.setVisibility(View.VISIBLE);
                }
            });
        } else {
            // No current Firebase user found, display data from Intent or defaults
            Log.d("ProfileActivity", "No current Firebase user found. Displaying intent/default data.");
            binding.userNameTextView.setText(initialFullName);
            binding.userEmailTextView.setText(initialEmail);
            binding.profileImageView.setImageResource(R.drawable.profile_placeholder);
            //binding.plusIcon.setVisibility(View.VISIBLE);
        }
    }

    private void openImageChooser() {
        // This will open the image picker
        pickImageLauncher.launch("image/*");
    }

    // NEW METHOD: Uploads image to Cloudinary
    private void uploadImageToCloudinary() {
        if (imageUri != null && currentUser != null) {
            progressDialog.show();

            // Define the folder and the specific filename within that folder
            String folderName ="profile_pictures";
            String fileName = currentUser.getUid(); // Using UID as the unique filename

            MediaManager.get().upload(imageUri)
                    .option("folder", folderName) // Explicitly set the folder
                    .option("public_id", fileName) // Set the public ID (filename without folder path)
                    .callback(new UploadCallback() {
                        @Override
                        public void onStart(String requestId) {
                            Log.d("CloudinaryUpload", "Upload started for request: " + requestId);
                        }

                        @Override
                        public void onProgress(String requestId, long bytes, long totalBytes) {
                            double progress = (double) bytes / totalBytes * 100;
                            progressDialog.setMessage("Uploading " + (int) progress + "%");
                            Log.d("CloudinaryUpload", "Progress: " + (int) progress + "%");
                        }

                        @Override
                        public void onSuccess(String requestId, Map resultData) {
                            progressDialog.dismiss();
                            if (resultData != null && resultData.containsKey("secure_url")) {
                                String downloadUrl = (String) resultData.get("secure_url");
                                // Save the Cloudinary URL to Firebase Realtime Database
                                saveProfileImageUrlToDatabase(downloadUrl);
                                Toast.makeText(ProfileActivity.this, "Profile picture uploaded successfully!", Toast.LENGTH_SHORT).show();
                                Log.d("CloudinaryUpload", "Upload successful! URL: " + downloadUrl);
                            } else {
                                Toast.makeText(ProfileActivity.this, "Cloudinary upload success, but no URL found.", Toast.LENGTH_LONG).show();
                                Log.e("CloudinaryUpload", "Upload successful, but 'secure_url' not found in result: " + resultData);
                            }
                        }

                        @Override
                        public void onError(String requestId, ErrorInfo error) {
                            progressDialog.dismiss();
                            Toast.makeText(ProfileActivity.this, "Cloudinary upload failed: " + error.getDescription(), Toast.LENGTH_LONG).show();
                            Log.e("CloudinaryUpload", "Upload error: " + error.getDescription());
                        }

                        @Override
                        public void onReschedule(String requestId, ErrorInfo error) {
                            Log.w("CloudinaryUpload", "Upload rescheduled: " + error.getDescription());
                        }
                    })
                    .dispatch(); // Start the upload process
        } else {
            if (currentUser == null) {
                Toast.makeText(this, "You must be logged in to upload a profile picture.", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "No image selected for upload.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // Method to save the Cloudinary image URL to Firebase Realtime Database
    private void saveProfileImageUrlToDatabase(String imageUrl) {
        if (currentUser != null) {
            HashMap<String, Object> userMap = new HashMap<>();
            userMap.put("profileImageUrl", imageUrl); // Key for the image URL in Firebase DB

            userRef.child(currentUser.getUid()).updateChildren(userMap) // Update only the image URL
                    .addOnCompleteListener(new OnCompleteListener<Void>() {
                        @Override
                        public void onComplete(@NonNull Task<Void> task) {
                            // Progress dialog is typically dismissed by Cloudinary's onSuccess/onError callback
                            if (task.isSuccessful()) {
                                Log.d("ProfileActivity", "Profile picture URL saved to Firebase Realtime Database.");
                            } else {
                                Toast.makeText(ProfileActivity.this, "Failed to save image URL to database: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                                Log.e("ProfileActivity", "Error saving image URL to DB: " + task.getException().getMessage());
                            }
                        }
                    });
        }
    }
}