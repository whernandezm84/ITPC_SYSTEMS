package com.itpc.system.controllers;

import com.itpc.system.models.User;
import com.itpc.system.services.UserService;
import java.util.List;

public class UserController {
    private final UserService userService;

    public UserController() {
        this.userService = new UserService();
    }

    public List<User> getAllUsers() throws Exception {
        return userService.getAllUsers();
    }

    public User createUser(User user) throws Exception {
        return userService.createUser(user);
    }

    // Otros métodos CRUD...
}