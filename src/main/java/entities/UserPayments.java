package entities;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import jakarta.persistence.ManyToOne;

@Entity
@Table(name = "user_payments", schema = "public")
public class UserPayments extends PanacheEntity{

    @Column (nullable = false)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_payments_id", nullable = false) 
    public User user;

    @Column(nullable = false, length = 80)
    public BigDecimal paid_value;

    @Column(nullable = false)
    public LocalDateTime payment_data;

    @Column(nullable = false, length = 80)
    public String plan_type;

}
