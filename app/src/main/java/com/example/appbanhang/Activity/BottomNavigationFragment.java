package com.example.appbanhang.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.appbanhang.Helper.ManagmentCart;
import com.example.appbanhang.R;
import com.example.appbanhang.databinding.FragmentBottomNavigationBinding;

public class BottomNavigationFragment extends Fragment {
    private ImageView cartBtn;
    private FragmentBottomNavigationBinding binding;

    public BottomNavigationFragment(){

    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentBottomNavigationBinding.inflate(inflater,container,false);
        setUpBottomNavigation();
        return binding.getRoot();

    }



    private void setUpBottomNavigation() {
       binding.cartBtn.setOnClickListener(view -> {
            ManagmentCart managmentCart=new ManagmentCart(getActivity());
            if (!managmentCart.getListCart().isEmpty())
            {
                startActivity(new Intent(getActivity(),CartActivity.class));
            }
            else {
                Toast.makeText(getActivity(), R.string.empty_cart,Toast.LENGTH_SHORT).show();
            }
        });
    }
}
