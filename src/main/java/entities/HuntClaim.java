package entities;
import java.time.LocalDateTime;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity 
@Table(name = "hunt_claim", schema = "public") 

public class HuntClaim extends PanacheEntity{

    
    
    /// a lógica: este objeto pode ter n hunts (histórico.) e criará a fk de acesso
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hunt_id", nullable = false)
    public Hunt hunts;

    //a lógica: este objeto poderá ter n usuários para claimar hunt e criará fk de acesso.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    public User users;

    @Column(name = "claimed_at", nullable = false)
    public LocalDateTime claimedAt;

    @Column(name = "expires_at", nullable = false)
    public LocalDateTime expiresAt;

    // Guarda quando o jogador saiu de fato (se encerrou antes do tempo expirar) -> ouro para BI!
    @Column(name = "finished_at")
    public LocalDateTime finishedAt;

    // ACTIVE, QUEUED, FINISHED, EXPIRED, CANCELED
    @Column(name = "status", nullable = false, length = 20)
    public String status;

    // Snapshot do plano na hora do claim (evita distorcer BI se o usuário mudar de plano depois)
    @Column(name = "plan_snapshot", nullable = false, length = 30)
    public String planSnapshot;

}
