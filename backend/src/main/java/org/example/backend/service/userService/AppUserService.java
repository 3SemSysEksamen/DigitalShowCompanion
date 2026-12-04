package org.example.backend.service.userService;

public interface AppUserService {
    void followDog(int userId, int dogId);
    void unfollowDog(int userId, int dogId);
}
