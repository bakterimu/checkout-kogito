package com.example.checkout.service;

import com.example.checkout.model.CheckoutOrder;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class PaymentService {

    private static final double PAYMENT_LIMIT = 10_000_000d;

    public boolean charge(CheckoutOrder order) {
        boolean approved = order.getTotalAmount() > 0 && order.getTotalAmount() <= PAYMENT_LIMIT;
        System.out.println("[PaymentService] order=" + order.getOrderId()
                + " amount=" + order.getTotalAmount() + " -> approved=" + approved);
        return approved;
    }
}
