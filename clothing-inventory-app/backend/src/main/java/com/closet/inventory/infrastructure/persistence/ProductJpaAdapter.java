package com.closet.inventory.infrastructure.persistence;
import com.closet.inventory.domain.Product;
import com.closet.inventory.domain.repository.ProductRepository;
import com.closet.inventory.infrastructure.persistence.jpa.ProductJpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
@Repository
public class ProductJpaAdapter implements ProductRepository {
    private final ProductJpaRepository repo;
    public ProductJpaAdapter(ProductJpaRepository repo) { this.repo=repo; }
    public List<Product> findActiveByShop(Long shopId,String query) { String q=query.toLowerCase(); return repo.findByShopIdAndActiveTrueOrderByNameAsc(shopId).stream().filter(p->q.isBlank()||(p.name+" "+p.sku+" "+p.category+" "+p.description).toLowerCase().contains(q)).map(this::map).toList(); }
    public List<Product> findByShop(Long shopId) { return repo.findByShopIdOrderByNameAsc(shopId).stream().map(this::map).toList(); }
    public Optional<Product> findByIdAndShop(Long id,Long shopId) { return repo.findByIdAndShopId(id,shopId).map(this::map); }
    public Optional<Product> lockById(Long id) { return repo.lockById(id).map(this::map); }
    public Product save(Product p) { ProductRecord r=p.id()==null?new ProductRecord():repo.findById(p.id()).orElseGet(ProductRecord::new); r.shopId=p.shopId();r.sku=p.sku();r.name=p.name();r.category=p.category();r.description=p.description();r.size=p.size();r.color=p.color();r.price=p.price();r.discountPercent=p.discountPercent();r.stock=p.stock();r.imageUrl=p.imageUrl();r.active=p.active();return map(repo.saveAndFlush(r)); }
    public void delete(Product p) { repo.deleteById(p.id()); }
    private Product map(ProductRecord p) { return new Product(p.id,p.shopId,p.sku,p.name,p.category,p.description,p.size,p.color,p.price,p.discountPercent,p.stock,p.imageUrl,p.active); }
}