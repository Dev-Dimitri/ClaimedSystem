package dtos;

import java.time.LocalDateTime;

public record UserResponseDTO(Long id, String name, String email, boolean emailVerified, LocalDateTime createdAt, LocalDateTime updatedAt, boolean status, String vocation, int level) {

}
