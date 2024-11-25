package com.example.appbanhang.Activity;

import static androidx.core.content.ContentProviderCompat.requireContext;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.appbanhang.R;
import com.example.appbanhang.databinding.ActivityPayBinding;
import com.example.appbanhang.model.CreateOrder;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import org.json.JSONObject;

import vn.zalopay.sdk.ZaloPayError;
import vn.zalopay.sdk.ZaloPaySDK;
import vn.zalopay.sdk.listeners.PayOrderListener;

public class PayActivity extends BaseActivity {
    private ActivityPayBinding binding;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding=ActivityPayBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        String total = getIntent().getStringExtra("totalAmount");
        String[]list=total.split("\\s+");
        binding.tvTotalAmount.setText("Tổng tiền: "+list[1]);
        binding.tvTax.setText("Voucher: "+list[0]);
        binding.tvFinalTotal.setText("Tổng thanh toán: "+(Integer.parseInt(list[1])-Integer.parseInt(list[0])+10000));
        initPay();
        initBack();
    }
    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        ZaloPaySDK.getInstance().onResult(intent);
    }
    private void initBack() {
        binding.btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
    }

    private void initPay() {
        binding.btnPay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                createHoaDon();
            }
        });
    }
    private void createHoaDon() {

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        String userId=user.getUid();
        db.collection("users").document(userId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String address = (documentSnapshot.getString("address"));

                        String name = documentSnapshot.getString("name");
                        String gender = documentSnapshot.getString("gender");

                        String phone = documentSnapshot.getString("phone");

                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(PayActivity.this, "Vui lòng điền thông tin ở phần Profile", Toast.LENGTH_SHORT).show();
                });
        CreateOrder orderApi = new CreateOrder();
        try {
            String total = getIntent().getStringExtra("totalAmount");
            String[]list=total.split("\\s+");
            int totalAmount=Integer.parseInt(list[1])-Integer.parseInt(list[0])+10000;
            JSONObject data = orderApi.createOrder(String.valueOf(totalAmount));
            String code = data.getString("return_code");
            Log.d("test",code);
            if (code.equals("1")) {
                String token=data.getString("zp_trans_token");
                Log.d("test",token);
                ZaloPaySDK.getInstance().payOrder(PayActivity.this, token, "demozpdk://app", new PayOrderListener() {
                    @Override
                    public void onPaymentSucceeded(String s, String s1, String s2) {
                        Intent intent=new Intent(PayActivity.this,DoneActivity.class);
                        startActivity(intent);
                    }

                    @Override
                    public void onPaymentCanceled(String s, String s1) {
                    }

                    @Override
                    public void onPaymentError(ZaloPayError zaloPayError, String s, String s1) {
                    }
                });

            }
        } catch (Exception e) {
            e.printStackTrace();
        }


    }
}