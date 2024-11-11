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
        String strEmail=binding.LoginMailedt.getText().toString().trim();
        String strPass=binding.LoginPassedt.getText().toString().trim();
        // Kiểm tra nếu email hoặc mật khẩu rỗng
        if (strEmail.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập địa chỉ email", Toast.LENGTH_SHORT).show();
            return; // Kết thúc hàm nếu email không hợp lệ
        }

        if (strPass.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập mật khẩu", Toast.LENGTH_SHORT).show();
            return; // Kết thúc hàm nếu mật khẩu không hợp lệ
        }
        FirebaseAuth auth=FirebaseAuth.getInstance();
        progressDialog.show();
        auth.signInWithEmailAndPassword(strEmail, strPass)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        progressDialog.dismiss();
                        if (task.isSuccessful()) {
                            // Sign in success, update UI with the signed-in user's information

                            FirebaseUser user = auth.getCurrentUser();
                            updateUI(user);
                            ManagmentCart cartManager = new ManagmentCart(LoginActivity.this);
                            cartManager.resetTinyDB();
                            cartManager.initItems();
                        } else {
                            // If sign in fails, display a message to the user.

                            Toast.makeText(LoginActivity.this, "Tài khoản hoặc mật khẩu vừa nhập chưa chính xác",
                                    Toast.LENGTH_SHORT).show();

                        }
                    }
                });
    }

    private void updateUI(FirebaseUser user) {

        if (user != null) {
            Toast.makeText(this, "Đăng nhập thành công!", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            startActivity(intent);
            finishAffinity();
        } else {
            Toast.makeText(this, "Vui lòng thử lại.", Toast.LENGTH_SHORT).show();
        }
    }
}