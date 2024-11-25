package com.example.appbanhang.Helper;

import com.example.appbanhang.model.VoucherModel;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;

public class VoucherList {
    private ArrayList<VoucherModel> voucherList;

    public VoucherList() {
        voucherList = new ArrayList<>();
    }

    public interface TaxCallback {
        void onSuccess(int tax);
        void onFailure(Exception e);
        void onVoucherNotFound();
    }

    public void check(String code, TaxCallback callback) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        CollectionReference collectionRef = db.collection("vouchers");

        collectionRef.get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    boolean found = false;
                    for (DocumentSnapshot document : queryDocumentSnapshots) {
                        String ma = document.getId();
                        if (ma.equalsIgnoreCase(code)) {
                            found = true;
                            db.collection("vouchers").document(code).get()
                                    .addOnSuccessListener(documentSnapshot -> {
                                        if (documentSnapshot.exists()) {
                                            String discount = documentSnapshot.getString("discount");
                                            if (discount != null) {
                                                try {
                                                    int tax = Integer.parseInt(discount);
                                                    callback.onSuccess(tax);
                                                } catch (NumberFormatException e) {
                                                    callback.onFailure(e);
                                                }
                                            } else {
                                                callback.onFailure(new Exception("Discount field is null"));
                                            }
                                        } else {
                                            callback.onVoucherNotFound();
                                        }
                                    })
                                    .addOnFailureListener(callback::onFailure);
                            break;
                        }
                    }
                    if (!found) {
                        callback.onVoucherNotFound();
                    }
                })
                .addOnFailureListener(callback::onFailure);
    }
}
