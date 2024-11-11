package com.example.appbanhang.Adapter;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.CenterInside;
import com.bumptech.glide.request.RequestOptions;
//import com.example.appbanhang.Activity.DetailActivity;

import com.example.appbanhang.Activity.ProductDetailBottomSheet;
import com.example.appbanhang.Helper.ManagmentCart;
import com.example.appbanhang.databinding.ViewholderBestsellerBinding;
import com.example.appbanhang.databinding.ViewholderCategoryBinding;
import com.example.appbanhang.module.ItemsModel;
import com.google.android.material.bottomsheet.BottomSheetBehavior;

import java.util.List;

public class BestSellerAdapter extends RecyclerView.Adapter<BestSellerAdapter.ViewHolder> {
    private List<ItemsModel> items;

    public BestSellerAdapter(List<ItemsModel> items) {
        this.items = items;
    }

    private Context context;


    @NonNull
    @Override
    public BestSellerAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context=parent.getContext();
        ViewholderBestsellerBinding binding=ViewholderBestsellerBinding.inflate(
                LayoutInflater.from(context),parent,false
        );

        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull BestSellerAdapter.ViewHolder holder, int position) {
        ItemsModel item=items.get(position);
        holder.binding.titleTxt.setText(item.getTitle());
        holder.binding.priceTxt.setText(item.getPrice()+" VNĐ");
        holder.binding.ratingTxt.setText(String.valueOf(item.getRating()));

        Glide.with(context)
                .load(item.getPicUrl().get(0))
                .apply(new RequestOptions().transform(new CenterInside()))
                .into(holder.binding.picBestSeller);
        holder.itemView.setOnClickListener(view -> {
            ProductDetailBottomSheet bottomSheet = new ProductDetailBottomSheet(item);
            bottomSheet.show(((AppCompatActivity) context).getSupportFragmentManager(), bottomSheet.getTag());
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder{
        ViewholderBestsellerBinding binding;
        public ViewHolder(ViewholderBestsellerBinding binding) {
            super(binding.getRoot());
            this.binding=binding;
        }
    }
}
