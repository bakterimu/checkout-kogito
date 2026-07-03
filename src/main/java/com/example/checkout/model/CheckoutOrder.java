package com.example.checkout.model;


public class CheckoutOrder {

    private String orderId;
    private String customerEmail;
    private String productId;
    private int quantity;
    private double totalAmount;

    public CheckoutOrder() {
    }

    public CheckoutOrder(String orderId, String customerEmail, String productId,
                         int quantity, double totalAmount) {
        this.orderId = orderId;
        this.customerEmail = customerEmail;
        this.productId = productId;
        this.quantity = quantity;
        this.totalAmount = totalAmount;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    @Override
    public String toString() {
        return "CheckoutOrder{orderId=" + orderId + ", customerEmail=" + customerEmail
                + ", productId=" + productId + ", quantity=" + quantity
                + ", totalAmount=" + totalAmount + "}";
    }
}
