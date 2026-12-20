package com.closet.inventory.application;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Service
public class AdminAccessHandler {
    private final String email;
    private final String password;
    public AdminAccessHandler(@Value("${app.admin.email:}") String email,
                              @Value("${app.admin.password:}") String password) {
        this.email=email==null?"":email.trim().toLowerCase();
        this.password=password==null?"":password;
    }
    public boolean configured() { return !email.isBlank()&&!password.isBlank(); }
    public boolean matches(String candidateEmail,String candidatePassword) {
        if (!configured()||candidateEmail==null||candidatePassword==null) return false;
        return MessageDigest.isEqual(email.getBytes(StandardCharsets.UTF_8),candidateEmail.trim().toLowerCase().getBytes(StandardCharsets.UTF_8))
                & MessageDigest.isEqual(password.getBytes(StandardCharsets.UTF_8),candidatePassword.getBytes(StandardCharsets.UTF_8));
    }
}
