package lt.viko.eif.kmakselis.finalproject.game.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entity for a discount applied to a DLC.
 * Maps to the "dlc_discount" table.
 *
 * @author kmakselis
 */
@Entity
@Table(name = "dlc_discount")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DlcDiscount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long dlcDiscountId;

    @ManyToOne
    @JoinColumn(name = "dlc_id", nullable = false)
    private Dlc dlc;

    @Column(name = "sale_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal salePrice;

    @Column(name = "start_date", nullable = false)
    private LocalDateTime startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDateTime endDate;

    @Column(name = "description", length = 500)
    private String description;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}