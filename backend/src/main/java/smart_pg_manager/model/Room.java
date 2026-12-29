package smart_pg_manager.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "rooms")
@Data
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String roomNumber;

    private Integer totalBeds;

    private Integer availableBeds;

    private Double rent;

    @ManyToOne
    @JoinColumn(name = "property_id", nullable = false)
    private Property property;
}