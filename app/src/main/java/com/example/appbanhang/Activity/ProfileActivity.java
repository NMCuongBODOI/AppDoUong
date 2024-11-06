package com.example.appbanhang.Activity;

import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.appbanhang.R;
import com.example.appbanhang.databinding.ActivityProfileBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class ProfileActivity extends BaseActivity {
    private ActivityProfileBinding binding;
    private ProgressDialog progressDialog;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding=ActivityProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        progressDialog=new ProgressDialog(this);
        initNameView();

        initListener();
    }

    private void initNameView() {
        progressDialog.show();
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        String userId=user.getUid();
        binding.NameViewPF.setText("Người tham gia ẩn danh");
        db.collection(userId).document(userId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {


                        String name = documentSnapshot.getString("name");
                        binding.NameViewPF.setText(name);


                    }
                })
                .addOnFailureListener(e -> {

                });
        progressDialog.dismiss();
    }

    private void initListener() {
        binding.SignOutPF.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                FirebaseAuth.getInstance().signOut();
                Intent intent=new Intent(ProfileActivity.this,LoginActivity.class);
                startActivity(intent);
                finishAffinity();
            }
        });
        binding.InfoPF.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent=new Intent(ProfileActivity.this,InfoActivity.class);
                startActivity(intent);
                finish();
            }
        });
        binding.backPF.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent=new Intent(ProfileActivity.this,MainActivity.class);
                startActivity(intent);
                finishAffinity();
            }
        });

        binding.contactSupportButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Địa chỉ email hỗ trợ
                String email = "cuongbx0123@gmail.com";
                String subject = "Hỗ trợ ứng dụng";
                String body = "Xin vui lòng mô tả vấn đề của bạn ở đây...";

                // Tạo Intent để gửi email
                Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
                emailIntent.setData(Uri.parse("mailto:" + email));
                emailIntent.putExtra(Intent.EXTRA_SUBJECT, subject);
                emailIntent.putExtra(Intent.EXTRA_TEXT, body);

                try {
                    // Mở ứng dụng email
                    startActivity(Intent.createChooser(emailIntent, "Chọn ứng dụng email..."));
                } catch (android.content.ActivityNotFoundException ex) {
                    Toast.makeText(ProfileActivity.this, "Không tìm thấy ứng dụng email nào.", Toast.LENGTH_SHORT).show();
                }
            }
        });


        binding.shareOnFacebookButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Link của ứng dụng trên Google Play (thay thế "com.example.app" bằng package name của bạn)
                String appLink = "https://github.com/ngan21124/BTLJava";

                // Intent để chia sẻ link
                Intent shareIntent = new Intent(Intent.ACTION_SEND);
                shareIntent.setType("text/plain");
                shareIntent.putExtra(Intent.EXTRA_TEXT, "Hãy thử ứng dụng này: " + appLink);

                try {
                    // Kiểm tra nếu ứng dụng Facebook đã cài đặt
                    shareIntent.setPackage("com.facebook.katana");
                    startActivity(shareIntent);
                } catch (Exception e) {
                    // Nếu Facebook chưa được cài đặt, mở Intent chia sẻ mặc định
                    startActivity(Intent.createChooser(shareIntent, "Chia sẻ ứng dụng qua"));
                }
            }
        });


    }
}