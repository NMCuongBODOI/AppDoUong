package com.example.appbanhang.Activity;

import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.CircleCrop;
import com.example.appbanhang.R;
import com.example.appbanhang.databinding.ActivityInfoBinding;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.HashMap;
import java.util.Map;

public class InfoActivity extends AppCompatActivity {
    private ActivityInfoBinding binding;
    private ProgressDialog progressDialog;
    private static final int PICK_IMAGE_REQUEST = 1;
    private Uri imageUri;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding=ActivityInfoBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        progressDialog=new ProgressDialog(this);
        initListener();
        loadAvatar();
    }
    private void loadAvatar() {
        Glide.with(this)
                .load(R.drawable.avartar_default)
                .circleCrop()
                .into(binding.avatar);
    }

    private void initListener() {
        binding.UpdateInfoBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                UpdateInfo();
            }
        });
        progressDialog.show();
        // Đọc địa chỉ từ Firestore
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        String userId=user.getUid();
        binding.NameViewIf.setText("Người tham gia ẩn danh");
        db.collection(userId).document(userId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String address = documentSnapshot.getString("address");
                        binding.AddressInfo.setText(address); // Hiển thị địa chỉ lên TextView

                        String name = documentSnapshot.getString("name");
                        binding.NameInfo.setText(name);
                        binding.NameViewIf.setText(name);
                        String gender = documentSnapshot.getString("gender");
                        binding.GenderInfo.setText(gender);

                        String phone = documentSnapshot.getString("phone");
                        binding.PhoneInfo.setText(phone);

                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Vui lòng điền thông tin!", Toast.LENGTH_SHORT).show();
                });
        progressDialog.dismiss();
        binding.BackInfo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent=new Intent(InfoActivity.this,MainActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }
    private void UpdateInfo() {
        String strName=binding.NameInfo.getText().toString().trim();
        String strGender=binding.GenderInfo.getText().toString().trim();
        String strPhone=binding.PhoneInfo.getText().toString().trim();
        String strAddress=binding.AddressInfo.getText().toString().trim();
        // Khởi tạo Firestore
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        String userId=user.getUid();
        // Lưu địa chỉ
        Map<String, Object> userMap = new HashMap<>();
        userMap.put("address", strAddress);
        userMap.put("name", strName);
        userMap.put("gender",strGender);
        userMap.put("phone",strPhone);
        db.collection(userId).document(userId).set(userMap, SetOptions.merge())
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Địa chỉ đã được lưu!", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Lỗi khi lưu địa chỉ!", Toast.LENGTH_SHORT).show();
                });


        db.collection(userId).document(userId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String address = documentSnapshot.getString("address");
                        binding.AddressInfo.setText(address); // Hiển thị địa chỉ lên TextView

                        String name = documentSnapshot.getString("name");
                        binding.NameInfo.setText(name);
                        binding.NameViewIf.setText(name);
                        String gender = documentSnapshot.getString("gender");
                        binding.GenderInfo.setText(gender);

                        String phone = documentSnapshot.getString("phone");
                        binding.PhoneInfo.setText(phone);

                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Vui lòng điền thông tin!", Toast.LENGTH_SHORT).show();
                });
    }


}