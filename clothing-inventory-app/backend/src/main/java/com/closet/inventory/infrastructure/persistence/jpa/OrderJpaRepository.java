package com.closet.inventory.infrastructure.persistence.jpa;
import com.closet.inventory.infrastructure.persistence.OrderRecord;
import org.springframework.data.jpa.repository.JpaRepository;
public interface OrderJpaRepository extends JpaRepository<OrderRecord,Long> {}