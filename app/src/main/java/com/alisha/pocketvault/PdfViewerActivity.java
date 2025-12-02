package com.alisha.pocketvault;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.alisha.pocketvault.databinding.ActivityPdfViewerBinding;

public class PdfViewerActivity extends BaseActivity {

    private ActivityPdfViewerBinding binding;
    private String fileName;
    private String downloadUrl;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityPdfViewerBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Retrieve the PDF name and download URL from the Intent
        Intent intent = getIntent();
        fileName = intent.getStringExtra("filename");
        downloadUrl = intent.getStringExtra("downloadUrl");
        String pdfDescription = intent.getStringExtra("pdfDescription");

        // Set the file name in the TextView
        binding.pdfName.setText(fileName);
        binding.pdfDescription.setText(pdfDescription);

        // Set up the download button click listener
        binding.floatingActionButton.setOnClickListener(v -> downloadPdf());

    }

    private void downloadPdf() {
        if (downloadUrl != null) {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse(downloadUrl));
            startActivity(intent);
            Toast.makeText(this, "Downloading " + fileName, Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Download URL not available", Toast.LENGTH_SHORT).show();
        }
    }
}

