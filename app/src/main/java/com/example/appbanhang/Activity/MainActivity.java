package com.example.appbanhang.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.transition.Slide;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Toast;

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
        clickToCarBtn();
        clickToHomeBtn();
        Window window=getWindow();
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        View decor=window.getDecorView();
        decor.setSystemUiVisibility(0);


    }

    public void initCartFragment() {
        cartFragment = new CartFragment();
        FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
        fragmentTransaction.replace(R.id.fragment_cart, cartFragment);
        fragmentTransaction.commit();
    }
    public void closeCartFragment(){
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.remove(cartFragment);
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

    private void clickToHomeBtn() {
        binding.llHome.setOnClickListener(view ->{
            setUpBottomNavigation();
            closeCartFragment();
            binding.btnHome.setImageResource(R.drawable.home_active);
        });
        binding.llProfie.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent=new Intent(MainActivity.this,ProfileActivity.class);
                startActivity(intent);

            }
        });
    }


    private void clickToCarBtn() {

        binding.llCart.setOnClickListener(view -> {

            ManagmentCart managmentCart=new ManagmentCart(this);
            if (!managmentCart.getListCart().isEmpty())
            {
                initCartFragment();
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
        binding.btnLike.setImageResource(R.drawable.user);
        binding.btnLike.setImageResource(R.drawable.favorite);
        binding.strokeCart.setBackgroundColor(getResources().getColor(R.color.white));
        binding.strokeHome.setBackgroundColor(getResources().getColor(R.color.white));
        binding.strokeLike.setBackgroundColor(getResources().getColor(R.color.white));
        binding.strokeUser.setBackgroundColor(getResources().getColor(R.color.white));
        binding.strokeMyOrder.setBackgroundColor(getResources().getColor(R.color.white));
    }


}
