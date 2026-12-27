package com.closet.inventory.infrastructure.web;

import com.closet.inventory.application.AdminOwnerCredentialsHandler;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/shops/{shopId}/owner")
public class AdminOwnerCredentialsController {
    private final AdminOwnerCredentialsHandler handler;

    public AdminOwnerCredentialsController(AdminOwnerCredentialsHandler handler) { this.handler = handler; }

    public record OwnerCredentialsInput(@NotBlank String name, @Email @NotBlank String email, String password) {}
    public record OwnerAccessState(boolean linked, AdminOwnerCredentialsHandler.OwnerAccess owner) {}

    @GetMapping
    public OwnerAccessState get(@PathVariable Long shopId, HttpSession session) {
        AdminAccessController.current(session);
        AdminOwnerCredentialsHandler.OwnerAccess owner = handler.find(shopId);
        return new OwnerAccessState(owner != null, owner);
    }

    @PutMapping
    public AdminOwnerCredentialsHandler.OwnerAccess save(@PathVariable Long shopId,
                                                          @Valid @RequestBody OwnerCredentialsInput input,
                                                          HttpSession session) {
        AdminAccessController.current(session);
        return handler.save(shopId, input.name(), input.email(), input.password());
    }
}
