package com.alisha.pocketvault;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

public class PdfFilesAdapter extends ListAdapter<PdfFile, PdfFilesAdapter.PdfFilesViewHolder> {

    private final PdfClickListener listener;

    // Constructor now accepts PdfClickListener directly
    public PdfFilesAdapter(PdfClickListener listener) {
        super(new PdfDiffCallback());
        this.listener = listener;
    }

    // ViewHolder class
    public class PdfFilesViewHolder extends RecyclerView.ViewHolder {
        TextView fileName;

        public PdfFilesViewHolder(@NonNull View itemView) {
            super(itemView);
            fileName = itemView.findViewById(R.id.fileName);  // Ensure fileName matches the ID in each_pdf_item.xml

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    listener.onPdfClicked(getItem(position));  // Trigger the click event from the activity
                }
            });
        }

        public void bind(PdfFile data) {
            fileName.setText(data.getFileName());
        }
    }

    @NonNull
    @Override
    public PdfFilesViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.each_pdf_item, parent, false);
        return new PdfFilesViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull PdfFilesViewHolder holder, int position) {
        PdfFile pdfFile = getItem(position);
        holder.bind(pdfFile);
    }

    // Interface for click handling
    public interface PdfClickListener {
        void onPdfClicked(PdfFile pdfFile);
    }

    // DiffUtil callback for efficient updates
    static class PdfDiffCallback extends DiffUtil.ItemCallback<PdfFile> {
        @Override
        public boolean areItemsTheSame(@NonNull PdfFile oldItem, @NonNull PdfFile newItem) {
            return oldItem.getDownloadUrl().equals(newItem.getDownloadUrl());
        }

        @Override
        public boolean areContentsTheSame(@NonNull PdfFile oldItem, @NonNull PdfFile newItem) {
            return oldItem.equals(newItem);  // This uses the overridden equals() method for content comparison
        }
    }
}
