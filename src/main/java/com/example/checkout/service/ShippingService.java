package com.example.checkout.service;

import java.util.UUID;

import com.example.checkout.model.CheckoutOrder;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ShippingService {

    public String arrangeShipment(CheckoutOrder order) {
        String tracking = "TRACK-" + order.getOrderId() + "-"
                + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        System.out.println("[ShippingService] shipment created for order="
                + order.getOrderId() + " tracking=" + tracking);
        return tracking;
    }
}
