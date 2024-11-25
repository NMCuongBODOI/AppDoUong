package com.example.appbanhang.Activity;

import static androidx.core.app.ActivityCompat.finishAffinity;

import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.example.appbanhang.R;
import com.example.appbanhang.databinding.FragmentProfileBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class ProfileFragment extends Fragment {
    private FragmentProfileBinding binding;
    private ProgressDialog progressDialog;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater,container,false);
        progressDialog=new ProgressDialog(getContext());
        check();
        initNameView();
        loadAvatar();
        initListener();
        return binding.getRoot();
    }

    private void check() {
        FirebaseUser user= FirebaseAuth.getInstance().getCurrentUser();String userId= user.getUid();
        FirebaseFirestore db=FirebaseFirestore.getInstance();

        db.collection("users").document(userId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {

                        String role=documentSnapshot.getString("role");
                        if (role!=null && role.equals("admin"))
                        {
                            binding.AdminBtn.setVisibility(View.VISIBLE);


                        }
                        else
                        {

                            binding.AdminBtn.setVisibility(View.GONE);
                        }

                    }
                })
                .addOnFailureListener(e -> {
                    binding.AdminBtn.setVisibility(View.GONE);
                });
    }

    private void loadAvatar() {
        Glide.with(this)
                .load(R.drawable.avartar_default)
                .circleCrop()
                .into(binding.avatar);
    }

    private void initNameView() {
        progressDialog.show();
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        String userId=user.getUid();
        binding.NameViewPF.setText("Người tham gia ẩn danh");
        db.collection("users").document(userId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {


                        String name = documentSnapshot.getString("name");
                        binding.NameViewPF.setText(name);


                    }
                })
                .addOnFailureListener(e -> {

                });
        progressDialog.dismiss();
    }

    private void initListener() {
        binding.SignOutPF.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                FirebaseAuth.getInstance().signOut();
                Intent intent = new Intent(getActivity(), LoginActivity.class);
                startActivity(intent);
                getActivity().finishAffinity();
            }
        });
        binding.InfoPF.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getActivity(), InfoActivity.class);
                startActivity(intent);

            }
        });
        binding.backPF.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getActivity(), MainActivity.class);
                startActivity(intent);
                getActivity().finishAffinity();
            }
        });

        binding.contactSupportButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = "cuongbx0123@gmail.com";
                String subject = "Hỗ trợ ứng dụng";
                String body = "Xin vui lòng mô tả vấn đề của bạn ở đây...";

                Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
                emailIntent.setData(Uri.parse("mailto:" + email));
                emailIntent.putExtra(Intent.EXTRA_SUBJECT, subject);
                emailIntent.putExtra(Intent.EXTRA_TEXT, body);

                try {
                    startActivity(Intent.createChooser(emailIntent, "Chọn ứng dụng email..."));
                } catch (android.content.ActivityNotFoundException ex) {
                    Toast.makeText(getContext(), "Không tìm thấy ứng dụng email nào.", Toast.LENGTH_SHORT).show();
                }
            }
        });


        binding.shareOnFacebookButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String appLink = "https://github.com/ngan21124/BTLJava";

                Intent shareIntent = new Intent(Intent.ACTION_SEND);
                shareIntent.setType("text/plain");
                shareIntent.putExtra(Intent.EXTRA_TEXT, "Hãy thử ứng dụng này: " + appLink);

                try {
                    shareIntent.setPackage("com.facebook.katana");
                    startActivity(shareIntent);
                } catch (Exception e) {
                    startActivity(Intent.createChooser(shareIntent, "Chia sẻ ứng dụng qua"));
                }
            }
        });
        binding.AdminBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(getActivity(),AdminMainActivity.class));
            }
        });
    }
    }
