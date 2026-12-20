package com.closet.inventory;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
@Entity
@Table(name="clothing_items", uniqueConstraints=@UniqueConstraint(columnNames="sku"))
public class ClothingItem {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    public Long id;
    @NotBlank public String name;
    @NotBlank @Column(unique=true) public String sku;
    @NotBlank public String category;
    @NotBlank public String size;
    @NotBlank public String color;
    @NotNull @PositiveOrZero @Column(precision=12, scale=2) public BigDecimal price;
    @Min(0) public int quantity;
    @Version public Long version;
}
