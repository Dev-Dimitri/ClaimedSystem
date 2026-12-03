package entities;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "Hunt", schema = "public") 
public class Hunt extends PanacheEntity{
    
    @Column(name = "hunt_name" , nullable = false) 
    public String name;

    @Column(name = "hunt_city" , nullable = false) 
    public String city;

    @Column(name = "is_special")
    public boolean isSpecial; 

}
