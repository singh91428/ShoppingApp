package com.closet.inventory.infrastructure.web;
import com.closet.inventory.application.StorefrontHandler;
import com.closet.inventory.domain.Product;
import com.closet.inventory.domain.Shop;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api")
public class StorefrontController {
    private final StorefrontHandler handler;
    public StorefrontController(StorefrontHandler handler) { this.handler=handler; }
    @GetMapping("/shops") public List<Shop> shops(@RequestParam(defaultValue="") String search) { return handler.browseShops(search); }
    @GetMapping("/shops/{shopId}") public Shop shop(@PathVariable Long shopId) { return handler.shop(shopId); }
    @GetMapping("/shops/{shopId}/products") public List<Product> products(@PathVariable Long shopId,@RequestParam(defaultValue="") String search) { return handler.products(shopId,search); }
}