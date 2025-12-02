package com.alisha.pocketvault;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;

public class MyAdapter extends RecyclerView.Adapter<MyAdapter.MyViewHolder> {
    private final Context context;
    private List<DataClass> dataList;

    public MyAdapter(Context context, List<DataClass> dataList) {
        this.context = context;
        this.dataList = dataList;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_bill, parent, false);
        return new MyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        DataClass data = dataList.get(position);

        Glide.with(context)
                .load(data.getDataImage())
                .into(holder.dataImage);

        holder.dataTitle.setText(data.getDataTitle());

        holder.dataCard.setOnClickListener(v -> {

            Intent intent = new Intent(context, DetailActivity.class);
            intent.putExtra("Title", data.getDataTitle());
            intent.putExtra("Description", data.getDataDesc());
            intent.putExtra("Image", data.getDataImage());
            intent.putExtra("Key", data.getKey());

            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return dataList.size();
    }

    public void searchDataList(List<DataClass> searchList) {
        dataList.clear();
        dataList.addAll(searchList);
        notifyDataSetChanged();
    }

    public static class MyViewHolder extends RecyclerView.ViewHolder {

        com.google.android.material.imageview.ShapeableImageView dataImage;
        TextView dataTitle;
        CardView dataCard;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);

            // Initialize views from the XML
            dataImage = itemView.findViewById(R.id.billrecImage);
            dataTitle = itemView.findViewById(R.id.Billname);
            dataCard = itemView.findViewById(R.id.billCard);
        }
    }
}
