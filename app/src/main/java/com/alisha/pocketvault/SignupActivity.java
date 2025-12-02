package com.alisha.pocketvault;

import android.app.ProgressDialog;  // Import ProgressDialog
import android.os.Bundle;
import android.os.Handler;
import android.preference.PreferenceManager;
import android.view.MotionEvent;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import android.content.Intent;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.alisha.pocketvault.databinding.ActivitySignupBinding;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import android.text.method.PasswordTransformationMethod;
import android.text.method.HideReturnsTransformationMethod;


public class SignupActivity extends AppCompatActivity {

    private ActivitySignupBinding binding;
    private FirebaseAuth auth;
    private FirebaseDatabase firebaseDatabase;
    private DatabaseReference databaseReference;
    private ProgressDialog progressDialog; // Declare ProgressDialog

    public SignupActivity() {}

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Initialize ViewBinding
        binding = ActivitySignupBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialize Firebase Authentication and Database
        auth = FirebaseAuth.getInstance();
        firebaseDatabase = FirebaseDatabase.getInstance();
        databaseReference = firebaseDatabase.getReference("Users");

        // Initialize ProgressDialog
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Creating account..."); // Set message
        progressDialog.setCancelable(false); // Prevent dismissing by tapping outside

        // Set click listener for the Sign Up button
        binding.signupButton.setOnClickListener(v -> {
            String username = binding.signupUsername.getText().toString().trim();
            String email = binding.signupEmail.getText().toString().trim();
            String password = binding.signupPassword.getText().toString().trim();

            // Basic validation
            if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(SignupActivity.this, "Please fill all the fields", Toast.LENGTH_SHORT).show();
            } else if (!isPasswordValid(password)) {
                Toast.makeText(SignupActivity.this, "Password must be at least 8 characters long, contain a number, an uppercase letter, and a special character", Toast.LENGTH_LONG).show();
            } else {
                // Show ProgressDialog
                progressDialog.show();

                // Register user in Firebase Authentication
                auth.createUserWithEmailAndPassword(email, password)
                        .addOnCompleteListener(task -> {
                            progressDialog.dismiss();
                            if (task.isSuccessful()) {
                                FirebaseUser user = auth.getCurrentUser();
                                if (user != null) {
                                    user.updateProfile(new UserProfileChangeRequest.Builder()
                                            .setDisplayName(username)  // Set the display name
                                            .build());
                                }
                                // Save user data in Firebase Realtime Database
                                HelperClass userData = new HelperClass(username, email, password);
                                databaseReference.child(username).setValue(userData)
                                        .addOnCompleteListener(this::onComplete);
                            } else {
                                onFailure("Sign-up Failed: " + (task.getException() != null ? task.getException().getMessage() : "Unknown error"));
                            }
                        });

            }
        });

        binding.LoginRedirectText.setOnClickListener(v -> {
            Intent intent = new Intent(SignupActivity.this, LoginActivity.class);
            startActivity(intent);
        });
    }

    private boolean isPasswordValid(String password) {
        if (password.length() < 8) {
            return false;
        }
        // Regular expression to check if password contains at least one uppercase letter, one number, and one special character
        String regex = "^(?=.*[A-Z])(?=.*[0-9])(?=.*[@$!%*?&])[A-Za-z0-9@$!%*?&]{8,}$";
        return password.matches(regex);
    }

    // Method to send a verification email
    private void sendVerificationEmail() {
        FirebaseAuth.getInstance().getCurrentUser()
                .sendEmailVerification()
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused) {
                        Toast.makeText(SignupActivity.this, "Email Verification link sent to your email. Please verify and then Sign in", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(SignupActivity.this, "Failed to send verification email: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // Success handler
    private void onSuccess(String message) {
        Toast.makeText(SignupActivity.this, message, Toast.LENGTH_SHORT).show();
        // Redirect to login after email verification prompt
        startActivity(new Intent(SignupActivity.this, LoginActivity.class));
        finish();
    }

    // Failure handler
    private void onFailure(String message) {
        Toast.makeText(SignupActivity.this, message, Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null; // Release the binding reference to avoid memory leaks
        progressDialog.dismiss(); // Dismiss ProgressDialog if still visible
    }

    private void onComplete(Task<Void> dbTask) {
        if (dbTask.isSuccessful()) {
            // On success, send verification email
            sendVerificationEmail();
            onSuccess("User registered successfully!"); // Notify success
        } else {
            onFailure("Failed to save user data: " + (dbTask.getException() != null ? dbTask.getException().getMessage() : "Unknown error"));
        }
    }
}
