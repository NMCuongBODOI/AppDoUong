package com.example.appbanhang.Activity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.example.appbanhang.Activity.BaseActivity;
import com.example.appbanhang.databinding.ActivityAddVoucherBinding;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

public class AddVoucherActivity extends BaseActivity {


    private FirebaseFirestore db;
    private ActivityAddVoucherBinding binding;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding=ActivityAddVoucherBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());


        db = FirebaseFirestore.getInstance();

        binding.btnAddVoucher.setOnClickListener(view -> addVoucherToFirestore());
    }

    private void addVoucherToFirestore() {
        String description = binding.etVoucherDescription.getText().toString().trim();
        String code = binding.etVoucherCode.getText().toString().trim();
        String discountStr =binding.etVoucherDiscount.getText().toString().trim();

        if (code.isEmpty() || description.isEmpty() || discountStr.isEmpty()) {
            Toast.makeText(this, "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            return;
        }



        Map<String, Object> voucher = new HashMap<>();
        voucher.put("code", code);
        voucher.put("description", description);
        voucher.put("discount", discountStr);

        db.collection("vouchers").document(code).set(voucher, SetOptions.merge())
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Voucher da duoc them", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Lỗi khi lưu!", Toast.LENGTH_SHORT).show();
                });

    }
}
