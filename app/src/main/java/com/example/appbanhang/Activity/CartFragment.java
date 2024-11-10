package com.example.appbanhang.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.appbanhang.Adapter.CartAdapter;
import com.example.appbanhang.Helper.ChangeNumberItemsListener;
import com.example.appbanhang.Helper.ManagmentCart;
import com.example.appbanhang.R;
import com.example.appbanhang.databinding.FragmentCartBinding;

public class CartFragment extends Fragment {
    private FragmentCartBinding binding;
    private ManagmentCart managmentCart;
    private int tax=0;
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCartBinding.inflate(inflater,container,false);
        managmentCart=new ManagmentCart(getContext());

        setVariable();
        initCartList();
        caculatorCart();
        return binding.getRoot();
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
                startActivity(new Intent(getActivity(),MainActivity.class));
            }
        });
    }
}
