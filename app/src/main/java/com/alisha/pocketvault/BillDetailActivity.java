package com.alisha.pocketvault;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import com.bumptech.glide.Glide;
import com.github.clans.fab.FloatingActionButton;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.Locale;

public class BillDetailActivity extends AppCompatActivity {

    TextView billAmount, detailTitle, billDate, billDesc;
    ImageView detailImage;
    FloatingActionButton deleteButton, editButton;
    String key = "";
    String imageUrl = "";


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_bill_detail);

        detailTitle = findViewById(R.id.billdetailTitle);
        billAmount = findViewById(R.id.billdetailAmount);
        billDate = findViewById(R.id.billdetailDate);
        billDesc = findViewById(R.id.billdetailDesc);
        detailImage = findViewById(R.id.billdetailImage);
        deleteButton = findViewById(R.id.billdeleteButton);
        editButton = findViewById(R.id.billeditButton);

        Bundle bundle = getIntent().getExtras();
        if (bundle != null){
            detailTitle.setText(bundle.getString("Title"));

            double amount = bundle.getDouble("Amount", 0.0); // Default to 0.0 if key is missing
            billAmount.setText(String.format(Locale.getDefault(), "%.2f", amount));

            billDate.setText(bundle.getString("Date"));

            String description = bundle.getString("Description");
            if (description != null && !description.isEmpty()) {
                billDesc.setText(description);
            } else {
                billDesc.setVisibility(View.GONE);
            }

            key = bundle.getString("Key");
            imageUrl = bundle.getString("Image");
            Glide.with(this).load(imageUrl).into(detailImage);
        }

        deleteButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                final DatabaseReference reference = FirebaseDatabase.getInstance().getReference("Bills");
                FirebaseStorage storage = FirebaseStorage.getInstance();

                StorageReference storageReference = storage.getReferenceFromUrl(imageUrl);
                storageReference.delete().addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused) {
                        reference.child(key).removeValue();
                        Toast.makeText(BillDetailActivity.this, "Deleted", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(getApplicationContext(), BillActivity.class));
                        finish();
                    }
                });
            }
        });

        editButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(BillDetailActivity.this, BillUpdateActivity.class)
                        .putExtra("Title", detailTitle.getText().toString())
                        .putExtra("Description", billDesc.getText().toString())
                        .putExtra("Amount", Double.parseDouble(billAmount.getText().toString()))
                        .putExtra("Date", billDate.getText().toString())
                        .putExtra("Image", imageUrl)
                        .putExtra("Key", key);
                startActivity(intent);
            }
        });

    }
}