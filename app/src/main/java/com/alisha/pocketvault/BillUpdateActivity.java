package com.alisha.pocketvault;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.text.SimpleDateFormat;
import java.util.Calendar;

public class BillUpdateActivity extends AppCompatActivity {

    ImageView updateReceiptImage;
    Button updateBillButton;
    EditText updateBillName, updateBillAmount, updateBillDate, updateBillDesc;
    ImageButton datePickerUpdateButton;

    String billName;
    double billAmount;
    String billDate;
    String billDesc;
    String imageUrl;
    String key, oldImageURL;
    Uri uri;
    DatabaseReference databaseReference;
    StorageReference storageReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_bill_update);

        updateReceiptImage = findViewById(R.id.updateReceiptImage);
        updateBillButton = findViewById(R.id.updateBillButton);
        updateBillName = findViewById(R.id.updateBillName);
        updateBillAmount = findViewById(R.id.updateBillAmount);
        updateBillDate = findViewById(R.id.updateBillDate);
        updateBillDesc = findViewById(R.id.updateBillDesc);
        datePickerUpdateButton = findViewById(R.id.datePickerUpdateButton);

        // Activity result launcher for image selection
        ActivityResultLauncher<Intent> activityResultLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                new ActivityResultCallback<ActivityResult>() {
                    @Override
                    public void onActivityResult(ActivityResult result) {
                        if (result.getResultCode() == Activity.RESULT_OK) {

                            Intent data = result.getData();
                            uri = data.getData();
                            updateReceiptImage.setImageURI(uri);
                        } else {
                            Toast.makeText(BillUpdateActivity.this, "No Image Selected", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );

        // Get data from intent
        Bundle bundle = getIntent().getExtras();
        if (bundle != null) {
            Glide.with(BillUpdateActivity.this).load(bundle.getString("Image")).into(updateReceiptImage);

            updateBillName.setText(bundle.getString("Title"));
            updateBillAmount.setText(String.valueOf(bundle.getDouble("Amount")));
            updateBillDate.setText(bundle.getString("Date"));
            updateBillDesc.setText(bundle.getString("Description"));

            key = bundle.getString("Key");
            oldImageURL = bundle.getString("Image");
        }

        // Firebase reference
        databaseReference = FirebaseDatabase.getInstance().getReference("Bills").child(key);

        // Image selection
        updateReceiptImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent photoPicker = new Intent(Intent.ACTION_PICK);
                photoPicker.setType("image/*");
                activityResultLauncher.launch(photoPicker);
            }
        });

        // Date picker button
        datePickerUpdateButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePicker();
            }
        });

        // Update button
        updateBillButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                saveData();
            }
        });
    }

    // Show date picker dialog
    private void showDatePicker() {
        final Calendar calendar = Calendar.getInstance();
        new android.app.DatePickerDialog(
                BillUpdateActivity.this,
                (view, year, month, dayOfMonth) -> {
                    calendar.set(year, month, dayOfMonth);
                    SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy");
                    updateBillDate.setText(dateFormat.format(calendar.getTime()));
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        ).show();
    }

    public void saveData() {
        if (uri != null) {
            String fileName = uri.getLastPathSegment();
            if (fileName == null) {
                fileName = "bill_" + System.currentTimeMillis();
            }
            storageReference = FirebaseStorage.getInstance().getReference().child("Bills").child(fileName);

            // Show a progress dialog
            AlertDialog.Builder builder = new AlertDialog.Builder(BillUpdateActivity.this);
            builder.setCancelable(false);
            builder.setView(R.layout.progress_layout);
            AlertDialog dialog = builder.create();
            dialog.show();

            storageReference.putFile(uri).addOnSuccessListener(taskSnapshot -> {
                Task<Uri> uriTask = taskSnapshot.getStorage().getDownloadUrl();
                uriTask.addOnCompleteListener(urlTask -> {
                    dialog.dismiss(); // Dismiss dialog here

                    if (urlTask.isSuccessful()) {
                        Uri urlImage = urlTask.getResult();
                        if (urlImage != null) {
                            imageUrl = urlImage.toString();
                            updateData();
                        }
                    } else {
                        Toast.makeText(BillUpdateActivity.this, "Failed to get image URL", Toast.LENGTH_SHORT).show();
                    }
                });
            }).addOnFailureListener(e -> {
                dialog.dismiss(); // Ensure dialog is dismissed on failure
                Toast.makeText(BillUpdateActivity.this, "Failed to upload image: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            });
        } else {
            imageUrl = oldImageURL;
            updateData();
        }
    }

    public void updateData() {
        billName = updateBillName.getText().toString().trim();
        billAmount = Double.parseDouble(updateBillAmount.getText().toString().trim());
        billDate = updateBillDate.getText().toString().trim();
        billDesc = updateBillDesc.getText().toString().trim();

        // Use the current (new or old) image URL
        BillDataClass billDataClass = new BillDataClass(billName, billAmount, billDate, imageUrl, billDesc, key);

        databaseReference.setValue(billDataClass).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                if (uri != null && !imageUrl.equals(oldImageURL)) {
                    // Delete the old image if a new one was uploaded
                    StorageReference reference = FirebaseStorage.getInstance().getReferenceFromUrl(oldImageURL);
                    reference.delete();
                }
                Toast.makeText(BillUpdateActivity.this, "Bill Updated Successfully", Toast.LENGTH_SHORT).show();

                // Navigate back to BillDetailActivity with updated data
                Intent intent = new Intent(BillUpdateActivity.this, BillActivity.class);

                intent.putExtra("Title", billName);
                intent.putExtra("Amount", billAmount);
                intent.putExtra("Date", billDate);
                intent.putExtra("Description", billDesc);
                intent.putExtra("Image", imageUrl);
                intent.putExtra("Key", key);
                startActivity(intent);
                finish();
            }
        }).addOnFailureListener(e -> {
            Toast.makeText(BillUpdateActivity.this, e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }

}