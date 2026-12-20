package com.closet.inventory.infrastructure.persistence.jpa;
import com.closet.inventory.infrastructure.persistence.ShopRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ShopJpaRepository extends JpaRepository<ShopRecord,Long> { List<ShopRecord> findByActiveTrueOrderByNameAsc(); }