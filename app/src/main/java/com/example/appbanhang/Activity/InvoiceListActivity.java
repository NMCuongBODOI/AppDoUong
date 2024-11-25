package com.example.appbanhang.Activity;

import android.os.Bundle;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.appbanhang.Activity.BaseActivity;
import com.example.appbanhang.Adapter.InvoiceAdapter;
import com.example.appbanhang.databinding.ActivityInvoiceListBinding;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InvoiceListActivity extends BaseActivity {

    private ActivityInvoiceListBinding binding;
    private FirebaseFirestore db;
    private InvoiceAdapter adapter;
    private ArrayList<Map<String, Object>> invoiceList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding=ActivityInvoiceListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());


        binding.InvoiceList.setLayoutManager(new LinearLayoutManager(this));
        adapter = new InvoiceAdapter(invoiceList);
        binding.InvoiceList.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();
        loadInvoices();
    }

    private void loadInvoices() {
        db.collection("Invoices").get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        invoiceList.clear();
                        Long tonghoadon= 0L;
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Map<String, Object> invoice = new HashMap<>(document.getData());
                            invoice.put("id", document.getId());
                            Object amount = invoice.get("so_tien_thanh_toan");
                            if (amount instanceof Number) {
                                tonghoadon += ((Number) amount).intValue();
                            }
                            invoiceList.add(invoice);
                        }
                        adapter.notifyDataSetChanged();
                        binding.txtTotalAmount.setText("Tổng thu: "+tonghoadon+" VND");
                    } else {

                    }
                });
    }
}
