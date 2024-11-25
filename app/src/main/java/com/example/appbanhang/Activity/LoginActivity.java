package com.example.appbanhang.Activity;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.appbanhang.Helper.ManagmentCart;
import com.example.appbanhang.R;
import com.example.appbanhang.databinding.ActivityLoginBinding;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class LoginActivity extends BaseActivity {
    private ActivityLoginBinding binding;
    private ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding= ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        progressDialog=new ProgressDialog(this);
        initListener();

    }

    private void initListener() {
        binding.layouSignUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent=new Intent(LoginActivity.this,SignUpActivity.class);
                startActivity(intent);
            }
        });
        binding.Loginbtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                onClickLogin();

            }
        });
        binding.CheckMK.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                // Nếu checkbox được tích, hiển thị mật khẩu và chuyển màu thành xanh
                binding.LoginPassedt.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                binding.CheckMK.setButtonTintList(getResources().getColorStateList(R.color.blue));
            } else {
                // Nếu checkbox bỏ tích, ẩn mật khẩu và chuyển màu về xám
                binding.LoginPassedt.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                binding.CheckMK.setButtonTintList(getResources().getColorStateList(R.color.grey)); // Chuyển màu xám
            }
            binding.LoginPassedt.setSelection(binding.LoginPassedt.length());
        });
        binding.ResetPass.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent=new Intent(LoginActivity.this,ForgotPassActivity.class);
                startActivity(intent);
            }
        });
    }

    private void onClickLogin() {
        String strEmail = binding.LoginMailedt.getText().toString().trim();
        String strPass = binding.LoginPassedt.getText().toString().trim();

        // Kiểm tra nếu email hoặc mật khẩu rỗng
        if (strEmail.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập địa chỉ email", Toast.LENGTH_SHORT).show();
            return;
        }

        if (strPass.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập mật khẩu", Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseAuth auth = FirebaseAuth.getInstance();
        progressDialog.show();
        auth.signInWithEmailAndPassword(strEmail, strPass)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        progressDialog.dismiss();
                        if (task.isSuccessful()) {
                            // Đăng nhập thành công
                            Toast.makeText(LoginActivity.this, "Dang nhap thanh cong", Toast.LENGTH_SHORT).show();

                            FirebaseUser user = auth.getCurrentUser();
                            FirebaseFirestore db = FirebaseFirestore.getInstance();
                            if (user != null) {
                                checkRoleUser(user,db);
                            }
                            ManagmentCart cartManager = new ManagmentCart(LoginActivity.this);
                            cartManager.resetTinyDB();
                            cartManager.initItems();
                        } else {
                            // Đăng nhập thất bại
                            Toast.makeText(LoginActivity.this, "Tài khoản hoặc mật khẩu vừa nhập chưa chính xác", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    private void checkRoleUser(FirebaseUser user,FirebaseFirestore db) {

        String userId= user.getUid();


        db.collection("users").document(userId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {

                        String role=documentSnapshot.getString("role");
                        if (role !=null && role.equals("admin"))
                        {
                            Intent intent=new Intent(LoginActivity.this,AdminMainActivity.class);
                            startActivity(intent);
                            finishAffinity();
                        }
                        else
                        {
                            Intent intent=new Intent(LoginActivity.this,MainActivity.class);
                            startActivity(intent);
                            finishAffinity();
                        }
                    }
                        else
                        {
                            Intent intent=new Intent(LoginActivity.this,MainActivity.class);
                            startActivity(intent);
                            finishAffinity();
                        }


                })
                .addOnFailureListener(e -> {
                    Toast.makeText(LoginActivity.this, "Vui long thu lai sau", Toast.LENGTH_SHORT).show();

                });
    }



}