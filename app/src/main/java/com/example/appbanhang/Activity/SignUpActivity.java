package com.example.appbanhang.Activity;

import static android.content.ContentValues.TAG;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Toast;
import androidx.annotation.NonNull;
import android.util.Log;

import com.example.appbanhang.R;
import com.google.android.gms.tasks.Task;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.example.appbanhang.databinding.ActivitySignUpBinding;
import com.google.android.gms.tasks.OnCompleteListener;

public class SignUpActivity extends AppCompatActivity {
    private ActivitySignUpBinding binding;
    private ProgressDialog progressDialog;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding= ActivitySignUpBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        progressDialog=new ProgressDialog(this);
        initListener();


    }

    private void initListener() {
        binding.layoutToLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent=new Intent(SignUpActivity.this,LoginActivity.class);
                startActivity(intent);
                finish();
            }
        });
        binding.SignUpBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onClickSignUp();
            }
        });
        binding.CheckMKSignUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                binding.CheckMKSignUp.setOnCheckedChangeListener((buttonView, isChecked) -> {
                    if (isChecked) {
                        // Nếu checkbox được tích, hiển thị mật khẩu và chuyển màu thành xanh
                        binding.edtPass.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                        binding.edtConfirmPass.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                        binding.CheckMKSignUp.setButtonTintList(getResources().getColorStateList(R.color.blue));
                    } else {
                        // Nếu checkbox bỏ tích, ẩn mật khẩu và chuyển màu về xám
                        binding.edtPass.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                        binding.edtConfirmPass.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                        binding.CheckMKSignUp.setButtonTintList(getResources().getColorStateList(R.color.grey)); // Chuyển màu xám
                    }
                    binding.edtPass.setSelection(binding.edtPass.length());
                });
            }
        });
    }

    private void onClickSignUp() {
        String strEmail=binding.edtMail.getText().toString().trim();
        String strPass=binding.edtPass.getText().toString().trim();
        String strComfirmPass=binding.edtConfirmPass.getText().toString().trim();
        // Kiểm tra nếu email hoặc mật khẩu rỗng
        if (strEmail.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập địa chỉ email", Toast.LENGTH_SHORT).show();
            return; // Kết thúc hàm nếu email không hợp lệ
        }

        if (strPass.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập mật khẩu", Toast.LENGTH_SHORT).show();
            return; // Kết thúc hàm nếu mật khẩu không hợp lệ
        }
        if (strPass.compareTo(strComfirmPass)!=0)
        {
            Toast.makeText(this, "Vui lòng kiểm tra lại mật khẩu", Toast.LENGTH_SHORT).show();
            return;
        }
        FirebaseAuth auth=FirebaseAuth.getInstance();
        progressDialog.show();
        auth.createUserWithEmailAndPassword(strEmail, strPass)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        progressDialog.dismiss();
                        if (task.isSuccessful()) {
                            // Sign in success, update UI with the signed-in user's information

                            FirebaseUser user = auth.getCurrentUser();
                            updateUI(user);
                        } else {
                            // If sign in fails, display a message to the user.

                            Toast.makeText(SignUpActivity.this, "Authentication failed.",
                                    Toast.LENGTH_SHORT).show();

                        }
                    }
                });
    }

    private void updateUI(FirebaseUser user) {

        if (user != null) {
            // Người dùng đăng ký thành công, chuyển đến trang chính hoặc cập nhật giao diện
            Toast.makeText(this, "Đăng ký thành công!", Toast.LENGTH_SHORT).show();
            // Ví dụ: Chuyển sang MainActivity
            Intent intent = new Intent(SignUpActivity.this, LoginActivity.class);
            startActivity(intent);
            finishAffinity();
        } else {
            // Đăng ký thất bại, có thể thông báo lỗi hoặc giữ nguyên giao diện đăng ký
            Toast.makeText(this, "Vui lòng thử lại.", Toast.LENGTH_SHORT).show();
        }


    }
}