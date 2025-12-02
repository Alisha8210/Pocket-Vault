package com.alisha.pocketvault;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.documentfile.provider.DocumentFile;

import com.alisha.pocketvault.databinding.ActivityDocumentBinding;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

public class DocumentActivity extends BaseActivity {

    private ActivityDocumentBinding binding;
    private Uri pdfFileUri = null;
    private StorageReference storageReference;
    private DatabaseReference databaseReference;

    private final ActivityResultLauncher<String> launcher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                pdfFileUri = uri;
                if (uri != null) {
                    DocumentFile documentFile = DocumentFile.fromSingleUri(this, uri);
                    String fileName = (documentFile != null) ? documentFile.getName() : "Unknown file";
                    binding.fileName.setText(fileName);
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        init();
        initClickListeners();
    }

    private void init() {
        binding = ActivityDocumentBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialize Firebase references
        storageReference = FirebaseStorage.getInstance().getReference().child("pdfs");
        databaseReference = FirebaseDatabase.getInstance().getReference().child("pdfs");
    }

    private void initClickListeners() {
        binding.selectPdfButton.setOnClickListener(v -> launcher.launch("application/pdf"));

        binding.uploadBtn.setOnClickListener(v -> {
            if (pdfFileUri != null) {
                uploadPdfFileToFirebase();
            } else {
                Toast.makeText(this, "Please select a PDF first", Toast.LENGTH_SHORT).show();
            }
        });

        binding.showAllBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DocumentActivity.this, AllPdfsActivity.class);
                startActivity(intent);
            }
        });
    }

    private void uploadPdfFileToFirebase() {
        String fileName = binding.fileName.getText().toString();
        String description = binding.pdfDescription.getText().toString();

        StorageReference mStorageRef = storageReference.child(System.currentTimeMillis() + "/" + fileName);

        if (pdfFileUri != null) {
            mStorageRef.putFile(pdfFileUri).addOnSuccessListener(taskSnapshot -> {
                mStorageRef.getDownloadUrl().addOnSuccessListener(downloadUri -> {
                    PdfFile pdfFile = new PdfFile(fileName, downloadUri.toString(), description);
                    String pushKey = databaseReference.push().getKey();

                    if (pushKey != null) {
                        databaseReference.child(pushKey).setValue(pdfFile)
                                .addOnSuccessListener(aVoid -> {
                                    Toast.makeText(this, "Uploaded Successfully", Toast.LENGTH_SHORT).show();
                                    if (binding.progressBar.getVisibility() == View.VISIBLE)
                                        binding.progressBar.setVisibility(View.GONE);
                                    resetFileSelection();

                                    Intent intent = new Intent(DocumentActivity.this, PdfViewerActivity.class);
                                    intent.putExtra("filename", fileName);
                                    intent.putExtra("downloadUrl", downloadUri.toString());
                                    intent.putExtra("pdfDescription", description); // Add the description to the intent
                                    startActivity(intent);
                                })
                                .addOnFailureListener(err -> {
                                    resetFileSelection();
                                    Toast.makeText(this, err.getMessage(), Toast.LENGTH_SHORT).show();
                                    if (binding.progressBar.getVisibility() == View.VISIBLE)
                                        binding.progressBar.setVisibility(View.GONE);
                                });
                    }
                });
            }).addOnProgressListener(taskSnapshot -> {
                int uploadingPercent = (int) ((100.0 * taskSnapshot.getBytesTransferred()) / taskSnapshot.getTotalByteCount());
                binding.progressBar.setProgress(uploadingPercent);
                if (binding.progressBar.getVisibility() != View.VISIBLE)
                    binding.progressBar.setVisibility(View.VISIBLE);
            }).addOnFailureListener(err -> {
                if (binding.progressBar.getVisibility() == View.VISIBLE)
                    binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(this, err.getMessage(), Toast.LENGTH_SHORT).show();
            });
        }
    }

    private void resetFileSelection() {
        pdfFileUri = null;
        binding.fileName.setText(getResources().getString(R.string.no_pdf_file_selected_yet));
    }
}
