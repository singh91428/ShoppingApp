package com.closet.inventory.infrastructure.web;
import com.closet.inventory.application.PlaceOrderHandler;
import com.closet.inventory.domain.Order;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/orders")
public class OrderController {
    private final PlaceOrderHandler handler;
    public OrderController(PlaceOrderHandler handler) { this.handler=handler; }
    public record Item(@NotNull Long productId,@Min(1) @Max(50) int quantity) {}
    public record PlaceOrder(@NotNull Long shopId,@NotBlank String customerName,@NotBlank String phone,@NotBlank String fulfillment,String address,@NotEmpty List<@Valid Item> items) {}
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public Order place(@Valid @RequestBody PlaceOrder r) { return handler.place(new PlaceOrderHandler.Request(r.shopId(),r.customerName(),r.phone(),r.fulfillment(),r.address(),r.items().stream().map(i->new PlaceOrderHandler.RequestLine(i.productId(),i.quantity())).toList())); }
}