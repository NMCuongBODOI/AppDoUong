package com.example.appbanhang.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.os.StrictMode;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import org.json.JSONObject;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.appbanhang.Adapter.CartAdapter;
import com.example.appbanhang.Helper.ChangeNumberItemsListener;
import com.example.appbanhang.Helper.ManagmentCart;
import com.example.appbanhang.Helper.VoucherList;
import com.example.appbanhang.R;
import com.example.appbanhang.databinding.FragmentCartBinding;
import com.example.appbanhang.model.CreateOrder;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import vn.zalopay.sdk.Environment;
import vn.zalopay.sdk.ZaloPayError;
import vn.zalopay.sdk.ZaloPaySDK;
import vn.zalopay.sdk.listeners.PayOrderListener;

public class CartFragment extends Fragment {
    private FragmentCartBinding binding;
    private ManagmentCart managmentCart;
    private VoucherList voucherList;
    private Intent intent;
    private int tax1=0;
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCartBinding.inflate(inflater,container,false);
        managmentCart=new ManagmentCart(getContext());
        voucherList = new VoucherList();

        StrictMode.ThreadPolicy policy = new
                StrictMode.ThreadPolicy.Builder().permitAll().build();
        StrictMode.setThreadPolicy(policy);

        ZaloPaySDK.init(2553, Environment.SANDBOX);
        setVariable();
        initCartList();
        caculatorCart();
        initPay();
        initVoucher();
        return binding.getRoot();
    }

    private void initVoucher() {
        binding.VoucherApply.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String code = binding.VoucherEdt.getText().toString().trim();
                voucherList.check(code, new VoucherList.TaxCallback() {
                    @Override
                    public void onSuccess(int tax) {
                        tax1 = tax; // Cập nhật giá trị của tax1
                        caculatorCart(); // Tính lại giỏ hàng sau khi có tax
                        Log.e("Voucher Applied", "Discount applied: " + tax1);
                        Toast.makeText(getContext(), "Voucher applied successfully!", Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onFailure(Exception e) {
                        Log.e("Voucher Error", "Error: " + e.getMessage());
                        Toast.makeText(getContext(), "Failed to apply voucher!", Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onVoucherNotFound() {
                        Log.e("Voucher Not Found", "Voucher code is invalid");
                        Toast.makeText(getContext(), "Invalid voucher code!", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
    }


    private void initPay() {
        binding.PayBtn.setOnClickListener(new View.OnClickListener() {
        @Override
        public void onClick(View view) {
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
                            if (address==null || name==null || gender==null ||phone==null)
                            {
                                Toast.makeText(getActivity(), "Vui lòng điền thông tin ở phần Profile", Toast.LENGTH_SHORT).show();
                                startActivity(new Intent(getActivity(),InfoActivity.class));
                            }

                        }
                    })
                    .addOnFailureListener(e -> {
                    });
            Intent intent = new Intent(requireContext(), PayActivity.class);
            int totalAmount = (int) Math.round(managmentCart.getTotalFee() * 100) / 100;
            String total=tax1+" "+totalAmount;
            intent.putExtra("totalAmount", total);
            startActivity(intent);
        }
    });
    }

    private void initCartList() {
        binding.cartView.setLayoutManager(new LinearLayoutManager(getContext(),LinearLayoutManager.VERTICAL,false));
        binding.cartView.setAdapter(new CartAdapter(managmentCart.getListCart(), getContext(), new ChangeNumberItemsListener() {
            @Override
            public void onChanged() {
                caculatorCart();
            }
        }));

    }



    private void caculatorCart()
    {

        int delivery=10000;

        int total= (int) Math.round(managmentCart.getTotalFee()-tax1+delivery);
        int itemTotal= (int) (Math.round(managmentCart.getTotalFee()*100)/100);

        binding.totalFeeTxt.setText(itemTotal+" VNĐ");
        if (tax1>0)
        {
            binding.taxTxt.setText("-"+tax1+" VNĐ");
        }
        else {
            binding.taxTxt.setText(tax1+" VNĐ");
        }
        binding.deliveryTxt.setText(delivery+" VNĐ");
        binding.totalTxt.setText(total+" VNĐ");


    }
    private void setVariable() {
        binding.backBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(getActivity(),MainActivity.class));
            }
        });
    }
}
