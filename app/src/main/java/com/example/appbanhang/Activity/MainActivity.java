package com.example.appbanhang.Activity;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.CompositePageTransformer;
import androidx.viewpager2.widget.MarginPageTransformer;

import com.bumptech.glide.Glide;
import com.example.appbanhang.Adapter.BestSellerAdapter;
import com.example.appbanhang.Adapter.CategoryAdapter;
import com.example.appbanhang.Adapter.SliderAdapter;
import com.example.appbanhang.Helper.ManagmentCart;
import com.example.appbanhang.R;
import com.example.appbanhang.ViewModel.MainViewModel;

import com.example.appbanhang.databinding.ActivityMainBinding;

import com.example.appbanhang.model.ItemsModel;
import com.example.appbanhang.model.SliderModel;
import com.google.firebase.FirebaseApp;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;


import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

import vn.zalopay.sdk.ZaloPaySDK;

public class MainActivity extends BaseActivity {
    private ActivityMainBinding binding;
    private MainViewModel viewModel=new MainViewModel();
    private CartFragment cartFragment;
    private ProfileFragment profileFragment;
    private ManagmentCart managmentCart;
    private BestSellerAdapter bestSellerAdapter;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding=ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.btnHome.setImageResource(R.drawable.home_active);
        FirebaseApp.initializeApp(this);
        initBanners();
        initBestSeller();
        closeAllFragment();
        clickToCarBtn();
        clickToHomeBtn();
        clickToProfileBtn();
        categoryListener();
        clickAll();
        Window window=getWindow();
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        View decor=window.getDecorView();
        decor.setSystemUiVisibility(0);
        profileFragment = new ProfileFragment();
        cartFragment = new CartFragment();
        managmentCart = new ManagmentCart(this);
        search();


    }

    private void clickAll() {
        binding.allMaintv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                initCategory();
                binding.tvTitle.setText("Tất cả sản phẩm");
                initBestSeller();
            }
        });
    }

    private void getListByConditionType(String s){
        managmentCart.getFullList(new ManagmentCart.OnDataLoadedCallback() {
            @Override
            public void onDataLoaded(List<ItemsModel> items) {
                ArrayList<ItemsModel> filteredItems = new ArrayList<>();

                for (ItemsModel item : items) {
                    if (item.getType().equals(s)) {
                        filteredItems.add(item);
                    }
                }
                if (!filteredItems.isEmpty()) {
                    bestSellerAdapter.updateData(filteredItems);
                    binding.tvTitle.setText("Các sản phẩm "+s);

                } else {
                    Toast.makeText(getApplicationContext(), "Không tìm thấy kết quả", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
    private void initCategory(){
        binding.tvCoffee.setTextColor(getResources().getColor(R.color.darkGrey));
        binding.tvJuice.setTextColor(getResources().getColor(R.color.darkGrey));
        binding.tvMilkTea.setTextColor(getResources().getColor(R.color.darkGrey));
        binding.tvCocktail.setTextColor(getResources().getColor(R.color.darkGrey));

    }
    private void categoryListener() {
        binding.btnCoffee.setOnClickListener(View->{
            getListByConditionType("coffee");
            initCategory();
            binding.tvCoffee.setTextColor(getResources().getColor(R.color.orange));

        });
        binding.btnMilkTea.setOnClickListener(View->{
                getListByConditionType("tea");
                initCategory();
              binding.tvMilkTea.setTextColor(getResources().getColor(R.color.orange));
        });
        binding.btnJuice.setOnClickListener(View->{
            getListByConditionType("juice");
            initCategory();
            binding.tvJuice.setTextColor(getResources().getColor(R.color.orange));
        });
        binding.btnCocktail.setOnClickListener(View->{
            getListByConditionType("cocktail");
            initCategory();
            binding.tvCocktail.setTextColor(getResources().getColor(R.color.orange));
        });

    }

    private void closeAllFragment(){
        FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
        List<Fragment> fragments = getSupportFragmentManager().getFragments();
        for (Fragment fragment : fragments) {
            if (fragment == cartFragment || fragment == profileFragment) {
                fragmentTransaction.remove(fragment);
            }
        }
        fragmentTransaction.commit();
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
            bestSellerAdapter =new BestSellerAdapter(items);
            binding.recyclerViewBestSeller.setAdapter(bestSellerAdapter);
            binding.progressBarBestSeller.setVisibility(View.GONE);
        });
        viewModel.loadBestSeller();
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

        binding.btnProfile.setImageResource(R.drawable.user);

        binding.strokeCart.setBackgroundColor(getResources().getColor(R.color.white));
        binding.strokeHome.setBackgroundColor(getResources().getColor(R.color.white));
        binding.strokeUser.setBackgroundColor(getResources().getColor(R.color.white));
    }
    private void searchItem(String searchText) {
        if (searchText.isEmpty()) {
            return;
        }

        managmentCart.getFullList(new ManagmentCart.OnDataLoadedCallback() {
            @Override
            public void onDataLoaded(List<ItemsModel> items) {
                ArrayList<ItemsModel> filteredItems = new ArrayList<>();

                for (ItemsModel item : items) {
                    if (item.getTitle() != null && item.getTitle().toLowerCase().contains(searchText.toLowerCase())) {
                        filteredItems.add(item);
                    }
                }
                if (!filteredItems.isEmpty()) {
                    bestSellerAdapter.updateData(filteredItems);

                } else {
                    Toast.makeText(getApplicationContext(), "Không tìm thấy kết quả", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void search() {
        binding.edtSearch.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    String searchText = binding.edtSearch.getText().toString().trim();
                    InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                    if (imm != null) {
                        imm.hideSoftInputFromWindow(binding.edtSearch.getWindowToken(), 0);
                    }
                    searchItem(searchText.trim());
                    binding.edtSearch.setText("");
                    binding.tvTitle.setText("Các sản phẩm "+searchText);
                    return true;
                }
                return false;
            }
        });
    }



}
