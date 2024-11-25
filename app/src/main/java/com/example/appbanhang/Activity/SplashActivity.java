package com.example.appbanhang.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.appbanhang.Helper.ManagmentCart;
import com.example.appbanhang.R;
import com.example.appbanhang.databinding.ActivityDetailBinding;
import com.example.appbanhang.databinding.ActivityMainBinding;
import com.example.appbanhang.databinding.ActivitySplashBinding;
import com.google.android.gms.common.util.concurrent.HandlerExecutor;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class SplashActivity extends BaseActivity{
    private ActivitySplashBinding binding;
    private ManagmentCart managmentCart;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding= ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        Handler handler=new Handler();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                nextActivity();
            }
        },3320);


    }

    private void nextActivity() {

        FirebaseUser user= FirebaseAuth.getInstance().getCurrentUser();
        if (user==null)
        {

            Intent intent=new Intent(SplashActivity.this,LoginActivity.class);
            startActivity(intent);
        }
        else {
            String userId= user.getUid();
            FirebaseFirestore db=FirebaseFirestore.getInstance();

            db.collection("users").document(userId).get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {

                            String role=documentSnapshot.getString("role");
                            if (role!=null && role.equals("admin"))
                            {
                                Intent intent1=new Intent(SplashActivity.this,AdminMainActivity.class);
                                startActivity(intent1);

                            }
                            else
                            {
                                managmentCart=new ManagmentCart(SplashActivity.this);
                                managmentCart.initItems();
                                Intent intent1=new Intent(SplashActivity.this,MainActivity.class);
                                startActivity(intent1);
                            }

                        }
                    })
                    .addOnFailureListener(e -> {
                        Intent intent1=new Intent(SplashActivity.this,MainActivity.class);
                        startActivity(intent1);
                    });

        }
    }


}