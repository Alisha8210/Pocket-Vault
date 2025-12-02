package com.alisha.pocketvault;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.SearchView;
import android.widget.Toast;
import androidx.appcompat.widget.SearchView.OnQueryTextListener;  // Correct import

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;

import com.alisha.pocketvault.databinding.ActivityAllPdfsBinding;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.ArrayList;
import java.util.List;

public class AllPdfsActivity extends BaseActivity implements PdfFilesAdapter.PdfClickListener {  // Update here

    private ActivityAllPdfsBinding binding;
    private DatabaseReference databaseReference;
    private PdfFilesAdapter adapter;
    private List<PdfFile> pdfList = new ArrayList<>();
    private List<PdfFile> selectedPdfs = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityAllPdfsBinding.inflate(LayoutInflater.from(this));
        setContentView(binding.getRoot());

        databaseReference = FirebaseDatabase.getInstance().getReference().child("pdfs");

        setupToolbar();
        initRecyclerView();
        getAllPdfs();
        setupSearchView();
    }

    private void setupToolbar() {
        binding.pdftoolbar.setTitle("");
        setSupportActionBar(binding.pdftoolbar);

        binding.btnDelete.setOnClickListener(v -> {
            if (selectedPdfs.isEmpty()) {
                Toast.makeText(this, "No PDFs selected to delete", Toast.LENGTH_SHORT).show();
            } else {
                confirmDeletion();
            }
        });
    }

    private void confirmDeletion() {
        new AlertDialog.Builder(this)
                .setTitle("Delete PDFs")
                .setMessage("Are you sure you want to delete the selected PDFs?")
                .setPositiveButton("Yes", (dialog, which) -> deleteSelectedPdfs())
                .setNegativeButton("No", null)
                .show();
    }

    private void deleteSelectedPdfs() {
        for (PdfFile pdf : selectedPdfs) {
            // Delete from Firebase Storage
            StorageReference storageRef = FirebaseStorage.getInstance().getReferenceFromUrl(pdf.getDownloadUrl());
            storageRef.delete();

            // Delete from Firebase Database
            databaseReference.child(pdf.getFileName()).removeValue();
        }

        Toast.makeText(this, "Selected PDFs deleted", Toast.LENGTH_SHORT).show();
        selectedPdfs.clear();
        getAllPdfs(); // Refresh the list
    }

    private void setupSearchView() {
        binding.pdfsearchView.setOnQueryTextListener(new OnQueryTextListener() {  // Correct interface used here
            @Override
            public boolean onQueryTextSubmit(String query) {
                filterPdfs(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterPdfs(newText);
                return true;
            }
        });
    }

    private void filterPdfs(String query) {
        List<PdfFile> filteredList = new ArrayList<>();
        for (PdfFile pdf : pdfList) {
            if (pdf.getFileName().toLowerCase().contains(query.toLowerCase())) {
                filteredList.add(pdf);
            }
        }
        adapter.submitList(filteredList);
    }

    private void getAllPdfs() {
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                List<PdfFile> tempList = new ArrayList<>();

                for (DataSnapshot child : snapshot.getChildren()) {
                    PdfFile pdfFile = child.getValue(PdfFile.class);
                    if (pdfFile != null) {
                        tempList.add(pdfFile);
                    }
                }

                if (tempList.isEmpty()) {
                    Toast.makeText(AllPdfsActivity.this, "No PDF files found", Toast.LENGTH_LONG).show();
                }

                adapter.submitList(tempList);
                binding.progressBar.setVisibility(View.GONE);
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(AllPdfsActivity.this, error.getMessage(), Toast.LENGTH_LONG).show();
                binding.progressBar.setVisibility(View.GONE);
            }
        });
    }

    private void initRecyclerView() {
        binding.pdfsRecyclerView.setHasFixedSize(true);
        binding.pdfsRecyclerView.setLayoutManager(new GridLayoutManager(this, 2));

        adapter = new PdfFilesAdapter(this);  // This now correctly passes the listener
        binding.pdfsRecyclerView.setAdapter(adapter);
    }

    @Override
    public void onPdfClicked(PdfFile pdfFile) {
        Intent intent = new Intent(this, PdfViewerActivity.class);
        intent.putExtra("filename", pdfFile.getFileName());
        intent.putExtra("downloadUrl", pdfFile.getDownloadUrl());
        startActivity(intent);
    }
}
