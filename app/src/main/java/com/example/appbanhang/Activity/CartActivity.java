package com.example.appbanhang.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.appbanhang.Adapter.CartAdapter;
import com.example.appbanhang.Helper.ChangeNumberItemsListener;
import com.example.appbanhang.Helper.ManagmentCart;
import com.example.appbanhang.R;
import com.example.appbanhang.databinding.ActivityCartBinding;

public class CartActivity extends BaseActivity {
    private ActivityCartBinding binding;
    private ManagmentCart managmentCart;
    private int tax=0;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding=ActivityCartBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        managmentCart=new ManagmentCart(this);

        setVariable();
        initCartList();
        caculatorCart();
        bottomNavigation();

        Window window=getWindow();
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        View decor=window.getDecorView();
        decor.setSystemUiVisibility(0);


    }
    private void bottomNavigation() {
        BottomNavigationFragment bottomNavigationFragment = new BottomNavigationFragment();
        FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
        fragmentTransaction.replace(R.id.fragment_bottom_navigation, bottomNavigationFragment);
        fragmentTransaction.commit();

    }
    private void initCartList() {
        binding.cartView.setLayoutManager(new LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false));
        binding.cartView.setAdapter(new CartAdapter(managmentCart.getListCart(), this, new ChangeNumberItemsListener() {
            @Override
            public void onChanged() {
                caculatorCart();
            }
        }));
    }

    private void caculatorCart()
    {
        double percentTax=0.02;
        double delivery=10000;
        tax= (int) (Math.round(managmentCart.getTotalFee()*percentTax*100)/100);
        int total= (int) Math.round(managmentCart.getTotalFee()+tax+delivery);
        int itemTotal= (int) (Math.round(managmentCart.getTotalFee()*100)/100);

        binding.totalFeeTxt.setText(itemTotal+" VNĐ");
        binding.taxTxt.setText(tax+" VNĐ");
        binding.deliveryTxt.setText(delivery+" VNĐ");
        binding.totalTxt.setText(total+" VNĐ");
    }
    private void setVariable() {
        binding.backBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(CartActivity.this,MainActivity.class));
            }
        });
    }
}