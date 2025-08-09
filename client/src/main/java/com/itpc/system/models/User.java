package com.itpc.system.models;

import java.util.List;

public class User {
    private Long id;
    private String username;
    private String passwordHash;
    private String email;
    private String fullName;
    private boolean isActive;
    private List<Profile> profiles;
    
    // Getters y setters...
}