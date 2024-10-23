package com.example.appbanhang.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bumptech.glide.Glide;
import com.example.appbanhang.Adapter.PicListAdapter;
import com.example.appbanhang.Adapter.WeightAdapter;
import com.example.appbanhang.Helper.ManagmentCart;
import com.example.appbanhang.R;
import com.example.appbanhang.databinding.ActivityDetailBinding;
import com.example.appbanhang.module.ItemsModel;

import java.util.ArrayList;

public class DetailActivity extends BaseActivity{
    private ActivityDetailBinding binding;
    private ItemsModel item;
    private int numberOrder=1;
    private ManagmentCart managmentCart;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding=ActivityDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        managmentCart=new ManagmentCart(this);

        getBundleExtra();
        initLists();

        Window window=getWindow();
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        View decor=window.getDecorView();
        decor.setSystemUiVisibility(0);
    }

    private void initLists() {
        ArrayList<String> weightList=new ArrayList<>();
        weightList.addAll(item.getSize());
        binding.weightList.setAdapter(new WeightAdapter(weightList));
        binding.weightList.setLayoutManager(new LinearLayoutManager(this,LinearLayoutManager.HORIZONTAL,false));


        ArrayList<String> picList=new ArrayList<>();
        picList.addAll(item.getPicUrl());
        Glide.with(this)
                .load(picList.get(0))
                .into(binding.picMain);
        binding.picList.setAdapter(new PicListAdapter(picList,binding.picMain));
        binding.picList.setLayoutManager(new LinearLayoutManager(this,LinearLayoutManager.HORIZONTAL,false));
    }

    private void getBundleExtra() {
        item = (ItemsModel) getIntent().getSerializableExtra("object");
        binding.titleTxt.setText(item.getTitle());
        binding.descriptionTxt.setText(item.getDescription());
        binding.priceTxt.setText(item.getPrice()+" VNĐ");
        binding.ratingTxt.setText(item.getRating()+" ");
        binding.AddCartBtn.setOnClickListener(view -> {
            item.setNumberInCart(numberOrder);
            managmentCart.insertItems(item);
        });

        binding.backbtn.setOnClickListener(view -> startActivity(new Intent(DetailActivity.this,MainActivity.class)));
        binding.cartBtn.setOnClickListener(view -> {
                    if (managmentCart.getListCart().isEmpty())
                    {
                        startActivity(new Intent(DetailActivity.this,CartActivity.class));
                    }
                    else {
                        Toast.makeText(DetailActivity.this,"Giỏ hàng trống",Toast.LENGTH_SHORT).show();
                    }
        }
        );


    }
}