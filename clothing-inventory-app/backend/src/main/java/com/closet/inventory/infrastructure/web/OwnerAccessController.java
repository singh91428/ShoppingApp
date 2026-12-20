package com.closet.inventory.infrastructure.web;
import com.closet.inventory.application.OwnerAccessHandler;
import com.closet.inventory.domain.Shop;
import com.closet.inventory.domain.ShopCategory;
import com.closet.inventory.domain.ShopOwner;
import com.closet.inventory.domain.repository.ShopRepository;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
@RestController @RequestMapping("/api/owners")
public class OwnerAccessController {
    static final String OWNER_SESSION="shopOwnerId";
    private final OwnerAccessHandler owners;
    private final ShopRepository shops;
    public OwnerAccessController(OwnerAccessHandler owners,ShopRepository shops) { this.owners=owners;this.shops=shops; }
    public record Register(@NotBlank String name,@Email @NotBlank String email,@NotBlank String password,@NotBlank String shopName,@NotNull ShopCategory category,@NotBlank String town,@NotBlank String address,@NotBlank String phone,String description,String openingTime,String closingTime,String imageUrl) {}
    public record Login(@Email @NotBlank String email,@NotBlank String password) {}
    public record Session(Long ownerId,String ownerName,String email,Shop shop) {}
    @PostMapping("/register") @ResponseStatus(HttpStatus.CREATED)
    public Session register(@Valid @RequestBody Register r,HttpServletRequest request,HttpSession session) { ShopOwner owner=owners.register(r.name(),r.email(),r.password(),r.shopName(),r.category(),r.description(),r.town(),r.address(),r.phone(),r.openingTime(),r.closingTime(),r.imageUrl());session.invalidate();request.getSession(true).setAttribute(OWNER_SESSION,owner.id());return reply(owner); }
    @PostMapping("/login") public Session login(@Valid @RequestBody Login r,HttpServletRequest request,HttpSession session) { ShopOwner owner=owners.login(r.email(),r.password());session.invalidate();request.getSession(true).setAttribute(OWNER_SESSION,owner.id());return reply(owner); }
    @GetMapping("/me") public Session me(HttpSession session) { return reply(current(session,owners)); }
    @PostMapping("/logout") @ResponseStatus(HttpStatus.NO_CONTENT) public void logout(HttpSession session) { session.invalidate(); }
    static ShopOwner current(HttpSession session,OwnerAccessHandler owners) { Object id=session.getAttribute(OWNER_SESSION);if(!(id instanceof Long ownerId))throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Please sign in as a shop owner");return owners.byId(ownerId); }
    private Session reply(ShopOwner owner) { return new Session(owner.id(),owner.name(),owner.email(),shops.findById(owner.shopId()).orElseThrow()); }
}
