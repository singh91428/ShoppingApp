package com.closet.inventory.infrastructure.persistence.jpa;
import com.closet.inventory.infrastructure.persistence.OwnerRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface OwnerJpaRepository extends JpaRepository<OwnerRecord,Long> { Optional<OwnerRecord> findByEmailIgnoreCase(String email); }