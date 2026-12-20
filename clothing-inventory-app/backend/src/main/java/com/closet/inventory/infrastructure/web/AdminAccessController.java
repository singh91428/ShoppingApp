package com.closet.inventory.infrastructure.web;

import com.closet.inventory.application.AdminAccessHandler;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/admin")
public class AdminAccessController {
    static final String ADMIN_SESSION="marketAdminEmail";
    private final AdminAccessHandler access;
    public AdminAccessController(AdminAccessHandler access) { this.access=access; }

    public record Login(@Email @NotBlank String email,@NotBlank String password) {}
    public record AdminSession(String email,String role) {}

    @PostMapping("/login")
    public AdminSession login(@Valid @RequestBody Login input,HttpServletRequest request,HttpSession oldSession) {
        if(!access.configured())throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Admin credentials are not configured. Set ADMIN_EMAIL and ADMIN_PASSWORD before signing in.");
        if(!access.matches(input.email(),input.password()))throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Email or password is incorrect");
        oldSession.invalidate();HttpSession session=request.getSession(true);session.setAttribute(ADMIN_SESSION,input.email().trim().toLowerCase());
        return new AdminSession(input.email().trim().toLowerCase(),"ADMIN");
    }
    @GetMapping("/me") public AdminSession me(HttpSession session) { return new AdminSession(current(session),"ADMIN"); }
    @PostMapping("/logout") @ResponseStatus(HttpStatus.NO_CONTENT) public void logout(HttpSession session) { session.invalidate(); }
    static String current(HttpSession session) {
        Object email=session.getAttribute(ADMIN_SESSION);
        if(!(email instanceof String value))throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Admin sign-in required");
        return value;
    }
}
