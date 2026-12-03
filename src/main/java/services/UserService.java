package services;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import dtos.LoginRequestDTO;
import dtos.LoginResponseDTO;
import dtos.RegisterRequestDTO;
import dtos.UserResponseDTO;
import dtos.UserUpdateDTO;
import entities.User;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class UserService {

    @Inject
    BcryptService bcrypt;

    @Inject
    JwtService jwt;

    @Inject
    EmailService ems;

    Set<String> vocationList = Set.of("EK", "RP", "ED", "MS", "MONK");

    @Transactional
    public UserResponseDTO create(RegisterRequestDTO req) {

        String emailNormalized = req.email() != null ? req.email().trim().toLowerCase() : null;
        String nameNormalized = req.name() != null ? req.name().trim() : null;

        if (emailNormalized == null || emailNormalized.isBlank()) {
            throw new IllegalArgumentException("O e-mail é obrigatório.");
        }

        if (nameNormalized == null || nameNormalized.isBlank()) {
            throw new IllegalArgumentException("O nome do personagem é obrigatório.");
        }

        if (req.vocation() == null || req.vocation().isBlank()) {
            throw new IllegalArgumentException("A vocação é obrigatória.");
        }

        if (User.findByName(nameNormalized) != null) {
            throw new IllegalArgumentException("Este personagem já está cadastrado.");
        }

        String vocNormalized = req.vocation().trim().toUpperCase();

        if (!vocationList.contains(vocNormalized)) {
            throw new IllegalArgumentException("Vocação não reconhecida. Use a abreviação (EK, RP, ED, MS, MONK).");
        }

        User userPersist = new User();

        userPersist.name = nameNormalized;
        userPersist.email = emailNormalized;
        userPersist.level = req.level();
        userPersist.status = true;
        userPersist.vocation = vocNormalized;
        userPersist.passwordHash = bcrypt.hash(req.password());
        userPersist.verificationToken = UUID.randomUUID().toString();

        userPersist.persist();

        ems.sendVerificationEmail(
            userPersist.email,
            userPersist.name,
            userPersist.verificationToken
        );

        return new UserResponseDTO(
            userPersist.id,
            userPersist.name,
            userPersist.email,
            userPersist.emailVerified,
            userPersist.createdAt,
            userPersist.updatedAt,
            userPersist.status,
            userPersist.vocation,
            userPersist.level
        );
    }

    public LoginResponseDTO login(LoginRequestDTO req) {

        if (req.name() == null || req.name().isBlank() || req.password() == null || req.password().isBlank()) {
            throw new IllegalArgumentException("Nome e senha são obrigatórios.");
        }

        User userFound = User.findByName(req.name().trim());

        if (userFound == null) {
            throw new IllegalArgumentException("Usuário ou senha inválidos.");
        }

        boolean pwVerified = bcrypt.verify(req.password(), userFound.passwordHash);

        if (!pwVerified) {
            throw new IllegalArgumentException("Usuário ou senha inválidos.");
        }

        if (!userFound.status) {
            throw new IllegalStateException("Conta inativa ou bloqueada.");
        }

        if (!userFound.emailVerified) {
            throw new IllegalStateException("Confirme seu e-mail antes de fazer login.");
        }

        return new LoginResponseDTO(userFound.name, jwt.generateToken(userFound));
    }

    @Transactional
    public UserUpdateDTO update(Long id, UserUpdateDTO req) {
        if (req.name() == null || req.name().isBlank() || req.email() == null || req.email().isBlank()) {
            throw new IllegalArgumentException("Nome e e-mail são obrigatórios para atualizar.");
        }

        User userFound = User.findById(id);

        if (userFound == null) {
            throw new IllegalArgumentException("Usuário não encontrado.");
        }

        String emailNormalized = req.email().trim().toLowerCase();
        String nameNormalized = req.name().trim();

        if (!emailNormalized.equals(userFound.email)) {
            if (User.find("email", emailNormalized).firstResult() != null) {
                throw new IllegalArgumentException("Este e-mail já está em uso.");
            }
            userFound.email = emailNormalized;
            userFound.emailVerified = false;
            userFound.verificationToken = UUID.randomUUID().toString();

            ems.sendVerificationEmail(
                userFound.email,
                nameNormalized,
                userFound.verificationToken
            );
        }

        if (!nameNormalized.equals(userFound.name) && User.findByName(nameNormalized) != null) {
            throw new IllegalArgumentException("Este nome de personagem já está em uso.");
        }

        userFound.name = nameNormalized;
        userFound.updatedAt = java.time.LocalDateTime.now();

        return new UserUpdateDTO(userFound.name, userFound.email, userFound.vocation, userFound.updatedAt);
    }

    public List<UserResponseDTO> findAll() {
        return User.<User>listAll()
                .stream()
                .map(c -> new UserResponseDTO(
                    c.id,
                    c.name,
                    c.email,
                    c.emailVerified,
                    c.createdAt,
                    c.updatedAt,
                    c.status,
                    c.vocation,
                    c.level
                ))
                .toList();
    }

    public UserResponseDTO userById(Long id) {
        User userFound = User.findById(id);

        if (userFound == null) {
            throw new IllegalArgumentException("Usuário não encontrado.");
        }

        return new UserResponseDTO(
            userFound.id,
            userFound.name,
            userFound.email,
            userFound.emailVerified,
            userFound.createdAt,
            userFound.updatedAt,
            userFound.status,
            userFound.vocation,
            userFound.level
        );
    }

    @Transactional
    public void deleteUser(Long id) {
        User userFound = User.findById(id);

        if (userFound == null) {
            throw new IllegalArgumentException("Id não encontrado!");
        }

        userFound.status = false;
        userFound.updatedAt = java.time.LocalDateTime.now();
    }

    @Transactional
    public void verifyEmail(String token) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("Token de verificação inválido.");
        }

        User userFound = User.find("verificationToken", token.trim()).firstResult();

        if (userFound == null) {
            throw new IllegalArgumentException("Token inválido ou já utilizado.");
        }

        userFound.emailVerified = true;
        userFound.verificationToken = null;
        userFound.updatedAt = java.time.LocalDateTime.now();
    }
}