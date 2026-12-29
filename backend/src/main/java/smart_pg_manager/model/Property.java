
package smart_pg_manager.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "properties")
@Data
public class Property {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ==============================
    // BASIC PG INFORMATION
    // ==============================

    private String propertyName;

    private String address;

    private String city;

    private Integer totalRooms;

    private Integer totalBeds;

    private Double rent;

    @Column(length = 2000)
    private String description;

    // ==============================
    // BASIC FACILITIES
    // ==============================

    private Boolean hasKitchen = false;

    private Boolean hasHall = false;

    // ==============================
    // OTHER FACILITIES
    // ==============================

    @ElementCollection
    @CollectionTable(
            name = "property_facilities",
            joinColumns = @JoinColumn(name = "property_id")
    )
    @Column(name = "facility")
    private List<String> facilities = new ArrayList<>();

    // ==============================
    // PG PICTURES
    // ==============================

    @ElementCollection
    @CollectionTable(
            name = "property_images",
            joinColumns = @JoinColumn(name = "property_id")
    )
    @Column(
            name = "image_data",
            columnDefinition = "LONGTEXT"
    )
    private List<String> images = new ArrayList<>();

    // ==============================
    // OWNER
    // ==============================

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "owner_id", nullable = false)
    @JsonIgnoreProperties({
            "password"
    })
    private Owner owner;
}

