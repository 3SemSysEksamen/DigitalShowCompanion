package org.example.backend.service.userService;

import org.springframework.security.core.userdetails.UserDetails;

public interface AppUserDetailService {
    public UserDetails loadUserByUsername(String email);
}
