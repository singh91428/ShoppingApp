package com.closet.inventory.infrastructure.web;
import com.closet.inventory.application.OwnerAccessHandler;
import com.closet.inventory.application.OwnerCatalogHandler;
import com.closet.inventory.domain.Product;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/owner/products")
public class OwnerProductController {
    private final OwnerCatalogHandler handler; private final OwnerAccessHandler owners;
    public OwnerProductController(OwnerCatalogHandler handler,OwnerAccessHandler owners) { this.handler=handler;this.owners=owners; }
    public record ProductInput(@NotBlank String sku,@NotBlank String name,@NotBlank String category,String description,String size,String color,@NotNull @DecimalMin("0.00") java.math.BigDecimal price,@NotNull @DecimalMin("0.00") @DecimalMax("100.00") java.math.BigDecimal discountPercent,@Min(0) int stock,String imageUrl) {}
    @GetMapping public java.util.List<Product> list(HttpSession session) { return handler.list(owner(session).shopId()); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public Product create(@Valid @RequestBody ProductInput p,HttpSession session) { return handler.create(owner(session).shopId(),toProduct(p)); }
    @PutMapping("/{id}") public Product update(@PathVariable Long id,@Valid @RequestBody ProductInput p,HttpSession session) { return handler.update(owner(session).shopId(),id,toProduct(p)); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id,HttpSession session) { handler.delete(owner(session).shopId(),id); }
    private com.closet.inventory.domain.ShopOwner owner(HttpSession session) { return OwnerAccessController.current(session,owners); }
    private Product toProduct(ProductInput p) { return new Product(null,0L,p.sku(),p.name(),p.category(),p.description(),p.size(),p.color(),p.price(),p.discountPercent(),p.stock(),p.imageUrl(),true); }
}