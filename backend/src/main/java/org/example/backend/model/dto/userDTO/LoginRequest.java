
package org.example.backend.model.dto.userDTO;

public record LoginRequest(
        String email,
        String password
) {}
