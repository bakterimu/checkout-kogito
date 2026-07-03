package com.example.checkout;

import java.util.HashMap;
import java.util.Map;

import com.example.checkout.model.CheckoutOrder;

import org.junit.jupiter.api.Test;
import org.kie.kogito.Model;
import org.kie.kogito.process.Process;
import org.kie.kogito.process.ProcessInstance;

import io.quarkus.test.junit.QuarkusTest;

import jakarta.inject.Inject;
import jakarta.inject.Named;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.kie.api.runtime.process.ProcessInstance.STATE_COMPLETED;

@QuarkusTest
class CheckoutProcessTest {

    @Named("checkout")
    @Inject
    Process<? extends Model> checkoutProcess;

    private ProcessInstance<?> run(CheckoutOrder order) {
        Model model = checkoutProcess.createModel();
        Map<String, Object> params = new HashMap<>();
        params.put("order", order);
        model.fromMap(params);

        ProcessInstance<?> instance = checkoutProcess.createInstance(model);
        instance.start();
        return instance;
    }

    @Test
    void shouldConfirmOrder_whenStockAndPaymentOk() {
        assertNotNull(checkoutProcess);

        CheckoutOrder order = new CheckoutOrder(
                "ORD-1001", "budi@mail.com", "SKU-BOOK-01", 2, 150_000d);

        ProcessInstance<?> instance = run(order);
        Map<String, Object> out = ((Model) instance.variables()).toMap();

        assertEquals(STATE_COMPLETED, instance.status());
        assertEquals("CONFIRMED", out.get("status"));
        assertEquals(Boolean.TRUE, out.get("stockAvailable"));
        assertEquals(Boolean.TRUE, out.get("paymentApproved"));
        assertNotNull(out.get("trackingCode"));
        assertTrue(out.get("trackingCode").toString().startsWith("TRACK-ORD-1001"));
    }

    @Test
    void shouldRejectOrder_whenOutOfStock() {
        CheckoutOrder order = new CheckoutOrder(
                "ORD-1002", "siti@mail.com", "SKU-PHONE-01", 99, 20_000_000d);

        ProcessInstance<?> instance = run(order);
        Map<String, Object> out = ((Model) instance.variables()).toMap();

        assertEquals(STATE_COMPLETED, instance.status());
        assertEquals("OUT_OF_STOCK", out.get("status"));
        assertEquals(Boolean.FALSE, out.get("stockAvailable"));
        assertNull(out.get("paymentApproved"));
        assertNull(out.get("trackingCode"));
    }

    @Test
    void shouldRejectOrder_whenPaymentFails() {
        CheckoutOrder order = new CheckoutOrder(
                "ORD-1003", "andi@mail.com", "SKU-SHIRT-01", 1, 50_000_000d);

        ProcessInstance<?> instance = run(order);
        Map<String, Object> out = ((Model) instance.variables()).toMap();

        assertEquals(STATE_COMPLETED, instance.status());
        assertEquals("PAYMENT_FAILED", out.get("status"));
        assertEquals(Boolean.TRUE, out.get("stockAvailable"));
        assertEquals(Boolean.FALSE, out.get("paymentApproved"));
        assertNull(out.get("trackingCode"));
    }
}
