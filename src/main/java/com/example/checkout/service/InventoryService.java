package com.example.checkout.service;

import java.util.HashMap;
import java.util.Map;

import com.example.checkout.model.CheckoutOrder;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class InventoryService {

    private final Map<String, Integer> stock = new HashMap<>();

    public InventoryService() {
        stock.put("SKU-BOOK-01", 5);
        stock.put("SKU-PHONE-01", 3);
        stock.put("SKU-SHIRT-01", 20);
    }

    public boolean checkStock(CheckoutOrder order) {
        int available = stock.getOrDefault(order.getProductId(), 0);
        boolean ok = order.getQuantity() > 0 && order.getQuantity() <= available;
        System.out.println("[InventoryService] product=" + order.getProductId()
                + " requested=" + order.getQuantity()
                + " available=" + available + " -> " + ok);
        return ok;
    }
}
