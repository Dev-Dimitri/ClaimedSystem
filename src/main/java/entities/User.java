package entities;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import enums.RolesEnum;

@Entity
@Table(name = "users", schema = "public")
public class User extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, unique = true, length = 80)
    public String name;

    @Column(nullable = false, unique = false, length = 150)
    public String email;

    @Column(name = "password_hash", nullable = false)
    public String passwordHash;

    @Column(name = "email_verified", nullable = false)
    public boolean emailVerified = false;

    @Column(name = "verification_token", length = 100)
    public String verificationToken;

    @Column(name = "created_at", nullable = false)
    public LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at", nullable = false)
    public LocalDateTime updatedAt = LocalDateTime.now();

    @Column(name = "status")
    public boolean status;

    @Column(name = "vocation")
    public String vocation;

    @Column(name = "level")
    public int level;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    public RolesEnum role = RolesEnum.PLAYER;


    /// N:1 -> List<user> : plan_id (vai criar uma fk plan_id para conectar com cada id em planType.)
    /// Fica assim: Como ele cria fk, então users.plan_id = plan_id no inner join
    /// SQL gerado: SELECT * FROM users INNER JOIN plans ON users.plan_id = plans.id WHERE users.id = 1
    @ManyToOne
    @JoinColumn(name = "plan_id", nullable = false)
    public PlanType plan;


    ///1:N -> aqui vai usar de espelho o atributo user em UserPayments. 
    // para cada user vinculado ao id 1 por exemplo, será adicionado a lista payments.
    //SQL gerado: select * from users where users.id = 1; // primeira parte, visto que OneToMany é LAZY.
    //SQL gerado (2ª etapa do LAZY): select * from user_payments where user_id = 1

    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
    public List<UserPayments> payments = new ArrayList<>();



    public static User findByEmail(String email) {
        return find("email", email).firstResult();
    }

    public static User findByName(String name){
        return find("name", name).firstResult();
    }
}