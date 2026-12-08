
package edu.team.market.service;

import edu.team.market.model.Order;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class OrderRulesTest {
    @Test void totalsUsePurchasePriceAndQuantity() {
        var lines = List.of(new Order.Line("book","Notebook",2,new BigDecimal("8.50")),
                            new Order.Line("bag","Bag",1,new BigDecimal("12.00")));
        assertEquals(new BigDecimal("29.00"), OrderService.total(lines));
    }
    @Test void followsFulfilmentSequence() {
        assertTrue(OrderService.allowed("Placed","Processing"));
        assertTrue(OrderService.allowed("Processing","Shipped"));
        assertTrue(OrderService.allowed("Shipped","Delivered"));
        assertFalse(OrderService.allowed("Placed","Delivered"));
    }
    @Test void onlyOpenUnshippedOrdersCanBeCancelled() {
        assertTrue(OrderService.allowed("Placed","Cancelled"));
        assertTrue(OrderService.allowed("Processing","Cancelled"));
        assertFalse(OrderService.allowed("Shipped","Cancelled"));
        assertFalse(OrderService.allowed("Cancelled","Cancelled"));
        assertFalse(OrderService.allowed("Delivered","Cancelled"));
    }
}
