package com.example.dreamtravelsproject.Activity;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.dreamtravelsproject.R;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.FirebaseDatabase; // ADDED
import com.google.firebase.database.DatabaseReference; // ADDED
import java.util.HashMap; // ADDED

public class RegisterActivity extends AppCompatActivity {

    TextView alreadyhaveanaccount;
    EditText inputName,inputEmail,inputPassword,inputConformPassword;
    Button btnSignup;
    String emailPattern="[a-zA-Z0-9._-]+@[a-z]+\\.+[a-z]+";
    ProgressDialog progressDialog;
    FirebaseAuth mAuth;
    // FirebaseUser mUser; // Not strictly necessary to declare here
    private DatabaseReference userDbRef; // ADDED: Reference to store user data in Realtime Database

    public static final String USER_FULL_NAME_EXTRA = "userFullName"; // Keep these constants
    public static final String USER_EMAIL_EXTRA = "userEmail";       // Keep these constants

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);

        alreadyhaveanaccount=findViewById(R.id.alreadyhaveanaccount);

        inputName=findViewById(R.id.inputName);
        inputEmail=findViewById(R.id.inputEmail);
        inputPassword=findViewById(R.id.inputPassword);
        inputConformPassword=findViewById(R.id.inputConformPassword);
        btnSignup=findViewById(R.id.btnSignup);
        progressDialog=new ProgressDialog(this);
        mAuth=FirebaseAuth.getInstance();

        // ADDED: Initialize Firebase Realtime Database reference
        userDbRef = FirebaseDatabase.getInstance().getReference("Users");


        alreadyhaveanaccount.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            }
        });

        btnSignup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                PerforAuth();
            }
        });
    }

    private void PerforAuth() {
        String name=inputName.getText().toString().trim();
        String email=inputEmail.getText().toString().trim();
        String password=inputPassword.getText().toString().trim();
        String conformPassword=inputConformPassword.getText().toString().trim();

        if (name.isEmpty()) {
            inputName.setError("Full Name is required.");
        } else if(!email.matches(emailPattern)){
            inputEmail.setError("Enter Correct Email.");
        } else if (password.isEmpty() || password.length()<7) {
            inputPassword.setError("Enter Proper Password (at least 7 characters).");
        } else if (!password.equals(conformPassword)) {
            inputConformPassword.setError("Password Not Match.");
        }else{
            progressDialog.setMessage("Waiting for Registration....");
            progressDialog.setTitle("Registration");
            progressDialog.setCanceledOnTouchOutside(false);
            progressDialog.show();

            mAuth.createUserWithEmailAndPassword(email,password).addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                @Override
                public void onComplete(@NonNull Task<AuthResult> task) {
                    if (task.isSuccessful()){
                        FirebaseUser firebaseUser = mAuth.getCurrentUser(); // Get the newly created user

                        if (firebaseUser != null) {
                            // ADDED: Save user data to Realtime Database
                            HashMap<String, Object> userData = new HashMap<>();
                            userData.put("fullName", name); // Key "fullName" will be used in ProfileActivity
                            userData.put("email", email);   // Key "email" will be used in ProfileActivity
                            userData.put("profileImageUrl", ""); // Initialize with empty string for no profile pic

                            userDbRef.child(firebaseUser.getUid()).setValue(userData)
                                    .addOnCompleteListener(dbTask -> {
                                        progressDialog.dismiss(); // Dismiss after DB operation
                                        if (dbTask.isSuccessful()) {
                                            Log.d("RegisterActivity", "User data saved to Firebase DB for UID: " + firebaseUser.getUid());
                                            sendUserToNextActivity(name, email); // Only send to next activity AFTER DB save attempt
                                            Toast.makeText(RegisterActivity.this, "Registration Successful.", Toast.LENGTH_SHORT).show();
                                        } else {
                                            Toast.makeText(RegisterActivity.this, "Failed to save user data: " + dbTask.getException().getMessage(), Toast.LENGTH_LONG).show();
                                            Log.e("RegisterActivity", "Failed to save user data to DB: " + dbTask.getException().getMessage());
                                            // Even if DB save fails, still proceed to MainActivity
                                            sendUserToNextActivity(name, email);
                                        }
                                    });
                        } else {
                            progressDialog.dismiss();
                            Toast.makeText(RegisterActivity.this, "Registration Successful, but could not get user for DB save.", Toast.LENGTH_SHORT).show();
                            Log.e("RegisterActivity", "Firebase user is null after successful registration.");
                            sendUserToNextActivity(name, email); // Proceed anyway
                        }
                    } else {
                        progressDialog.dismiss();
                        // FIX: Use getMessage() for a user-friendly error
                        Toast.makeText(RegisterActivity.this, "" + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                        Log.e("RegisterActivity", "Firebase Auth Registration failed: " + task.getException().getMessage());
                    }
                }
            });
        }
    }

    private void sendUserToNextActivity(String fullName, String email) {
        Intent intent=new Intent(RegisterActivity.this, MainActivity.class);
        intent.putExtra(USER_FULL_NAME_EXTRA, fullName);
        intent.putExtra(USER_EMAIL_EXTRA, email);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK|Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish(); // ADDED: Finish RegisterActivity after starting MainActivity
    }
}