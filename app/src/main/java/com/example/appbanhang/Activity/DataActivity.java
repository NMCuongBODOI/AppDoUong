package com.example.appbanhang.Activity;

import android.os.Bundle;
import android.util.Log;

import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;



import com.example.appbanhang.databinding.ActivityDataBinding;


import com.example.appbanhang.model.ItemsModel;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

public class DataActivity extends BaseActivity {

    private ActivityDataBinding binding;
    private DatabaseReference databaseReference;

    private ArrayAdapter<String> adapter;
    private List<String> dataList = new ArrayList<>();
    private String currentType = "Banner";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDataBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        databaseReference = FirebaseDatabase.getInstance().getReference();

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, dataList);
        binding.dataListView.setAdapter(adapter);

        updateInputFields();

        binding.btnLoad.setOnClickListener(v -> loadData());
        binding.btnAdd.setOnClickListener(v -> addData());
        binding.btnUpdate.setOnClickListener(v -> updateData());
        binding.btnDelete.setOnClickListener(v -> deleteData());

        binding.radioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == binding.radioBanner.getId()) {
                currentType = "Banner";
                binding.fieldKey.setText("");
                binding.fieldValue.setText("");
            }  else if (checkedId == binding.radioItems.getId()) {
                currentType = "Items";
                binding.fieldKey.setText("");
                binding.fieldValue.setText("");
            }
            updateInputFields();
            loadData();
        });

    }

    private void updateInputFields() {
        if (currentType.equals("Banner")) {
            binding.fieldKey.setHint("Key");
            binding.fieldValue.setHint("Enter URL");
            binding.fieldValue.setVisibility(View.VISIBLE);
            binding.fieldKey.setVisibility(View.VISIBLE);
            // Ẩn các trường không liên quan
            binding.extraFieldsContainer.setVisibility(View.GONE);
        } else if (currentType.equals("Items")) {
            binding.fieldKey.setHint("ID");
            binding.fieldValue.setHint("Description");
            binding.fieldExtraTitle.setHint("Title");
            binding.fieldExtraPicUrl.setHint("PicUrl");
            binding.fieldExtraPrice.setHint("Price");
            binding.fieldExtraRating.setHint("Rate");
            binding.fieldExtraType.setHint("Type");
            binding.fieldKey.setVisibility(View.VISIBLE);
            binding.fieldValue.setVisibility(View.VISIBLE);
            binding.extraFieldsContainer.setVisibility(View.VISIBLE);
        }
    }




    private void loadData() {

        databaseReference.child(currentType).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                dataList.clear();
                for (DataSnapshot data : snapshot.getChildren()) {
                    StringBuilder item = new StringBuilder(data.getKey() + ": ");
                    if (data.getValue() instanceof HashMap) {
                        HashMap<String, Object> map = (HashMap<String, Object>) data.getValue();
                        for (String field : map.keySet()) {
                            if (field.equals("title") && currentType=="Items")
                            {
                                item.append(field).append(" = ").append(map.get(field));
                            }
                            else if (currentType.equals("Banner")){
                                item.append("Banner").append(" = ").append(map.get(field));
                            }
                        }
                    } else {
                        item.append(data.getValue());
                    }
                    dataList.add(item.toString());
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("Firebase", "Error loading data", error.toException());
            }
        });
    }

    private void updateData() {
        if (currentType=="Banner")
        {
            String key = binding.fieldKey.getText().toString().trim();

            String value = binding.fieldValue.getText().toString().trim();

            if (key.isEmpty() || value.isEmpty()) {
                Toast.makeText(this, "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show();
                return;
            }


            HashMap<String, Object> updates = new HashMap<>();

            updates.put(key, value);
            databaseReference.child(currentType).updateChildren(updates)
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(this, "Updated successfully", Toast.LENGTH_SHORT).show();
                        loadData();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show();
                        Log.e("Firebase", "Error updating data", e);
                    });
        }
        else {
            if (currentType.equals("Items")) {
                String categoryId = binding.fieldKey.getText().toString().trim();
                String description = binding.fieldValue.getText().toString().trim();
                String picUrl = binding.fieldExtraPicUrl.getText().toString().trim();
                String price = binding.fieldExtraPrice.getText().toString().trim();
                String rating = binding.fieldExtraRating.getText().toString().trim();
                String title = binding.fieldExtraTitle.getText().toString().trim();
                String type = binding.fieldExtraType.getText().toString().trim();
                if (categoryId.isEmpty() || description.isEmpty() || picUrl.isEmpty() ||
                        price.isEmpty() || rating.isEmpty() || title.isEmpty() || type.isEmpty()) {
                    Toast.makeText(this, "Vui lòng điền đầy đủ thông tin cho item", Toast.LENGTH_SHORT).show();
                    return;
                }

                try {
                    ArrayList<String> sizeList = new ArrayList<>();
                    sizeList.add("Small");
                    sizeList.add("Medium");
                    sizeList.add("Large");
                    List<String> ListPic = Arrays.asList(picUrl.split("\\s+"));
                    
                    HashMap<String, Object> item = new HashMap<>();
                    item.put("categoryId", Integer.parseInt(categoryId));
                    item.put("description", description);
                    item.put("picUrl", ListPic);
                    item.put("price", Integer.parseInt(price));
                    item.put("rating", Double.parseDouble(rating));
                    item.put("size", sizeList);
                    item.put("title", title);
                    item.put("type", type);

                    databaseReference.child("Items").updateChildren(item)
                            .addOnSuccessListener(unused -> {
                                Toast.makeText(this, "Updated successfully", Toast.LENGTH_SHORT).show();
                                loadData();
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show();
                                Log.e("Firebase", "Error updating data", e);
                            });
                } catch (NumberFormatException e) {
                }
            }
        }
    }
    private void addData() {
        if (currentType.equals("Banner"))
        {
            String key = binding.fieldKey.getText().toString().trim();
            String value = binding.fieldValue.getText().toString().trim();

            if (key.isEmpty() || value.isEmpty()) {
                Toast.makeText(this, "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show();
                return;
            }


            HashMap<String, String> banner = new HashMap<>();
            banner.put("url", value);
            databaseReference.child("Banner").child(key).setValue(banner);


        } else if (currentType.equals("Items")) {
            String categoryId = binding.fieldKey.getText().toString().trim();
            String description = binding.fieldValue.getText().toString().trim();
            String picUrl = binding.fieldExtraPicUrl.getText().toString().trim();
            String price = binding.fieldExtraPrice.getText().toString().trim();
            String rating = binding.fieldExtraRating.getText().toString().trim();
            String title = binding.fieldExtraTitle.getText().toString().trim();
            String type = binding.fieldExtraType.getText().toString().trim();
            ArrayList<String> sizeList = new ArrayList<>();
            sizeList.add("Small");
            sizeList.add("Medium");
            sizeList.add("Large");
            List<String> ListPic = Arrays.asList(picUrl.split("\\s+"));
            if (categoryId.isEmpty() || description.isEmpty() || picUrl.isEmpty() ||
                    price.isEmpty() || rating.isEmpty() || title.isEmpty() || type.isEmpty()) {
                Toast.makeText(this, "Vui lòng điền đầy đủ thông tin cho Items", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                HashMap<String, Object> item = new HashMap<>();
                item.put("categoryId", Integer.parseInt(categoryId));
                item.put("description", description);
                item.put("picUrl", ListPic);
                item.put("price", Integer.parseInt(price));
                item.put("rating", Double.parseDouble(rating));
                item.put("size", sizeList);
                item.put("title", title);
                item.put("type", type);
                databaseReference.child("Items").child(categoryId).setValue(item);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Key for Category must be a number", Toast.LENGTH_SHORT).show();
            }

        }

        Toast.makeText(this, "Added successfully", Toast.LENGTH_SHORT).show();
        loadData();
    }



    private void deleteData() {
        String key = binding.fieldKey.getText().toString().trim();

        if (key.isEmpty()) {
            Toast.makeText(this, "Vui lòng điền id cần xóa", Toast.LENGTH_SHORT).show();
            return;
        }

        databaseReference.child(currentType).child(key).removeValue()
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, "Deleted successfully", Toast.LENGTH_SHORT).show();
                    loadData();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Delete failed", Toast.LENGTH_SHORT).show();
                    Log.e("Firebase", "Error deleting data", e);
                });
    }
}
