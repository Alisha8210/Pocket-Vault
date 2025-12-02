package com.alisha.pocketvault;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class Upload_Bill_Activity extends AppCompatActivity {

    ImageView uploadImage;
    Button saveButton;
    EditText etBillName, etBillAmount, etBillDate, etBillDesc;
    ImageButton datePickerButton;
    String imageURL;
    Uri uri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_upload_bill);

        uploadImage = findViewById(R.id.uploadReceipt);
        etBillName = findViewById(R.id.etBillName);
        etBillAmount = findViewById(R.id.etBillAmount);
        etBillDate = findViewById(R.id.etBillDate);
        datePickerButton = findViewById(R.id.datePickerButton);
        saveButton = findViewById(R.id.saveBill);
        etBillDesc = findViewById(R.id.etBillDesc);

        ActivityResultLauncher<Intent> activityResultLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                new ActivityResultCallback<ActivityResult>() {
                    @Override
                    public void onActivityResult(ActivityResult result) {
                        if (result.getResultCode() == Activity.RESULT_OK) {
                            Intent data = result.getData();
                            uri = data.getData();
                            uploadImage.setImageURI(uri);
                        } else {
                            Toast.makeText(Upload_Bill_Activity.this, "No Image Selected", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );

        uploadImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent photoPicker = new Intent(Intent.ACTION_PICK);
                photoPicker.setType("image/*");
                activityResultLauncher.launch(photoPicker);
            }
        });

        datePickerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePickerDialog();
            }
        });

        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                saveData();
            }
        });
    }

    private void showDatePickerDialog() {
        final Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(Upload_Bill_Activity.this, new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker view, int selectedYear, int selectedMonth, int selectedDay) {
                // Date format is updated after user selects a date
                Calendar selectedDate = Calendar.getInstance();
                selectedDate.set(selectedYear, selectedMonth, selectedDay);
                SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy");
                etBillDate.setText(dateFormat.format(selectedDate.getTime()));
            }
        }, year, month, day);

        datePickerDialog.show();
    }

    public void saveData() {

        String fileName = "bill_" + System.currentTimeMillis() + ".jpg";

        StorageReference storageReference = FirebaseStorage.getInstance().getReference().child("Bills").child(fileName);

        AlertDialog.Builder builder = new AlertDialog.Builder(Upload_Bill_Activity.this);
        builder.setCancelable(false);
        builder.setView(R.layout.progress_layout);
        AlertDialog dialog = builder.create();
        dialog.show();

        storageReference.putFile(uri).addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
            @Override
            public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {

                Task<Uri> uriTask = taskSnapshot.getStorage().getDownloadUrl();
                uriTask.addOnCompleteListener(new OnCompleteListener<Uri>() {
                    @Override
                    public void onComplete(@NonNull Task<Uri> task) {
                        if (task.isSuccessful()) {
                            Uri urlImage = task.getResult();
                            imageURL = urlImage.toString();
                            uploadData();
                        } else {
                            Toast.makeText(Upload_Bill_Activity.this, "Failed to get URL", Toast.LENGTH_SHORT).show();
                        }
                            dialog.dismiss();
                        }
                    });
                }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(Upload_Bill_Activity.this, "Upload Failed", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                    }

                });

    }

    public void uploadData() {

        String billName = etBillName.getText().toString();
        String billAmountStr = etBillAmount.getText().toString();
        String billDate = etBillDate.getText().toString();
        String billDesc = etBillDesc.getText().toString();
        String key = FirebaseDatabase.getInstance().getReference().push().getKey();

        double billAmount = 0.0;
        try {
            billAmount = Double.parseDouble(billAmountStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid bill amount", Toast.LENGTH_SHORT).show();
            return;
        }


        BillDataClass dataClass = new BillDataClass(billName, billAmount, billDate, imageURL, billDesc, key);

        String currentDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Calendar.getInstance().getTime());

        FirebaseDatabase.getInstance().getReference("Bills").child(currentDate)
                .setValue(dataClass).addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()) {
                            Toast.makeText(Upload_Bill_Activity.this, "Saved", Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            Toast.makeText(Upload_Bill_Activity.this, "Failed to save bill", Toast.LENGTH_SHORT).show();
                        }
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(Upload_Bill_Activity.this, e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
