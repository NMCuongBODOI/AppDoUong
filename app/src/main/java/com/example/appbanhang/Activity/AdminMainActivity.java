package com.example.appbanhang.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.appbanhang.Activity.InvoiceListActivity;
import com.example.appbanhang.R;
import com.example.appbanhang.databinding.ActivityAdminMainBinding;

public class AdminMainActivity extends BaseActivity {
    private ActivityAdminMainBinding binding;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding=ActivityAdminMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        initListener();
    }

    private void initListener() {

        binding.addDataButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent=new Intent(AdminMainActivity.this,DataActivity.class);
                startActivity(intent);
            }
        });
        binding.AddVoucherbtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent=new Intent(AdminMainActivity.this,AddVoucherActivity.class);
                startActivity(intent);
            }
        });
        binding.BackADM.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(AdminMainActivity.this,MainActivity.class));
            }
        });
        binding.showInvoicesButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent=new Intent(AdminMainActivity.this, InvoiceListActivity.class);
                startActivity(intent);
            }
        });
    }

}