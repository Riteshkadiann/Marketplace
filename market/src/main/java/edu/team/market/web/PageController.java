
package edu.team.market.web;

import edu.team.market.repo.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.*;

@Controller
public class PageController {
    private final SellerRepository sellers;
    private final ProductRepository products;
    private final CustomerRepository customers;
    private final OrderRepository orders;
    public PageController(SellerRepository sellers, ProductRepository products, CustomerRepository customers, OrderRepository orders) {
        this.sellers=sellers;
        this.products=products;
        this.customers=customers;
        this.orders=orders;
    }
    @GetMapping("/")
    public String home() { return "home"; }

    @GetMapping("/manage/{group:sellers|products|customers|orders}")
    public Mono<String> page(@PathVariable String group, @RequestParam(defaultValue="") String name,
            @RequestParam(defaultValue="") String category, @RequestParam(defaultValue="") String sellerId,
            @RequestParam(defaultValue="") String customerId, Model model) {
        Flux<?> rows = switch(group) {
            case "sellers" -> sellers.findAll();
            case "products" -> products.findAll()
                .filter(p -> edu.team.market.service.Rules.matches(p.name,name) && edu.team.market.service.Rules.matches(p.category,category))
                .filter(p -> sellerId.isEmpty() || sellerId.equals(p.sellerId));
            case "customers" -> customers.findAll();
            default -> customerId.isEmpty() ? orders.findAll() : orders.findByCustomerId(customerId);
        };
        return rows.collectList().map(records -> {
            model.addAttribute("group",group);
            model.addAttribute("records",records);
            return "manage";
        });
    }
}
