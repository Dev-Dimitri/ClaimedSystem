package services;

import java.time.Duration;
import java.util.Set;

import entities.User;
import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class JwtService {

    public String generateToken(User user) {
        return Jwt.issuer("https://claimed-system.local")
                .upn(user.email)
                .subject(user.id.toString())
                .groups(Set.of(user.role.name()))
                .claim("name", user.name)
                .expiresIn(Duration.ofHours(24))
                .sign();
    }
}