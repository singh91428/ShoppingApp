package com.closet.inventory.infrastructure.security;
import com.closet.inventory.application.PasswordHasher;
import org.springframework.stereotype.Component;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
@Component
public class Pbkdf2PasswordHasher implements PasswordHasher {
    private static final int ITERATIONS=310000;
    private final SecureRandom random=new SecureRandom();
    public String hash(String password) { byte[] salt=new byte[16];random.nextBytes(salt);byte[] result=derive(password,salt,ITERATIONS);return "pbkdf2$"+ITERATIONS+"$"+Base64.getEncoder().encodeToString(salt)+"$"+Base64.getEncoder().encodeToString(result); }
    public boolean matches(String password,String encoded) { try { String[] p=encoded.split("\\$");if(p.length!=4||!p[0].equals("pbkdf2"))return false;int rounds=Integer.parseInt(p[1]);byte[] salt=Base64.getDecoder().decode(p[2]);byte[] expected=Base64.getDecoder().decode(p[3]);return MessageDigest.isEqual(expected,derive(password,salt,rounds)); } catch(RuntimeException ex){return false;} }
    private byte[] derive(String password,byte[] salt,int iterations) { try { PBEKeySpec spec=new PBEKeySpec(password.toCharArray(),salt,iterations,256);byte[] key=SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();spec.clearPassword();return key; } catch(Exception ex){throw new IllegalStateException("Password hashing unavailable",ex);} }
}