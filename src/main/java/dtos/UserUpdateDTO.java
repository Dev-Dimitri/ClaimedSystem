package dtos;

import java.time.LocalDateTime;

public record UserUpdateDTO(
    String name,
    String password,
    String email,
    String emailVerified,
    String vocation,
    LocalDateTime updatedAt
) {
    // Construtor alternativo para retorno (sem senha e sem emailVerified)
    public UserUpdateDTO(String name, String email, String vocation, LocalDateTime updatedAt) {
        this(name, null, email, null, vocation, updatedAt);
    }
}