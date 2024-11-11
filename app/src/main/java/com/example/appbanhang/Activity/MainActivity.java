package com.example.appbanhang.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.transition.Slide;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.CompositePageTransformer;
import androidx.viewpager2.widget.MarginPageTransformer;

import com.example.appbanhang.Adapter.BestSellerAdapter;
import com.example.appbanhang.Adapter.CategoryAdapter;
import com.example.appbanhang.Adapter.SliderAdapter;
import com.example.appbanhang.Helper.ManagmentCart;
import com.example.appbanhang.R;
import com.example.appbanhang.ViewModel.MainViewModel;

import com.example.appbanhang.databinding.ActivityMainBinding;

import com.example.appbanhang.module.SliderModel;
import com.google.firebase.FirebaseApp;


import java.util.List;

public class MainActivity extends BaseActivity {
    private ActivityMainBinding binding;
    private MainViewModel viewModel=new MainViewModel();
    private CartFragment cartFragment;
    private ProfileFragment profileFragment;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding=ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.btnHome.setImageResource(R.drawable.home_active);
        FirebaseApp.initializeApp(this);
        initBanners();
        initCategory();
        initBestSeller();
        closeAllFragment();
        clickToCarBtn();
        clickToHomeBtn();
        clickToProfileBtn();
        Window window=getWindow();
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        View decor=window.getDecorView();
        decor.setSystemUiVisibility(0);


    }
    private void closeAllFragment(){
        FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
        List<Fragment> fragments = getSupportFragmentManager().getFragments();
        if (fragments != null) {
            for (Fragment fragment : fragments) {
                if (fragment != null) {
                    fragmentTransaction.remove(fragment);
                }
            }
            fragmentTransaction.commit();
        }
    }



    private void initFragment(Fragment fragment,int id){
        closeAllFragment();
        FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
        fragmentTransaction.replace(id, fragment);
        fragmentTransaction.commit();
    }

    private void initBestSeller() {
        binding.progressBarBestSeller.setVisibility(View.VISIBLE);
        viewModel.getBestSeller().observe(this,items->{
            binding.recyclerViewBestSeller.setLayoutManager(new GridLayoutManager(this,2));
            binding.recyclerViewBestSeller.setAdapter(new BestSellerAdapter(items));
            binding.progressBarBestSeller.setVisibility(View.GONE);
        });
        viewModel.loadBestSeller();
    }

    private void initCategory() {
        binding.progressBarCategory.setVisibility(View.VISIBLE);
        viewModel.getCategory().observe(this,items->{
            binding.recyclerViewCatogary.setLayoutManager(new LinearLayoutManager(this,
                    LinearLayoutManager.HORIZONTAL,false));
            binding.recyclerViewCatogary.setAdapter(new CategoryAdapter(items));
            binding.progressBarCategory.setVisibility(View.GONE);
        });
        viewModel.loadCategory();
    }

    private void initBanners()
    {
        binding.progressBar.setVisibility(View.VISIBLE);
        viewModel.getSlider().observe(this,banners->{
            setupBanners(banners);
            binding.progressBar.setVisibility(View.GONE);
        });
        viewModel.loadSlider();
    }
    private void setupBanners(List<SliderModel> images)
    {
        binding.viewPager2.setAdapter(new SliderAdapter(images,binding.viewPager2));
        binding.viewPager2.setClipToPadding(false);
        binding.viewPager2.setClipChildren(false);
        binding.viewPager2.setOffscreenPageLimit(3);
        binding.viewPager2.getChildAt(0).setOverScrollMode(RecyclerView.OVER_SCROLL_NEVER);

        CompositePageTransformer transformer= new CompositePageTransformer();
        transformer.addTransformer(new MarginPageTransformer((40)));
        binding.viewPager2.setPageTransformer(transformer);
        if (images.size()>1)
        {
            binding.dotIndicator.setVisibility(View.VISIBLE);
            binding.dotIndicator.attachTo(binding.viewPager2);
        }
    }
    private void clickToProfileBtn() {
        binding.btnProfile.setOnClickListener(view -> {
            closeAllFragment();
            profileFragment = new ProfileFragment();
            initFragment(profileFragment,R.id.fragment_profile);
            setUpBottomNavigation();
            binding.btnProfile.setImageResource(R.drawable.user_active);

        });
    }
    private void clickToHomeBtn() {
        binding.llHome.setOnClickListener(view ->{
            closeAllFragment();
            setUpBottomNavigation();
            binding.btnHome.setImageResource(R.drawable.home_active);
        });
    }


    private void clickToCarBtn() {

        binding.llCart.setOnClickListener(view -> {

            ManagmentCart managmentCart=new ManagmentCart(this);

            if (!managmentCart.getListCart().isEmpty())
            {

                closeAllFragment();
                cartFragment = new CartFragment();
                initFragment(cartFragment,R.id.fragment_cart);
                setUpBottomNavigation();
                binding.cartBtn.setImageResource(R.drawable.cart_active);
            }
            else {
                Toast.makeText(this, R.string.empty_cart,Toast.LENGTH_SHORT).show();
            }

        });

    }

    private void setUpBottomNavigation() {
        binding.btnHome.setImageResource(R.drawable.home);
        binding.cartBtn.setImageResource(R.drawable.cart);
        binding.btnOrder.setImageResource(R.drawable.my_order);
        binding.btnProfile.setImageResource(R.drawable.user);
        binding.btnLike.setImageResource(R.drawable.favorite);
        binding.strokeCart.setBackgroundColor(getResources().getColor(R.color.white));
        binding.strokeHome.setBackgroundColor(getResources().getColor(R.color.white));
        binding.strokeLike.setBackgroundColor(getResources().getColor(R.color.white));
        binding.strokeUser.setBackgroundColor(getResources().getColor(R.color.white));
        binding.strokeMyOrder.setBackgroundColor(getResources().getColor(R.color.white));
    }


}
