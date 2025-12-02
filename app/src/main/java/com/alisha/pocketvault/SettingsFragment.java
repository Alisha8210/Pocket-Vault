package com.alisha.pocketvault;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.util.HashMap;
import java.util.Map;

public class SettingsFragment extends Fragment {

    private ImageView profileImage;
    private EditText usernameEditText, emailEditText, phoneEditText, genderEditText;
    private Button updateProfileButton, changePictureButton;

    private FirebaseAuth auth;
    private DatabaseReference userRef;
    private StorageReference storageRef;

    private static final int IMAGE_PICK_CODE = 1000;

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize views
        profileImage = view.findViewById(R.id.profile_image);
        usernameEditText = view.findViewById(R.id.edit_username);
        emailEditText = view.findViewById(R.id.edit_email);
        phoneEditText = view.findViewById(R.id.edit_phone);
        genderEditText = view.findViewById(R.id.edit_gender);
        updateProfileButton = view.findViewById(R.id.btn_update_profile);
        changePictureButton = view.findViewById(R.id.btn_change_picture);

        // Initialize Firebase
        auth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = auth.getCurrentUser();
        userRef = FirebaseDatabase.getInstance().getReference("Users").child(currentUser.getUid());
        storageRef = FirebaseStorage.getInstance().getReference("ProfilePictures").child(currentUser.getUid() + ".jpg");

        // Set email and username fields as uneditable
        usernameEditText.setEnabled(false);
        emailEditText.setEnabled(false);

        // Fetch user data and populate fields
        fetchUserData();

        // Update profile button logic
        updateProfileButton.setOnClickListener(v -> updateProfile());

        // Change picture button logic
        changePictureButton.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK);
            intent.setType("image/*");
            startActivityForResult(intent, IMAGE_PICK_CODE);
        });
    }

    private void fetchUserData() {
        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    usernameEditText.setText(snapshot.child("username").getValue(String.class));
                    emailEditText.setText(snapshot.child("email").getValue(String.class));
                    phoneEditText.setText(snapshot.child("phone").getValue(String.class));
                    genderEditText.setText(snapshot.child("gender").getValue(String.class));

                    String profileImageUrl = snapshot.child("profileImageUrl").getValue(String.class);
                    if (profileImageUrl != null) {
                        Glide.with(getActivity()).load(profileImageUrl).into(profileImage);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getActivity(), "Failed to fetch user data", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateProfile() {
        String phone = phoneEditText.getText().toString().trim();
        String gender = genderEditText.getText().toString().trim();

        if (TextUtils.isEmpty(phone) || TextUtils.isEmpty(gender)) {
            Toast.makeText(getActivity(), "All fields must be filled", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> updates = new HashMap<>();
        updates.put("phone", phone);
        updates.put("gender", gender);

        userRef.updateChildren(updates).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Toast.makeText(getActivity(), "Profile updated successfully", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(getActivity(), "Failed to update profile", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == IMAGE_PICK_CODE && resultCode == Activity.RESULT_OK && data != null) {
            Uri imageUri = data.getData();
            profileImage.setImageURI(imageUri);

            // Upload image to Firebase Storage
            storageRef.putFile(imageUri).addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    storageRef.getDownloadUrl().addOnSuccessListener(uri -> {
                        userRef.child("profileImageUrl").setValue(uri.toString());
                        Toast.makeText(getActivity(), "Profile picture updated", Toast.LENGTH_SHORT).show();
                    });
                } else {
                    Toast.makeText(getActivity(), "Failed to upload profile picture", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_settings, container, false);
    }
}
