package com.closet.inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ClothingRepository extends JpaRepository<ClothingItem, Long> {
    List<ClothingItem> findByNameContainingIgnoreCaseOrSkuContainingIgnoreCaseOrCategoryContainingIgnoreCaseOrderByIdDesc(String name, String sku, String category);
    List<ClothingItem> findAllByOrderByIdDesc();
    boolean existsBySku(String sku);
}
