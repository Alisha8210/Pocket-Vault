package com.alisha.pocketvault;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;


public class BillActivity extends AppCompatActivity {

    FloatingActionButton fabAddBill;
    DatabaseReference databaseReference;
    ValueEventListener eventListener;
    RecyclerView recyclerView;
    List<BillDataClass> billList;
    BillAdapter adapter;
    SearchView searchView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_bill);

        recyclerView = findViewById(R.id.billrecyclerView);
        fabAddBill = findViewById(R.id.fab_add_bill);
        searchView = findViewById(R.id.billsearchView);
        searchView.clearFocus();

        // Set up RecyclerView Layout Manager (adjust Grid or LinearLayout as needed)
        GridLayoutManager gridLayoutManager = new GridLayoutManager(BillActivity.this, 1);
        recyclerView.setLayoutManager(gridLayoutManager);

        // Progress Dialog setup
        AlertDialog.Builder builder = new AlertDialog.Builder(BillActivity.this);
        builder.setCancelable(false);
        builder.setView(R.layout.progress_layout); // Custom progress layout
        AlertDialog dialog = builder.create();
        dialog.show();

        // Initialize the billList and adapter
        billList = new ArrayList<>();
        adapter = new BillAdapter(BillActivity.this, billList);
        recyclerView.setAdapter(adapter);

        // Firebase Database reference
        databaseReference = FirebaseDatabase.getInstance().getReference("Bills");

        // Fetch data from Firebase
        eventListener = databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists() && snapshot.hasChildren()) {
                    billList.clear();
                    for (DataSnapshot itemSnapshot : snapshot.getChildren()) {
                        BillDataClass bill = itemSnapshot.getValue(BillDataClass.class);
                        if (bill != null) {
                            bill.setKey(itemSnapshot.getKey());
                            billList.add(bill);
                        }
                    }
                    adapter.notifyDataSetChanged();
                    dialog.dismiss();
                } else {
                    dialog.dismiss();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                dialog.dismiss();
            }
        });

        // Set up Search functionality
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                if (newText.isEmpty()) {
                    searchList("");
                } else {
                    searchList(newText);
                }
                return true;
            }
        });

        // Floating Action Button to add new bill
        fabAddBill.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(BillActivity.this, Upload_Bill_Activity.class);
                startActivity(intent);
            }
        });
    }

    // Search through the list of bills based on the title
    public void searchList(String text) {
        ArrayList<BillDataClass> searchList = new ArrayList<>();
        for (BillDataClass billDataClass : billList) {
            if (billDataClass.getBillName().toLowerCase().contains(text.toLowerCase())) {
                searchList.add(billDataClass);
            }
        }
        adapter.searchDataList(searchList);
    }
}