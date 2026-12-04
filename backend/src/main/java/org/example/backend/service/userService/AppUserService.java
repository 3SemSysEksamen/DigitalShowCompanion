package org.example.backend.service.userService;

public interface AppUserService {
    void followDog(int userId, int dogId);
    void UnfolllowDog(int userId, int dogId);
}
