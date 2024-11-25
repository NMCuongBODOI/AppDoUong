package com.example.appbanhang.model;

public class VoucherModel {
    private String code;
    private String description;
    private int discount;


    public VoucherModel(){}
    public VoucherModel(String code, String description, int discount) {
        this.code = code;
        this.description = description;
        this.discount = discount;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public int getDiscount() {
        return discount;
    }
}

