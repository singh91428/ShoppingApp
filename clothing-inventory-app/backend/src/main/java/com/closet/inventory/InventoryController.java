package com.closet.inventory;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@RestController
@RequestMapping("/api/items")
@CrossOrigin(origins="http://localhost:5173")
public class InventoryController {
    private final ClothingRepository repo;
    public InventoryController(ClothingRepository repo) { this.repo=repo; }

    @GetMapping
    public List<ClothingItem> list(@RequestParam(defaultValue="") String search) {
        String query=search.trim();
        return query.isBlank() ? repo.findAllByOrderByIdDesc() :
            repo.findByNameContainingIgnoreCaseOrSkuContainingIgnoreCaseOrCategoryContainingIgnoreCaseOrderByIdDesc(query,query,query);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClothingItem create(@Valid @RequestBody ClothingItem item) {
        item.id=null;
        item.version=null;
        item.sku=item.sku.trim();
        if(repo.existsBySku(item.sku)) throw new ResponseStatusException(HttpStatus.CONFLICT,"SKU already exists");
        try { return repo.saveAndFlush(item); }
        catch(DataIntegrityViolationException ex) { throw new ResponseStatusException(HttpStatus.CONFLICT,"SKU already exists"); }
    }

    @PutMapping("/{id}")
    @Transactional
    public ClothingItem update(@PathVariable Long id, @Valid @RequestBody ClothingItem input) {
        ClothingItem item=required(id);
        item.name=input.name;
        item.category=input.category;
        item.size=input.size;
        item.color=input.color;
        item.price=input.price;
        item.quantity=input.quantity;
        String nextSku=input.sku.trim();
        if(!item.sku.equals(nextSku) && repo.existsBySku(nextSku)) throw new ResponseStatusException(HttpStatus.CONFLICT,"SKU already exists");
        item.sku=nextSku;
        return repo.saveAndFlush(item);
    }

    public record StockChange(@NotNull Integer delta) {}

    @PatchMapping("/{id}/stock")
    @Transactional
    public ClothingItem changeStock(@PathVariable Long id, @Valid @RequestBody StockChange input) {
        ClothingItem item=required(id);
        long next=(long)item.quantity+input.delta();
        if(next<0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Not enough stock");
        if(next>Integer.MAX_VALUE) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Stock exceeds limit");
        item.quantity=(int)next;
        return repo.saveAndFlush(item);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        if(!repo.existsById(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Item not found");
        repo.deleteById(id);
    }

    private ClothingItem required(Long id) {
        return repo.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Item not found"));
    }
}
