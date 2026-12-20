package com.closet.inventory.infrastructure.persistence.jpa;
import com.closet.inventory.infrastructure.persistence.ProductRecord;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;
public interface ProductJpaRepository extends JpaRepository<ProductRecord,Long> {
    List<ProductRecord> findByShopIdAndActiveTrueOrderByNameAsc(Long shopId);
    List<ProductRecord> findByShopIdOrderByNameAsc(Long shopId);
    Optional<ProductRecord> findByIdAndShopId(Long id,Long shopId);
    @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select p from ProductRecord p where p.id=:id") Optional<ProductRecord> lockById(@Param("id") Long id);
}