package com.example.appbanhang.Activity;

import android.os.Bundle;
import android.view.Display;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bumptech.glide.Glide;
import com.example.appbanhang.Adapter.PicListAdapter;
import com.example.appbanhang.Adapter.WeightAdapter;
import com.example.appbanhang.Helper.ManagmentCart;
import com.example.appbanhang.R;
import com.example.appbanhang.databinding.ActivityDetailBinding;
import com.example.appbanhang.module.ItemsModel;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.util.ArrayList;

public class ProductDetailBottomSheet extends BottomSheetDialogFragment {
    private ActivityDetailBinding binding;
    private ItemsModel item;
    private int numberOrder = 1;
    private ManagmentCart managmentCart;

    // Constructor
    public ProductDetailBottomSheet(ItemsModel item) {
        this.item = item;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = ActivityDetailBinding.inflate(inflater, container, false);
        managmentCart = new ManagmentCart(requireContext());

        initLists();
        setupViews();

        return binding.getRoot();
    }

    private void initLists() {
        ArrayList<String> weightList = new ArrayList<>(item.getSize());
        binding.weightList.setAdapter(new WeightAdapter(weightList));
        binding.weightList.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));

        ArrayList<String> picList = new ArrayList<>(item.getPicUrl());
        Glide.with(this)
                .load(picList.get(0))
                .into(binding.picMain);
        binding.picList.setAdapter(new PicListAdapter(picList, binding.picMain));
        binding.picList.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
    }

    private void setupViews() {
        binding.titleTxt.setText(item.getTitle());
        binding.descriptionTxt.setText(item.getDescription());
        binding.priceTxt.setText(item.getPrice() + " VNĐ");
        binding.ratingTxt.setText(item.getRating() + " ");

        binding.AddCartBtn.setOnClickListener(view -> {
            item.setNumberInCart(numberOrder);
            managmentCart.insertItems(item);
            Toast.makeText(getContext(), "Thêm vào giỏ hàng!", Toast.LENGTH_SHORT).show();
        });

        binding.backbtn.setOnClickListener(view -> dismiss()); // Đóng bottom sheet
    }
    @Override
    public void onStart() {
        super.onStart();
        BottomSheetDialog dialog = (BottomSheetDialog) getDialog();
        if (dialog != null) {
            View view = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
            if (view != null) {
                BottomSheetBehavior<View> behavior = BottomSheetBehavior.from(view);
                Display display = getActivity().getWindowManager().getDefaultDisplay();
                int height = display.getHeight();
                int desiredHeight = (int) (height * 0.8); // 80% chiều cao màn hình

                // Đặt chiều cao
                ViewGroup.LayoutParams layoutParams = view.getLayoutParams();
                layoutParams.height = height; // Đặt chiều cao là 80% chiều cao màn hình
                view.setLayoutParams(layoutParams);

                behavior.setState(BottomSheetBehavior.STATE_COLLAPSED);
                behavior.setPeekHeight(desiredHeight);
            }
        }
    }
}
