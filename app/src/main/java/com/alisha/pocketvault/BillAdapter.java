package com.alisha.pocketvault;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.bumptech.glide.Glide;

import java.util.List;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

public class BillAdapter extends RecyclerView.Adapter<BillAdapter.BillViewHolder> {

    private Context context;
    private List<BillDataClass> billList;

    public BillAdapter(Context context, List<BillDataClass> billList) {
        this.context = context;
        this.billList = billList;
    }

    @NonNull
    @Override
    public BillViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_bill, parent, false);
        return new BillViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BillViewHolder holder, int position) {
        BillDataClass bill = billList.get(position);

        Glide.with(context)
                .load(bill.getImageURL())
                .into(holder.billImage);

        holder.billName.setText(billList.get(position).getBillName());

        holder.billCard.setOnClickListener(v -> {

            Intent intent = new Intent(context, BillDetailActivity.class);
            intent.putExtra("Title", bill.getBillName());
            intent.putExtra("Description", bill.getBillDesc());
            intent.putExtra("Amount", bill.getBillAmount());
            intent.putExtra("Date", bill.getBillDate());
            intent.putExtra("Image", bill.getImageURL());
            intent.putExtra("Key", bill.getKey());

            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return billList.size();
    }

    public void searchDataList(List<BillDataClass> searchList) {
        billList.clear();
        billList.addAll(searchList);
        notifyDataSetChanged();
    }


    public static class BillViewHolder extends RecyclerView.ViewHolder {

        com.google.android.material.imageview.ShapeableImageView billImage;
        TextView billName, billDesc;
        CardView billCard;


        public BillViewHolder(@NonNull View itemView) {
            super(itemView);

            // Initialize views from the XML
            billImage = itemView.findViewById(R.id.billrecImage);
            billName = itemView.findViewById(R.id.Billname);
            billCard = itemView.findViewById(R.id.billCard);



        }
    }
}