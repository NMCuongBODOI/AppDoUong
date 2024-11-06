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
import androidx.core.app.ActivityCompat;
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
        if(getActivity() instanceof MainActivity){
            setUpBottomNavigation();
            binding.btnHome.setImageResource(R.drawable.home_active);
            binding.strokeHome.setBackgroundColor(getResources().getColor(R.color.orange));
        }else if(getActivity() instanceof CartActivity){
            setUpBottomNavigation();
            binding.cartBtn.setImageResource(R.drawable.cart_active);
            binding.strokeCart.setBackgroundColor(getResources().getColor(R.color.orange));
        }
        clickToCarBtn();
        clickToHomeBtn();
        return binding.getRoot();

    }

    private void clickToHomeBtn() {
        binding.llHome.setOnClickListener(view ->{
            setUpBottomNavigation();
            startActivity(new Intent(getActivity(),MainActivity.class));
        });
       binding.llProfie.setOnClickListener(new View.OnClickListener() {
           @Override
           public void onClick(View view) {
               Intent intent=new Intent(getActivity(),ProfileActivity.class);
               startActivity(intent);

           }
       });
    }


    private void clickToCarBtn() {

       binding.llCart.setOnClickListener(view -> {

            ManagmentCart managmentCart=new ManagmentCart(getActivity());
            if (!managmentCart.getListCart().isEmpty())
            {
                startActivity(new Intent(getActivity(),CartActivity.class));
                binding.cartBtn.setImageResource(R.drawable.cart_active);
            }
            else {
                Toast.makeText(getActivity(), R.string.empty_cart,Toast.LENGTH_SHORT).show();
            }

        });

    }

    private void setUpBottomNavigation() {
        binding.btnHome.setImageResource(R.drawable.home);
        binding.cartBtn.setImageResource(R.drawable.cart);
        binding.btnOrder.setImageResource(R.drawable.my_order);
        binding.btnLike.setImageResource(R.drawable.user);
        binding.btnLike.setImageResource(R.drawable.favorite);
        binding.strokeCart.setBackgroundColor(getResources().getColor(R.color.white));
        binding.strokeHome.setBackgroundColor(getResources().getColor(R.color.white));
        binding.strokeLike.setBackgroundColor(getResources().getColor(R.color.white));
        binding.strokeUser.setBackgroundColor(getResources().getColor(R.color.white));
        binding.strokeMyOrder.setBackgroundColor(getResources().getColor(R.color.white));
    }
}
