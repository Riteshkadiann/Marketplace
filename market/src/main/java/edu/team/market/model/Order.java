
package edu.team.market.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("orders")
public class Order extends Entry {
    public record Line(String productId, String name, int quantity, BigDecimal unitPrice) {}
    public String customerId;
    public String shippingAddress;
    public List<Line> items;
    public BigDecimal total;
    public Instant orderDate;
    public String status;
}
