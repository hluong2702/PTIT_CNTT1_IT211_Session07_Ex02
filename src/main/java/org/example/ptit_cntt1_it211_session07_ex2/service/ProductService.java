package org.example.ptit_cntt1_it211_session07_ex2.service;

import org.springframework.stereotype.Service;

@Service
public class ProductService {
    public void addProduct(String name, double price) {
        System.out.println("Thêm sản phẩm: " + name + " với giá: " + price);
    }
}