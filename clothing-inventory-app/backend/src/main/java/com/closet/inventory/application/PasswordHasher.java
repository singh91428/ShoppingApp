package com.closet.inventory.application;
public interface PasswordHasher { String hash(String password); boolean matches(String password, String encoded); }