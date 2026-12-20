package com.closet.inventory.infrastructure.web;

import com.closet.inventory.application.AdminShopHandler;
import com.closet.inventory.domain.ShopCategory;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/admin/shops")
public class AdminShopController {
    private final AdminShopHandler handler;
    public AdminShopController(AdminShopHandler handler) { this.handler=handler; }

    public record ShopInput(@NotBlank String name,@NotNull ShopCategory category,String description,
                            @NotBlank String town,@NotBlank String address,@NotBlank String phone,
                            String openingTime,String closingTime,LocalDate licenseExpiresOn,
                            @NotNull @DecimalMin("0.00") BigDecimal licensePrice,boolean licenseActive) {}

    @GetMapping public List<AdminShopHandler.ManagedShop> list(HttpSession session) { AdminAccessController.current(session);return handler.list(); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public AdminShopHandler.ManagedShop create(@Valid @RequestBody ShopInput input,HttpSession session) { AdminAccessController.current(session);return handler.create(data(input)); }
    @PutMapping("/{id}") public AdminShopHandler.ManagedShop update(@PathVariable Long id,@Valid @RequestBody ShopInput input,HttpSession session) { AdminAccessController.current(session);return handler.update(id,data(input)); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id,HttpSession session) { AdminAccessController.current(session);handler.delete(id); }
    @PostMapping("/{id}/renew") public AdminShopHandler.ManagedShop renew(@PathVariable Long id,HttpSession session) { AdminAccessController.current(session);return handler.renew(id); }
    private AdminShopHandler.ShopData data(ShopInput input) { return new AdminShopHandler.ShopData(input.name(),input.category(),input.description(),input.town(),input.address(),input.phone(),input.openingTime(),input.closingTime(),input.licenseExpiresOn(),input.licensePrice(),input.licenseActive()); }
}
