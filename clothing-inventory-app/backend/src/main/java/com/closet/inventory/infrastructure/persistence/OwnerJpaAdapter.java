package com.closet.inventory.infrastructure.persistence;
import com.closet.inventory.domain.ShopOwner;
import com.closet.inventory.domain.repository.OwnerRepository;
import com.closet.inventory.infrastructure.persistence.jpa.OwnerJpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
@Repository
public class OwnerJpaAdapter implements OwnerRepository {
    private final OwnerJpaRepository repo;
    public OwnerJpaAdapter(OwnerJpaRepository repo) { this.repo=repo; }
    public Optional<ShopOwner> findByEmail(String email) { return repo.findByEmailIgnoreCase(email).map(this::map); }
    public Optional<ShopOwner> findById(Long id) { return repo.findById(id).map(this::map); }
    public ShopOwner save(ShopOwner o) { OwnerRecord r=o.id()==null?new OwnerRecord():repo.findById(o.id()).orElseGet(OwnerRecord::new);r.shopId=o.shopId();r.name=o.name();r.email=o.email();r.passwordHash=o.passwordHash();return map(repo.saveAndFlush(r)); }
    private ShopOwner map(OwnerRecord o) { return new ShopOwner(o.id,o.shopId,o.name,o.email,o.passwordHash); }
}