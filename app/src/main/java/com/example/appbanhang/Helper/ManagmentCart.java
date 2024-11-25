package com.example.appbanhang.Helper;

import android.content.Context;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.example.appbanhang.model.ItemsModel;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class ManagmentCart {
    private TinyDB tinyDB;
    private Context context;

    public ManagmentCart(Context context) {
        tinyDB = new TinyDB(context);
        this.context = context;
    }

    public interface OnDataLoadedCallback {
        void onDataLoaded(List<ItemsModel> items);
    }
    public void initItems() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        ArrayList<ItemsModel> listFood = new ArrayList<>();

        getFullList(items -> {
            db.collection("users").document(userId)
                    .get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            Object cartData = documentSnapshot.get("CartList");

                            if (cartData instanceof Map) {
                                Map<String, Long> cartQuantities = (Map<String, Long>) cartData;
                                for (ItemsModel itemsModel : items) {
                                    Long quantity = cartQuantities.get(itemsModel.getTitle());
                                    if (quantity != null && quantity >= 1) {
                                        itemsModel.setNumberInCart(quantity.intValue());
                                        listFood.add(itemsModel);
                                    }
                                }
                            } else if (cartData instanceof ArrayList) {
                                // Nếu `cartData` là một `ArrayList` thay vì `Map`
                                ArrayList<Map<String, Long>> cartList = (ArrayList<Map<String, Long>>) cartData;
                                for (Map<String, Long> itemMap : cartList) {
                                    for (String title : itemMap.keySet()) {
                                        Long quantity = itemMap.get(title);
                                        for (ItemsModel itemsModel : items) {
                                            if (itemsModel.getTitle().equals(title) && quantity != null && quantity >= 1) {
                                                itemsModel.setNumberInCart(quantity.intValue());
                                                listFood.add(itemsModel);
                                            }
                                        }
                                    }
                                }
                            } else {
                                // Xử lý trường hợp `cartData` có kiểu dữ liệu khác hoặc không khớp

                            }

                            tinyDB.putListObject("CartList", listFood);
                        }
                    })
                    .addOnFailureListener(e -> {
                        // Xử lý lỗi khi lấy dữ liệu từ Firestore
                        e.printStackTrace();
                    });
        });
    }




    public void getFullList(OnDataLoadedCallback callback) {
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Items");
        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<ItemsModel> lists = new ArrayList<>();
                for (DataSnapshot childSnapshot : snapshot.getChildren()) {
                    ItemsModel list = childSnapshot.getValue(ItemsModel.class);
                    if (list != null) {
                        lists.add(list);
                    }
                }
                callback.onDataLoaded(lists);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }



    public void insertItems(ItemsModel item) {
        ArrayList<ItemsModel> listFood = getListCart();

        boolean existAlready = false;
        int index = -1;

        for (int i = 0; i < listFood.size(); i++) {
            if (listFood.get(i).getTitle().equals(item.getTitle())) {
                existAlready = true;
                index = i;
                break;
            }
        }

        if (existAlready) {
            listFood.get(index).setNumberInCart(item.getNumberInCart());
        } else {
            listFood.add(item);

        }

        tinyDB.putListObject("CartList", listFood);
        saveCartToFirestore();
        Toast.makeText(context, "Added to your Cart", Toast.LENGTH_SHORT).show();
    }



    public void DelItems(ArrayList<ItemsModel> listItems, int position, ChangeNumberItemsListener listener) {
        removeItemFromFirestore(listItems.get(position).getTitle());
        listItems.remove(position);
        tinyDB.putListObject("CartList", listItems);
        Toast.makeText(context, "Removed from your Cart", Toast.LENGTH_SHORT).show();
        saveCartToFirestore();
        listener.onChanged();
    }

    public ArrayList<ItemsModel> getListCart() {
        return tinyDB.getListObject("CartList");
    }

    public void minusItem(ArrayList<ItemsModel> listItems, int position, ChangeNumberItemsListener listener) {
        if (listItems.get(position).getNumberInCart() == 1) {
            listItems.remove(position);
            removeItemFromFirestore(listItems.get(position).getTitle());
        } else {
            listItems.get(position).setNumberInCart(listItems.get(position).getNumberInCart() - 1);
        }
        tinyDB.putListObject("CartList", listItems);
        saveCartToFirestore();
        listener.onChanged();
    }

    public void plusItem(ArrayList<ItemsModel> listItems, int position, ChangeNumberItemsListener listener) {
        listItems.get(position).setNumberInCart(listItems.get(position).getNumberInCart() + 1);
        tinyDB.putListObject("CartList", listItems);
        saveCartToFirestore();
        listener.onChanged();
    }

    public double getTotalFee() {
        ArrayList<ItemsModel> listFood = getListCart();
        double fee = 0.0;
        for (ItemsModel item : listFood) {
            fee += item.getPrice() * item.getNumberInCart();
        }
        return fee;
    }
    public void saveCartToFirestore() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        ArrayList<ItemsModel> listFood = getListCart();


        Map<String, Object> cartData = new TreeMap<>();
        Map<String, Integer> quantities = new TreeMap<>();

        for (ItemsModel item : listFood) {
            quantities.put(item.getTitle(), item.getNumberInCart()); // Lưu số lượng
        }

        cartData.put("CartList", quantities);

        // Lưu Map vào Firestore
        db.collection("users").document(userId )
                .set(cartData, SetOptions.merge())
                .addOnSuccessListener(aVoid -> {

                })
                .addOnFailureListener(e -> {

                });
    }


    public void removeItemFromFirestore(String itemTitle) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        db.collection("users").document(userId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        Object cartData = documentSnapshot.get("CartList");

                        if (cartData instanceof Map) {
                            Map<String, Long> cartQuantities = (Map<String, Long>) cartData;
                            if (cartQuantities.containsKey(itemTitle)) {
                                cartQuantities.put(itemTitle, 0L); // Đặt số lượng là 0

                                // Cập nhật lại CartList trên Firestore
                                db.collection("users").document(userId)
                                        .update("CartList", cartQuantities)
                                        .addOnSuccessListener(aVoid -> {
                                        })
                                        .addOnFailureListener(e -> {
                                        });
                            }
                        } else {
                        }
                    }
                })
                .addOnFailureListener(e -> {

                });
    }

    public void resetTinyDB() {
        tinyDB.clear();
    }

}
