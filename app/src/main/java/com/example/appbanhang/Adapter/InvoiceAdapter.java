package com.example.appbanhang.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.appbanhang.databinding.ViewholderInvoiceBinding;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import java.util.Map;

public class InvoiceAdapter extends RecyclerView.Adapter<InvoiceAdapter.ViewHolder> {

    private ArrayList<Map<String, Object>> invoiceList;

    public InvoiceAdapter(ArrayList<Map<String, Object>> invoiceList) {
        this.invoiceList = invoiceList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ViewholderInvoiceBinding binding = ViewholderInvoiceBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Map<String, Object> invoice = invoiceList.get(position);

        String userName = (String) invoice.get("ten_user");
        long paymentAmount = 0;
        Object value = invoice.get("so_tien_thanh_toan");
        if (value instanceof Long) {
            paymentAmount = (Long) value;
        } else if (value instanceof Integer) {
            paymentAmount = (Integer) value;
        }
        String status = (String) invoice.get("trang_thai");

        holder.binding.userNameTxt.setText("Tên khách hàng: "+userName);
        holder.binding.paymentAmountTxt.setText("Số tiền: "+paymentAmount + " VNĐ");
        holder.binding.statusTxt.setText("Trạng thái: "+status);
        Object timestamp = invoice.get("ngay_thanh_toan");
        if (timestamp instanceof com.google.firebase.Timestamp) {
            Date date = ((com.google.firebase.Timestamp) timestamp).toDate();
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.getDefault());
            String formattedDate = dateFormat.format(date);
            holder.binding.paymentDateTxt.setText("Ngày thanh toán: "+formattedDate);
        } else {
            holder.binding.paymentDateTxt.setText("Invalid Date");
        }



    }

    @Override
    public int getItemCount() {
        return invoiceList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ViewholderInvoiceBinding binding;

        public ViewHolder(ViewholderInvoiceBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
