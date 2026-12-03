package entities;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.*;

@Entity
@Table(name = "plans", schema = "public")
public class PlanType extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, unique = true, length = 30)
    public String name; // BRONZE, GOLD, DIAMOND

    @Column(name = "max_hunt_hours", nullable = false)
    public int maxHuntHours;

    @Column(name = "cooldown_minutes", nullable = false)
    public int cooldownMinutes;

    @Column(name = "can_claim_special_hunts", nullable = false)
    public boolean canClaimSpecialHunts;

    @Column(name = "twice_claim", nullable = false)
    public boolean twiceClaim;

    public static PlanType findByName(String name) {
        return find("name", name).firstResult();
    }
}