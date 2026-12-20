package com.closet.inventory.infrastructure.persistence;
import com.closet.inventory.domain.Shop;
import com.closet.inventory.domain.ShopCategory;
import com.closet.inventory.domain.repository.ShopRepository;
import com.closet.inventory.infrastructure.persistence.jpa.ShopJpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
@Repository
public class ShopJpaAdapter implements ShopRepository {
    private final ShopJpaRepository repo;
    public ShopJpaAdapter(ShopJpaRepository repo) { this.repo=repo; }
    public List<Shop> findActive(String query) {
        String q=query.toLowerCase();
        return repo.findByActiveTrueOrderByNameAsc().stream().filter(s -> q.isBlank() || (s.name+" "+s.category+" "+s.town+" "+s.address).toLowerCase().contains(q)).map(this::map).toList();
    }
    public Optional<Shop> findById(Long id) { return repo.findById(id).filter(s->s.active).map(this::map); }
    public Optional<Shop> findAnyById(Long id) { return repo.findById(id).map(this::map); }
    public List<Shop> findAll() { return repo.findByActiveTrueOrderByNameAsc().stream().map(this::map).toList(); }
    public void deactivate(Long id) { repo.findById(id).ifPresent(s->{s.active=false;repo.saveAndFlush(s);}); }
    public Shop save(Shop shop) { ShopRecord r=shop.id()==null?new ShopRecord():repo.findById(shop.id()).orElseGet(ShopRecord::new); r.name=shop.name();r.category=shop.category().name();r.description=shop.description();r.town=shop.town();r.address=shop.address();r.phone=shop.phone();r.openingTime=shop.openingTime();r.closingTime=shop.closingTime();r.imageUrl=shop.imageUrl();r.images.clear();r.images.addAll(shop.images()); return map(repo.saveAndFlush(r)); }
    private Shop map(ShopRecord s) { List<String> images=List.copyOf(s.images);return new Shop(s.id,s.name,ShopCategory.valueOf(s.category),s.description,s.town,s.address,s.phone,s.openingTime,s.closingTime,images.isEmpty()?s.imageUrl:images.get(0),images); }
}
