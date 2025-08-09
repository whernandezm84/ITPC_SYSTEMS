package com.itpc.system.services;

import com.itpc.system.models.User;
import com.itpc.system.utils.ApiClient;
import java.util.List;

public class UserService {
    private final ApiClient apiClient;

    public UserService() {
        this.apiClient = new ApiClient();
    }

    public List<User> getAllUsers() throws Exception {
        return apiClient.getAllUsers();
    }

    public User createUser(User user) throws Exception {
        return apiClient.createUser(user);
    }

    // Otros métodos CRUD...
}